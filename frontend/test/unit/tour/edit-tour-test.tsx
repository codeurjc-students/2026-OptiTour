import { afterEach, beforeEach, expect, test, vi } from 'vitest';
import { cleanup, fireEvent, render, screen } from '@testing-library/react';
import { MemoryRouter, Route, Routes } from 'react-router-dom';
import '@testing-library/jest-dom/vitest';

import EditTourPage from '../../../src/routes/admin/edit-tour/edit-tour';
import type { PointOfInterestDTO } from '../../../src/dto/point-of-interest-dto';
import type { TourDTO } from '../../../src/dto/tour-dto';
import type { PageResponse } from '../../../src/routes/page-response';
import * as poiService from '../../../src/service/point-of-interest-service';
import { API_BASE_URL } from '../../../src/service/api-config';

vi.mock('../../../src/service/point-of-interest-service');
vi.mock('../../../src/service/tour-service');
vi.mock('../../../src/components/interactive-map/interactive-map', () => ({
    default: () => <div data-testid="route-map" />
}));

const selectedPoi: PointOfInterestDTO = {
    id: 21,
    name: 'Selected museum',
    description: 'Museum description',
    city: 'Madrid',
    address: 'Street 21',
    coords: '21,21',
    tours: [],
    images: [],
    createdAt: ''
};

const otherPoi: PointOfInterestDTO = {
    id: 22,
    name: 'Other park',
    description: 'Park description',
    city: 'Madrid',
    address: 'Street 22',
    coords: '22,22',
    tours: [],
    images: [],
    createdAt: ''
};

const existingTour: TourDTO = {
    id: 42,
    name: 'Existing Tour',
    description: 'Description from existing tour',
    isPublic: true,
    price: 12.5,
    pois: [selectedPoi],
    images: [{ id: 101 }, { id: 102 }]
};

const poiPage: PageResponse<PointOfInterestDTO> = {
    content: [otherPoi],
    page: { size: 5, number: 0, totalPages: 1, totalElements: 1 }
};

beforeEach(() => {
    vi.clearAllMocks();
    vi.mocked(poiService.getPoisByPage).mockResolvedValue(poiPage);
});

afterEach(() => {
    cleanup();
});

test('Edit tour page prefills the form with the tour passed in path variable', async () => {
    render(
        <MemoryRouter initialEntries={[{
            pathname: '/admin/tours/edit/42',
            state: { tour: existingTour }
        }]}>
            <Routes>
                <Route path="/admin/tours/edit/:id" element={<EditTourPage />} />
            </Routes>
        </MemoryRouter>
    );

    expect(await screen.findByRole('button', { name: 'Quitar del tour' })).toBeInTheDocument();
    expect(screen.getByText('Selected museum')).toBeInTheDocument();

    fireEvent.click(screen.getByRole('button', { name: 'Calcular ruta a pie' }));

    expect(screen.getByRole('heading', { name: 'Editando: Existing Tour' })).toBeInTheDocument();
    expect(screen.getByLabelText('Nombre')).toHaveValue(existingTour.name);
    expect(screen.getByLabelText('Descripción')).toHaveValue(existingTour.description);
    expect(screen.getByLabelText('Precio (€)')).toHaveValue(existingTour.price);

    existingTour.images.forEach((image, index) => {
        expect(screen.getByAltText(`Imagen existente ${index + 1}`)).toHaveAttribute(
            'src',
            `${API_BASE_URL}/image/${image.id}`
        );
    });
});
