import { afterEach, beforeEach, expect, test, vi } from 'vitest';
import { cleanup, fireEvent, render, screen, waitFor } from '@testing-library/react';
import { MemoryRouter, Route, Routes } from 'react-router-dom';
import '@testing-library/jest-dom/vitest';

import RouteBuilder from '../../../src/routes/route-builder/route-builder';
import type { PointOfInterestDTO } from '../../../src/dto/point-of-interest-dto';
import type { TourDTO } from '../../../src/dto/tour-dto';
import type { PageResponse } from '../../../src/routes/page-response';
import * as poiService from '../../../src/service/point-of-interest-service';
import * as tourService from '../../../src/service/tour-service';

vi.mock('../../../src/service/point-of-interest-service');
vi.mock('../../../src/service/tour-service');
vi.mock('../../../src/components/interactive-map/interactive-map', () => ({
    default: () => <div data-testid="route-map" />
}));

const testPois: PointOfInterestDTO[] = [
    { id: 1, name: 'Museum', description: 'Museum description', city: 'Madrid', address: 'Street 1', coords: '1,1', tours: [], images: [{ id: 11 }], createdAt: '' },
    { id: 2, name: 'Park', description: 'Park description', city: 'Madrid', address: 'Street 2', coords: '2,2', tours: [], images: [{ id: 12 }], createdAt: '' },
    { id: 3, name: 'Palace', description: 'Palace description', city: 'Madrid', address: 'Street 3', coords: '3,3', tours: [], images: [{ id: 13 }], createdAt: '' }
];

const testPoiPage: PageResponse<PointOfInterestDTO> = {
    content: testPois,
    page: { size: 5, number: 0, totalPages: 1, totalElements: testPois.length }
};

function renderRouteBuilder() {
    return render(
        <MemoryRouter initialEntries={['/tour-builder']}>
            <Routes>
                <Route path="/tour-builder" element={<RouteBuilder />} />
                <Route path="/admin/tours" element={<div>Tour management</div>} />
            </Routes>
        </MemoryRouter>
    );
}

async function fillValidTourForm() {
    await screen.findAllByRole('button', { name: 'Añadir al tour' });
    for (let i = 0; i < 3; i++) {
        fireEvent.click(screen.getAllByRole('button', { name: 'Añadir al tour' })[0]);
    }

    fireEvent.click(screen.getByRole('button', { name: 'Calcular ruta a pie' }));
    fireEvent.change(screen.getByLabelText('Nombre'), { target: { value: 'New Tour' } });
    fireEvent.change(screen.getByLabelText('Descripción'), { target: { value: 'Tour description' } });
    fireEvent.change(screen.getByLabelText('Precio (€)'), { target: { value: '12.5' } });

    const image = new File(['image contents'], 'route.png', { type: 'image/png' });
    fireEvent.change(document.getElementById('upload-route-images')!, {
        target: { files: [image] }
    });

    await screen.findByAltText('Imagen 1');
    await waitFor(() => {
        expect(screen.getByRole('button', { name: 'Crear tour' })).toBeEnabled();
    });

    return image;
}

beforeEach(() => {
    vi.clearAllMocks();
    const NativeURL = globalThis.URL;
    class MockURL extends NativeURL {
        static createObjectURL = vi.fn().mockReturnValue('blob:route-image');
        static revokeObjectURL = vi.fn();
    }
    vi.stubGlobal('URL', MockURL);
    vi.mocked(poiService.getPoisByPage).mockResolvedValue(testPoiPage);
});

afterEach(() => {
    cleanup();
    vi.unstubAllGlobals();
});

test('Tour builder sends the selected POIs and images to the services', async () => {
    const createdTour: TourDTO = {
        id: 42,
        name: 'New Tour',
        description: 'Tour description',
        isPublic: true,
        price: 12.5,
        pois: testPois,
        images: []
    };
    vi.mocked(tourService.createTour).mockResolvedValue(createdTour);
    vi.mocked(tourService.uploadTourImages).mockResolvedValue([]);

    renderRouteBuilder();

    const image = await fillValidTourForm();
    fireEvent.click(screen.getByRole('button', { name: 'Crear tour' }));

    expect(await screen.findByText('Tour management')).toBeInTheDocument();
    expect(tourService.createTour).toHaveBeenCalledWith({
        name: 'New Tour',
        description: 'Tour description',
        price: 12.5,
        selectedPois: { idList: [1, 2, 3] }
    });
    expect(tourService.uploadTourImages).toHaveBeenCalledWith([image], createdTour.id);
});

test('Tour builder shows an error when the service cannot create the tour', async () => {
    vi.mocked(tourService.createTour).mockRejectedValue(new Error('Tour could not be created'));

    renderRouteBuilder();

    await fillValidTourForm();
    fireEvent.click(screen.getByRole('button', { name: 'Crear tour' }));

    expect(await screen.findByText('Tour could not be created')).toBeInTheDocument();
    expect(screen.queryByText('Tour management')).not.toBeInTheDocument();
    expect(tourService.uploadTourImages).not.toHaveBeenCalled();
});
