import { afterEach, beforeEach, expect, test, vi } from "vitest";
import { cleanup, render, screen, waitFor } from "@testing-library/react";
import "@testing-library/jest-dom/vitest";
import { MemoryRouter, Route, Routes } from "react-router-dom";
import type { UserDTO } from "../../../src/dto/user-dto";
import MyProfile from "../../../src/routes/my-profile/my-profile";
import UserProfile from "../../../src/routes/admin/user-management/user-profile";
import * as userService from "../../../src/service/user-service";
import { useAuthStore } from "../../../src/store/auth-store";

vi.mock("zustand/middleware", () => ({
    persist: (config: unknown) => config
}));

vi.mock("../../../src/service/user-service");

function createUser(roles: string[]): UserDTO {
    return {
        id: 7,
        email: "example@example.com",
        userName: "Example User",
        phoneNumber: "111 111 111",
        roles,
        isBanned: false,
        createdAt: "2026-06-05"
    };
}

function renderAdminViewedProfile() {
    return render(
        <MemoryRouter initialEntries={["/admin/users/7"]}>
            <Routes>
                <Route path="/admin/users/:id" element={<UserProfile />} />
            </Routes>
        </MemoryRouter>
    );
}

beforeEach(() => {
    vi.clearAllMocks();
    useAuthStore.setState({ loggedUser: null, imageVersion: 0 });
});

afterEach(() => {
    cleanup();
});

test("my profile shows the Admin badge for an administrator", () => {
    useAuthStore.setState({ loggedUser: createUser(["ADMIN"]) });

    const { container } = render(
        <MemoryRouter>
            <MyProfile />
        </MemoryRouter>
    );

    expect(container.querySelector(".ot-profile__role")).toHaveTextContent("Admin");
});

test("my profile does not show the Admin badge for a regular user", () => {
    useAuthStore.setState({ loggedUser: createUser(["USER"]) });

    const { container } = render(
        <MemoryRouter>
            <MyProfile />
        </MemoryRouter>
    );

    expect(container.querySelector(".ot-profile__role")).not.toBeInTheDocument();
});

test("admin-viewed profile shows the Admin badge for an administrator", async () => {
    vi.mocked(userService.getUserById).mockResolvedValue(createUser(["ADMIN"]));

    const { container } = renderAdminViewedProfile();

    await waitFor(() => {
        expect(container.querySelector(".ot-profile__role")).toHaveTextContent("Admin");
    });
    expect(userService.getUserById).toHaveBeenCalledWith(7);
});

test("admin-viewed profile does not show the Admin badge for a regular user", async () => {
    vi.mocked(userService.getUserById).mockResolvedValue(createUser(["USER"]));

    const { container } = renderAdminViewedProfile();

    expect(await screen.findByText("Example User")).toBeInTheDocument();
    expect(container.querySelector(".ot-profile__role")).not.toBeInTheDocument();
});
