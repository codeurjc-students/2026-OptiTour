import { afterEach, expect, test, vi } from 'vitest';
import { cleanup, fireEvent, render, screen } from '@testing-library/react';
import '@testing-library/jest-dom/vitest';

import ImageUploadField from '../../../src/components/image-upload-field/image-upload-field';

afterEach(() => {
    cleanup();
    vi.unstubAllGlobals();
});

test('Image upload field reports selected images and removes them', () => {
    const onImagesChange = vi.fn();
    const revokeObjectURL = vi.fn();
    const NativeURL = globalThis.URL;
    class MockURL extends NativeURL {
        static createObjectURL = vi.fn().mockReturnValue('blob:route-image');
        static revokeObjectURL = revokeObjectURL;
    }
    vi.stubGlobal('URL', MockURL);

    const image = new File(['image contents'], 'route.png', { type: 'image/png' });

    render(
        <ImageUploadField
            inputId="route-images"
            inputRegistration={{
                name: 'images',
                onChange: vi.fn(),
                onBlur: vi.fn(),
                ref: vi.fn()
            }}
            onImagesChange={onImagesChange}
        />
    );

    fireEvent.change(document.getElementById('route-images')!, {
        target: { files: [image] }
    });

    expect(screen.getByAltText('Imagen 1')).toHaveAttribute('src', 'blob:route-image');
    expect(onImagesChange).toHaveBeenLastCalledWith([image]);

    fireEvent.click(screen.getByRole('button', { name: 'Eliminar imagen 1' }));

    expect(screen.queryByAltText('Imagen 1')).not.toBeInTheDocument();
    expect(onImagesChange).toHaveBeenLastCalledWith([]);
    expect(revokeObjectURL).toHaveBeenCalledWith('blob:route-image');
});
