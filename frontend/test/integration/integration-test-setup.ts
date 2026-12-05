import { afterAll, afterEach, beforeAll, beforeEach } from "vitest";
import type { PointOfInterestCreateDTO } from "../../src/dto/point-of-interest-create-dto";
import { API_BASE_URL } from "../../src/service/api-config";
import { login } from "../../src/service/auth-service";
import { ApiError } from "../../src/service/api-error";
import {
    changeIsUserBanned,
    getPagedUsers,
    getUserById
} from "../../src/service/user-service";
import {
    deletePoiById,
    editPoiById,
    getPoiById
} from "../../src/service/point-of-interest-service";
import {
    deleteTourById,
    getTourById
} from "../../src/service/tour-service";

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
        const res = await originalFetch(input, { ...init, headers });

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

async function deleteEntityIfPresent<T>(
    getById: (id: number) => Promise<T>,
    deleteById: (id: number) => Promise<unknown>,
    id: number
) {
    try {
        await getById(id);
    } catch (error) {
        if (error instanceof ApiError && Number(error.status) === 404) {
            return;
        }
        throw error;
    }

    await deleteById(id);
}

export function registerTestPoiCleanup(id: number) {
    registerTestCleanup(async () => {
        await loginAs(adminCredentials.email, adminCredentials.password);
        await deleteEntityIfPresent(getPoiById, deletePoiById, id);
    });
}

export function registerTestPoiRestore(id: number, poi: PointOfInterestCreateDTO) {
    registerTestCleanup(async () => {
        await loginAs(adminCredentials.email, adminCredentials.password);
        await editPoiById(id, poi);
    });
}

export function registerTestTourCleanup(id: number) {
    registerTestCleanup(async () => {
        await loginAs(adminCredentials.email, adminCredentials.password);
        await deleteEntityIfPresent(getTourById, deleteTourById, id);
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
