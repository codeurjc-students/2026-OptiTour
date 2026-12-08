// @ts-ignore
process.env.NODE_TLS_REJECT_UNAUTHORIZED = "0";

import { expect, test } from "vitest";
import { cleanup, fireEvent, render, screen, waitFor, within } from "@testing-library/react";
import { MemoryRouter, Route, Routes } from "react-router-dom";
import "@testing-library/jest-dom/vitest";
import TourManagement from "../../../src/routes/admin/tour-management/tour-management";
import { getPoisByPage } from "../../../src/service/point-of-interest-service";
import { loginAs, registerTestTourCleanup } from "../integration-test-setup";
import TourDetail from "../../../src/routes/tour-detail/tour-detail";
import { createTour, getToursByPage, uploadTourImages } from "../../../src/service/tour-service";

test("Checks if tour management loads pages from API when using pagination bar", async () => {
    await loginAs("admin@optitour.com", "Admin1234");

    const { container } = render(
        <MemoryRouter>
            <TourManagement />
        </MemoryRouter>
    );

    // Page 1 (API page 0, 10 tours)
    await waitFor(() => {
        expect(container.querySelectorAll(".ot-tour-list-item").length).toBe(10);
    }, { timeout: 10000 });

    expect(screen.getByText("Madrid, España")).toBeInTheDocument();
    expect(screen.getByText("Santiago de Compostela, España")).toBeInTheDocument();
    expect(screen.queryByText("París, Francia")).not.toBeInTheDocument();

    const page1Button = screen.getByRole("button", { name: "Página 1" });
    const page2Button = screen.getByRole("button", { name: "Página 2" });
    expect(page1Button).toHaveAttribute("aria-current", "page");

    // Navigate to page 2 (API page 1)
    fireEvent.click(page2Button);

    expect(await screen.findByText("París, Francia", {}, { timeout: 10000 })).toBeInTheDocument();
    expect(screen.getByText("Nueva York, EE. UU.")).toBeInTheDocument();
    expect(screen.queryByText("Madrid, España")).not.toBeInTheDocument();
    expect(container.querySelectorAll(".ot-tour-list-item").length).toBe(10);
    expect(page2Button).toHaveAttribute("aria-current", "page");
}, 20000);

test('Checks if poi is delete from database correctly', async () => {
    await loginAs("admin@optitour.com", "Admin1234");

    const pois = await getPoisByPage(0, 1);
    if (pois.content.length === 0) {
        throw new Error("Cannot create a test tour because there are no POIs available.");
    }

    const testTour = await createTour({
        name: `Test tour ${Date.now()}`,
        description: "Temporary tour created by the frontend integration test.",
        price: 0,
        selectedPois: { idList: [pois.content[0].id] }
    });
    registerTestTourCleanup(testTour.id);
    await uploadTourImages(
        [new File(["test image"], "test-tour.png", { type: "image/png" })],
        testTour.id
    );

    const firstPage = await getToursByPage(0, 10);
    let targetPage = -1;
    for (let pageNumber = 0; pageNumber < firstPage.page.totalPages; pageNumber++) {
        const page = pageNumber === 0
            ? firstPage
            : await getToursByPage(pageNumber, 10);
        if (page.content.some((tour) => tour.id === testTour.id)) {
            targetPage = pageNumber;
            break;
        }
    }
    if (targetPage < 0) {
        throw new Error(`Could not find newly created tour ${testTour.id} in the paginated list.`);
    }

    const { container } = render(
        <MemoryRouter>
            <TourManagement />
        </MemoryRouter>
    );

    await waitFor(() => {
        expect(container.querySelectorAll(".ot-tour-list-item").length).toBe(10);
    }, { timeout: 10000 });

    if (targetPage > 0) {
        fireEvent.click(await screen.findByRole("button", { name: `Página ${targetPage + 1}` }));
    }

    const testTourTitle = await screen.findByText(testTour.name);
    const testTourCard = testTourTitle.closest<HTMLElement>(".ot-tour-list-item");
    if (!testTourCard) {
        throw new Error(`Could not find the list item for tour ${testTour.id}.`);
    }
    fireEvent.click(within(testTourCard).getByRole("button", { name: "Eliminar" }));

    const confirmButton = await screen.findByRole('button', { name: "Sí, borrar" });
    fireEvent.click(confirmButton);

    const confirmMessage = await screen.findByText(/^Se ha eliminado correctamente el tour /);
    expect(confirmMessage).toBeInTheDocument();

    cleanup();

    render(
        <MemoryRouter initialEntries={[`/tour/${testTour.id}`]}>
            <Routes>
                <Route path="/tour/:id" element={<TourDetail />} />
            </Routes>
        </MemoryRouter>
    );

    const errorTitle = await screen.findByText("404: Tour no encontrado");
    expect(errorTitle).toBeInTheDocument();
}, 20000);