import { afterEach, expect, test, vi } from "vitest";
import { cleanup, render, screen } from "@testing-library/react";
import "@testing-library/jest-dom/vitest";
import { MemoryRouter, Route, Routes } from "react-router";
import ProtectedLayout from "../../../src/layouts/protected-layout";
import { useAuthStore } from "../../../src/store/auth-store";

vi.mock("zustand/middleware", () => ({
    persist: (config: unknown) => config
}));

vi.mock("../../../src/components/navbar/navbar", () => ({ default: () => null }));
vi.mock("../../../src/components/footer/footer", () => ({ default: () => null }));

afterEach(() => {
    cleanup();
    useAuthStore.setState({ loggedUser: null });
});

function renderTourBuilder() {
    return render(
        <MemoryRouter initialEntries={["/tour-builder"]}>
            <Routes>
                <Route element={<ProtectedLayout />}>
                    <Route path="/tour-builder" element={<div>Constructor de rutas</div>} />
                </Route>
                <Route path="/unauthorized" element={<div>Acceso denegado</div>} />
            </Routes>
        </MemoryRouter>
    );
}

function setLoggedUser(roles: string[]) {
    useAuthStore.setState({
        loggedUser: {
            id: 1,
            email: "user@example.com",
            userName: "Test User",
            isBanned: false,
            createdAt: "",
            roles
        }
    });
}

test("a regular user cannot access the route builder", () => {
    setLoggedUser(["USER"]);

    renderTourBuilder();

    expect(screen.getByText("Acceso denegado")).toBeInTheDocument();
    expect(screen.queryByText("Constructor de rutas")).not.toBeInTheDocument();
});

test("an administrator can access the route builder", () => {
    setLoggedUser(["ADMIN"]);

    renderTourBuilder();

    expect(screen.getByText("Constructor de rutas")).toBeInTheDocument();
});
