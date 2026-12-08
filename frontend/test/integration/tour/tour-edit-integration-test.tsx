import { cleanup, fireEvent, render, screen, waitFor, within } from "@testing-library/react";
import { MemoryRouter, Route, Routes } from "react-router-dom";
import { expect, test } from "vitest";
import "@testing-library/jest-dom/vitest";

import TourManagement from "../../../src/routes/admin/tour-management/tour-management";
import EditTourPage from "../../../src/routes/admin/edit-tour/edit-tour";
import { getToursByPage } from "../../../src/service/tour-service";
import { loginAs } from "../integration-test-setup";
import { API_BASE_URL } from "../../../src/service/api-config";

test("Checks if editing a tour loads its data into the form", async () => {
    await loginAs("admin@optitour.com", "Admin1234");

    const toursResponse = await getToursByPage(0, 10);
    const targetTour = toursResponse.content.find((tour) =>
        tour.pois.length > 0 && tour.images.length > 0
    );
    if (!targetTour) {
        throw new Error("No tour with points of interest and images was available for editing");
    }

    const { container } = render(
        <MemoryRouter initialEntries={["/admin/tours"]}>
            <Routes>
                <Route path="/admin/tours" element={<TourManagement />} />
                <Route path="/admin/tours/edit/:id" element={<EditTourPage />} />
            </Routes>
        </MemoryRouter>
    );

    const tourListItem = await waitFor(() => {
        const item = container
            .querySelector<HTMLAnchorElement>(`a[href="/admin/tours/edit/${targetTour.id}"]`)
            ?.closest<HTMLElement>(".ot-tour-list-item");
        if (!item) {
            throw new Error(`Could not find the tour list item for id ${targetTour.id}`);
        }
        return item;
    }, { timeout: 10000 });
    fireEvent.click(within(tourListItem).getByRole("link", { name: "Editar" }));

    expect(await screen.findByText(`Editando tour: ${targetTour.name}`)).toBeInTheDocument();
    expect(await screen.findAllByRole("button", { name: "Quitar del tour" })).toHaveLength(targetTour.pois.length);

    fireEvent.click(screen.getByRole("button", { name: "Calcular ruta a pie" }));

    expect(screen.getByRole("heading", { name: `Editando: ${targetTour.name}` })).toBeInTheDocument();
    expect(screen.getByLabelText("Nombre")).toHaveValue(targetTour.name);
    expect(screen.getByLabelText("Descripción")).toHaveValue(targetTour.description);
    expect(screen.getByLabelText("Precio (€)")).toHaveValue(targetTour.price);

    targetTour.images.forEach((image, index) => {
        expect(screen.getByAltText(`Imagen existente ${index + 1}`)).toHaveAttribute(
            "src",
            `${API_BASE_URL}/image/${image.id}`
        );
    });

    cleanup();
}, 20000);
