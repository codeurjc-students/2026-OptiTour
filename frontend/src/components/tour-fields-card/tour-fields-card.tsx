import { useState } from "react";
import { Form } from "react-bootstrap";
import { useFormContext } from "react-hook-form";
import type z from "zod";
import type { TourDTO } from "../../dto/tour-dto";
import type { ImageDTO } from "../../dto/image-dto";
import { routeSchema } from "../../schemas/route-schema";
import ImageUploadField from "../image-upload-field/image-upload-field";
import "./tour-fields-card.css";

type TourFormInput = z.input<typeof routeSchema>;
type TourFormData = z.output<typeof routeSchema>;

interface TourFieldsCardProps {
    tour?: TourDTO;
}

export default function TourFieldsCard({ tour }: TourFieldsCardProps) {
    const [existingImages, setExistingImages] = useState<ImageDTO[]>(tour?.images ?? []);
    const [editedFields, setEditedFields] = useState<Record<string, boolean>>({});
    const {
        formState: { errors },
        getValues,
        register,
        setValue,
        trigger,
    } = useFormContext<TourFormInput, undefined, TourFormData>();

    const nameRegistration = register("name");
    const descriptionRegistration = register("description");
    const priceRegistration = register("price");
    const imagesRegistration = register("images");
    register("existingImages");
    register("deletedImageIds");

    function markFieldEdited(fieldName: string) {
        setEditedFields((currentFields) => ({ ...currentFields, [fieldName]: true }));
    }

    function handleDeleteExistingImage(deleteIndex: number) {
        const imageToDelete = existingImages[deleteIndex];
        if (imageToDelete) {
            const deletedImageIds = getValues("deletedImageIds") ?? [];
            setValue("deletedImageIds", [...deletedImageIds, imageToDelete.id], { shouldDirty: true });
        }

        const updatedImages = existingImages.filter((_image, index) => index !== deleteIndex);
        setExistingImages(updatedImages);
        setValue("existingImages", updatedImages.length > 0 ? updatedImages : undefined, {
            shouldDirty: true,
            shouldValidate: true,
        });
        void trigger("images");
    }

    return (
        <div className="ot-tour-fields-card">
            <Form.Group className="ot-tour-fields-card__field" controlId="routeName">
                <Form.Label>Nombre</Form.Label>
                <Form.Control
                    type="text"
                    placeholder="Introduce el nombre del tour"
                    isInvalid={editedFields.name && !!errors.name}
                    isValid={editedFields.name && !errors.name}
                    {...nameRegistration}
                    onChange={(event) => {
                        void nameRegistration.onChange(event);
                        markFieldEdited("name");
                    }}
                    defaultValue={tour?.name}
                />
                <Form.Control.Feedback type="invalid">
                    {errors.name?.message}
                </Form.Control.Feedback>
            </Form.Group>

            <Form.Group className="ot-tour-fields-card__field" controlId="routeDescription">
                <Form.Label>Descripción</Form.Label>
                <Form.Control
                    as="textarea"
                    rows={4}
                    placeholder="Describe brevemente el tour"
                    isInvalid={editedFields.description && !!errors.description}
                    isValid={editedFields.description && !errors.description}
                    {...descriptionRegistration}
                    onChange={(event) => {
                        void descriptionRegistration.onChange(event);
                        markFieldEdited("description");
                    }}
                    defaultValue={tour?.description}
                />
                <Form.Control.Feedback type="invalid">
                    {errors.description?.message}
                </Form.Control.Feedback>
            </Form.Group>

            <Form.Group className="ot-tour-fields-card__field" controlId="routePrice">
                <Form.Label>Precio (€)</Form.Label>
                <Form.Control
                    type="number"
                    min="0"
                    step="0.01"
                    placeholder="0.00"
                    isInvalid={editedFields.price && !!errors.price}
                    isValid={editedFields.price && !errors.price}
                    {...priceRegistration}
                    onChange={(event) => {
                        void priceRegistration.onChange(event);
                        markFieldEdited("price");
                    }}
                    defaultValue={tour?.price.toString()}
                />
                <Form.Control.Feedback type="invalid">
                    {errors.price?.message}
                </Form.Control.Feedback>
            </Form.Group>

            <ImageUploadField
                inputId="upload-route-images"
                inputRegistration={imagesRegistration}
                existingImages={existingImages}
                onImagesChange={(images) => {
                    setValue("images", images.length > 0 ? images : undefined, {
                        shouldDirty: true,
                        shouldValidate: true,
                    });
                }}
                onRemoveExistingImage={handleDeleteExistingImage}
                errorMessage={typeof errors.images?.message === "string" ? errors.images.message : undefined}
                className="ot-tour-fields-card__field"
            />
        </div>
    );
}
