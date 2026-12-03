import { expect, test } from 'vitest';
import '@testing-library/jest-dom/vitest';

import { routeSchema } from '../../../src/schemas/route-schema';

test('Route schema accepts valid data and converts the price to a number', () => {
    const image = new File(['image contents'], 'route.png', { type: 'image/png' });

    const result = routeSchema.safeParse({
        name: ' New Tour ',
        description: ' Tour description ',
        price: '12.5',
        images: [image]
    });

    expect(result.success).toBe(true);
    if (result.success) {
        expect(result.data.name).toBe('New Tour');
        expect(result.data.description).toBe('Tour description');
        expect(result.data.price).toBe(12.5);
    }
});

test('Route schema requires at least one image', () => {
    const result = routeSchema.safeParse({
        name: 'New Tour',
        description: 'Tour description',
        price: '12.5',
        images: []
    });

    expect(result.success).toBe(false);
    if (!result.success) {
        expect(result.error.issues.some((issue) => issue.message === 'Debes seleccionar al menos una imagen'))
            .toBe(true);
    }
});

test('Route schema rejects files that are not images', () => {
    const file = new File(['text'], 'notes.txt', { type: 'text/plain' });

    const result = routeSchema.safeParse({
        name: 'New Tour',
        description: 'Tour description',
        price: '12.5',
        images: [file]
    });

    expect(result.success).toBe(false);
    if (!result.success) {
        expect(result.error.issues.some((issue) => issue.message === 'Solo se permiten imágenes JPG, PNG o WEBP'))
            .toBe(true);
    }
});
