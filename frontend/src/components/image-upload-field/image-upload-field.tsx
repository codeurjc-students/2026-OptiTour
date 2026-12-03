import { useEffect, useRef, useState } from 'react';
import { Button, Form } from 'react-bootstrap';
import type { UseFormRegisterReturn } from 'react-hook-form';
import type { ImageDTO } from '../../dto/image-dto';
import { API_BASE_URL } from '../../service/api-config';
import './image-upload-field.css';

interface ImageUploadFieldProps {
    inputId: string;
    inputRegistration: UseFormRegisterReturn;
    existingImages?: ImageDTO[];
    onImagesChange: (images: File[]) => void;
    onRemoveExistingImage?: (index: number) => void;
    errorMessage?: string;
    className?: string;
}

interface SelectedImage {
    file: File;
    previewUrl: string;
}

export default function ImageUploadField({
    inputId,
    inputRegistration,
    existingImages = [],
    onImagesChange,
    onRemoveExistingImage,
    errorMessage,
    className = '',
}: ImageUploadFieldProps) {
    const [selectedImages, setSelectedImages] = useState<SelectedImage[]>([]);
    const previewUrls = useRef(new Set<string>());
    const hasImages = existingImages.length > 0 || selectedImages.length > 0;

    useEffect(() => () => {
        previewUrls.current.forEach((url) => URL.revokeObjectURL(url));
    }, []);

    function handlePreview(event: React.ChangeEvent<HTMLInputElement>) {
        const files = Array.from(event.currentTarget.files ?? []);
        const addedImages = files.map((file) => {
            const previewUrl = URL.createObjectURL(file);
            previewUrls.current.add(previewUrl);
            return { file, previewUrl };
        });
        const updatedImages = [...selectedImages, ...addedImages];

        setSelectedImages(updatedImages);
        onImagesChange(updatedImages.map((image) => image.file));
        event.currentTarget.value = '';
    }

    function handleDeleteSelectedImage(deleteIndex: number) {
        const deletedImage = selectedImages[deleteIndex];
        if (deletedImage) {
            URL.revokeObjectURL(deletedImage.previewUrl);
            previewUrls.current.delete(deletedImage.previewUrl);
        }

        const updatedImages = selectedImages.filter((_image, index) => index !== deleteIndex);
        setSelectedImages(updatedImages);
        onImagesChange(updatedImages.map((image) => image.file));
    }

    return (
        <Form.Group className={`ot-image-upload-field ${className}`}>
            <Form.Label>Imágenes</Form.Label>
            <div className="ot-image-upload-field__images">
                {!hasImages ? (
                    <Button
                        variant="outline-dark"
                        className="ot-image-upload-field__upload-btn"
                        as="label"
                        htmlFor={inputId}
                    >
                        Subir imágenes
                    </Button>
                ) : (
                    <>
                        {existingImages.map((image, index) => (
                            <div className="ot-image-upload-field__image-slot" key={`existing-${image.id}-${index}`}>
                                <img src={`${API_BASE_URL}/image/${image.id}`} alt={`Imagen existente ${index + 1}`} />
                                {onRemoveExistingImage && (
                                    <button
                                        type="button"
                                        className="ot-image-upload-field__remove-image"
                                        aria-label={`Eliminar imagen existente ${index + 1}`}
                                        onClick={() => onRemoveExistingImage(index)}
                                    >
                                        X
                                    </button>
                                )}
                            </div>
                        ))}

                        {selectedImages.map((image, index) => (
                            <div className="ot-image-upload-field__image-slot" key={`${image.file.name}-${index}`}>
                                <img src={image.previewUrl} alt={`Imagen ${index + 1}`} />
                                <button
                                    type="button"
                                    className="ot-image-upload-field__remove-image"
                                    aria-label={`Eliminar imagen ${index + 1}`}
                                    onClick={() => handleDeleteSelectedImage(index)}
                                >
                                    X
                                </button>
                            </div>
                        ))}

                        <Button
                            variant="outline-dark"
                            className="ot-image-upload-field__upload-btn"
                            as="label"
                            htmlFor={inputId}
                            aria-label="Añadir imágenes"
                        >
                            +
                        </Button>
                    </>
                )}
                <input
                    {...inputRegistration}
                    type="file"
                    className="d-none"
                    id={inputId}
                    accept=".png, .jpg, .webp"
                    multiple
                    onChange={(event) => {
                        inputRegistration.onChange(event);
                        handlePreview(event);
                    }}
                />
            </div>
            {errorMessage && (
                <Form.Control.Feedback type="invalid" className="d-block">
                    {errorMessage}
                </Form.Control.Feedback>
            )}
        </Form.Group>
    );
}
