import { afterAll, afterEach, beforeAll, beforeEach } from "vitest";
import { Blob as NodeBlob, File as NodeFile } from "node:buffer";
import { createRequire } from "node:module";
import { API_BASE_URL } from "../../src/service/api-config";
import { login } from "../../src/service/auth-service";
import { ApiError } from "../../src/service/api-error";
import {
    changeIsUserBanned,
    getPagedUsers,
    getUserById
} from "../../src/service/user-service";
import {
    deletePoiById
} from "../../src/service/point-of-interest-service";
import {
    deleteTourById
} from "../../src/service/tour-service";

const require = createRequire(import.meta.url);
const originalFile = globalThis.File;
const originalBlob = globalThis.Blob;
let undici: typeof import("undici");
try {
    // Undici captures these globals when loaded, so initialize it with Node's file types.
    globalThis.File = NodeFile;
    globalThis.Blob = NodeBlob;
    undici = require("undici") as typeof import("undici");
} finally {
    globalThis.File = originalFile;
    globalThis.Blob = originalBlob;
}
const { fetch: undiciFetch, FormData: UndiciFormData } = undici;

// @ts-ignore
process.env.NODE_TLS_REJECT_UNAUTHORIZED = "0";

let cookieJar: string[] = [];
const originalFetch = globalThis.fetch;
const cleanupActions: Array<() => Promise<void>> = [];

const adminCredentials = {
    email: "admin@optitour.com",
    password: "Admin1234"
};

beforeAll(() => {
    globalThis.fetch = async (input, init = {}) => {
        const url = typeof input === "string" ? input : input instanceof URL ? input.href : input.url;
        const isAnonymousOnly = url.includes("/auth/login")
            || (new URL(url).pathname.endsWith("/user/") && init.method === "POST");

        const headers = new Headers(init.headers || {});
        if (cookieJar.length > 0 && !headers.has("Cookie") && !isAnonymousOnly) {
            headers.set("Cookie", cookieJar.join("; "));
        }
        const isFormData = init.body instanceof FormData;
        const body = isFormData
            ? await toNodeFormData(init.body)
            : init.body;
        const requestInit = { ...init, headers, body };
        const res = isFormData
            ? await undiciFetch(input, requestInit)
            : await originalFetch(input, requestInit);

        const setCookies = typeof res.headers.getSetCookie === "function"
            ? res.headers.getSetCookie()
            : [res.headers.get("set-cookie")].filter(Boolean) as string[];

        for (const cookieStr of setCookies) {
            const pair = cookieStr.split(";")[0];
            const name = pair.split("=")[0];
            cookieJar = cookieJar.filter(c => !c.startsWith(`${name}=`));
            cookieJar.push(pair);
        }

        return res;
    };
});

async function toNodeFormData(formData: FormData) {
    const nodeFormData = new UndiciFormData();
    for (const [name, value] of formData.entries()) {
        if (typeof value === "string") {
            nodeFormData.append(name, value);
        } else {
            nodeFormData.append(
                name,
                new NodeFile([await value.arrayBuffer()], value.name, { type: value.type })
            );
        }
    }
    return nodeFormData;
}

afterAll(() => {
    globalThis.fetch = originalFetch;
    cookieJar = [];
});

beforeEach(() => {
    cookieJar = [];
});

afterEach(async () => {
    const actions = cleanupActions.splice(0).reverse();
    const errors: unknown[] = [];

    for (const action of actions) {
        try {
            await action();
        } catch (error) {
            errors.push(error);
        }
    }

    if (errors.length > 0) {
        throw new Error(
            `Integration test cleanup failed:\n${errors.map((error) => String(error)).join("\n")}`
        );
    }
});

export async function loginAs(email: string, password: string) {
    await login({ email, password });
}

export function registerTestCleanup(action: () => Promise<void>) {
    cleanupActions.push(action);
}

async function findUserByEmail(email: string) {
    const pageSize = 100;
    const firstPage = await getPagedUsers(0, pageSize);

    for (let pageNumber = 0; pageNumber < firstPage.page.totalPages; pageNumber++) {
        const page = pageNumber === 0
            ? firstPage
            : await getPagedUsers(pageNumber, pageSize);
        const user = page.content.find((candidate: { email: string }) => candidate.email === email);
        if (user) {
            return user;
        }
    }
}

export function registerTestUserCleanup(emails: string[], passwords: string[]) {
    registerTestCleanup(async () => {
        await loginAs(adminCredentials.email, adminCredentials.password);

        let testUser;
        for (const email of emails) {
            testUser = await findUserByEmail(email);
            if (testUser) {
                break;
            }
        }
        if (!testUser) {
            return;
        }

        for (const password of passwords) {
            const loginResponse = await fetch(`${API_BASE_URL}/auth/login`, {
                method: "POST",
                headers: { "Content-Type": "application/json" },
                credentials: "include",
                body: JSON.stringify({ email: testUser.email, password })
            });
            if (loginResponse.status === 401 || loginResponse.status === 403) {
                continue;
            }
            if (!loginResponse.ok) {
                throw new Error(`Could not log in as test user ${testUser.email}: ${loginResponse.status}`);
            }

            const deleteResponse = await fetch(`${API_BASE_URL}/user/`, {
                method: "DELETE",
                headers: { "Content-Type": "application/json" },
                credentials: "include",
                body: JSON.stringify({ password })
            });
            if (deleteResponse.status === 403) {
                continue;
            }
            if (!deleteResponse.ok) {
                throw new Error(`Could not delete test user ${testUser.email}: ${deleteResponse.status}`);
            }
            return;
        }

        throw new Error(`Could not delete test user ${testUser.email} with the registered passwords`);
    });
}

async function deleteEntityIfPresent(
    deleteById: (id: number) => Promise<unknown>,
    id: number
) {
    try {
        await deleteById(id);
    } catch (error) {
        if (error instanceof ApiError && Number(error.status) === 404) {
            return;
        }
        throw error;
    }
}

export function registerTestPoiCleanup(id: number) {
    registerTestCleanup(async () => {
        await loginAs(adminCredentials.email, adminCredentials.password);
        await deleteEntityIfPresent(deletePoiById, id);
    });
}

export function registerTestTourCleanup(id: number) {
    registerTestCleanup(async () => {
        await loginAs(adminCredentials.email, adminCredentials.password);
        await deleteEntityIfPresent(deleteTourById, id);
    });
}

export async function preserveUserBanState(id: number, ensureUnbanned = false) {
    await loginAs(adminCredentials.email, adminCredentials.password);
    const originalUser = await getUserById(id);

    registerTestCleanup(async () => {
        await loginAs(adminCredentials.email, adminCredentials.password);
        const currentUser = await getUserById(id);
        if (currentUser.isBanned !== originalUser.isBanned) {
            await changeIsUserBanned(id);
        }
    });

    if (ensureUnbanned && originalUser.isBanned) {
        await changeIsUserBanned(id);
    }
}
