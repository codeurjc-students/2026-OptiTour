import { Card, Form, Row, Col } from 'react-bootstrap';
import './poi-fields-card.css';
import { useEffect, useState } from 'react';
import { useFormContext } from 'react-hook-form';
import type { PointOfInterestDTO } from '../../dto/point-of-interest-dto';
import type { ImageDTO } from '../../dto/image-dto';
import ImageUploadField from '../image-upload-field/image-upload-field';
import InteractiveMap from '../interactive-map/interactive-map';

export interface PoiFieldsCardProps {
    poi?: PointOfInterestDTO;
}

export type PoiFieldsCard = PoiFieldsCardProps;

export default function PoiFieldsCard({ poi }: PoiFieldsCardProps) {
    const [existingImages, setExistingImages] = useState<ImageDTO[]>([]);
    const [editedFields, setEditedFields] = useState<Record<string, boolean>>({});

    const {
        formState: { errors },
        getValues,
        register,
        setValue,
        trigger,
    } = useFormContext();
    const nameRegistration = register("name");
    const descriptionRegistration = register("desc");
    const cityRegistration = register("city");
    const addressRegistration = register("address");
    const latitudeRegistration = register("lat");
    const longitudeRegistration = register("lng");
    const imagesRegistration = register("images");
    register("existingImages");
    register("deletedImageIds");

    const latitude = getValues("lat") ?? poi?.coords.split(",")[0] ?? "";
    const longitude = getValues("lng") ?? poi?.coords.split(",")[1] ?? "";
    const mapPoi: PointOfInterestDTO = {
        id: poi?.id ?? 0,
        name: poi?.name ?? "",
        description: poi?.description ?? "",
        city: poi?.city ?? "",
        address: poi?.address ?? "",
        coords: `${latitude},${longitude}`,
        tours: poi?.tours ?? [],
        images: poi?.images ?? [],
        createdAt: poi?.createdAt ?? "",
    };

    function markFieldEdited(fieldName: string) {
        setEditedFields((currentFields) => ({ ...currentFields, [fieldName]: true }));
    }

    function handleSelectedImagesChange(images: File[]) {
        setValue("images", images.length > 0 ? images : undefined, {
            shouldDirty: true,
            shouldValidate: true
        });
    }

    function handleDeleteExistingImage(deleteIndex: number) {
        const imageToDelete = existingImages[deleteIndex];

        if (imageToDelete?.id) {
            const currentDeleted = (getValues("deletedImageIds") ?? []) as number[];
            setValue("deletedImageIds", [...currentDeleted, imageToDelete.id], { shouldDirty: true });
        }

        const deletedList = existingImages.filter((_image, index) => index !== deleteIndex);
        setExistingImages(deletedList);
        setValue("existingImages", deletedList.length > 0 ? deletedList : undefined, {
            shouldDirty: true,
            shouldValidate: true
        });
        trigger("images");
    }

    function handleLoadImages() {
        if (poi && poi.images) {
            setExistingImages(poi.images);
            setValue("existingImages", poi.images.length > 0 ? poi.images : undefined, {
                shouldValidate: true
            });
            trigger("images");
        }
    }

    useEffect(() => { handleLoadImages() }, [poi]);

    return (
        <Card className="ot-create-poi__card">
            <Form.Group controlId="poiName" className="ot-create-poi__field">
                <Form.Label>Nombre del punto de interés</Form.Label>
                <Form.Control
                    type="text"
                    {...nameRegistration}
                    onChange={(event) => {
                        void nameRegistration.onChange(event);
                        markFieldEdited("name");
                    }}
                    isInvalid={editedFields.name && !!errors.name}
                    isValid={editedFields.name && !errors.name}
                    defaultValue={poi?.name}
                />
                <Form.Control.Feedback type="invalid">
                    {errors.name?.message as string}
                </Form.Control.Feedback>
            </Form.Group>

            <ImageUploadField
                inputId="upload-image"
                inputRegistration={imagesRegistration}
                existingImages={existingImages}
                onImagesChange={handleSelectedImagesChange}
                onRemoveExistingImage={handleDeleteExistingImage}
                errorMessage={typeof errors.images?.message === "string" ? errors.images.message : undefined}
                className="ot-create-poi__field"
            />

            <Form.Group controlId="poiDescription" className="ot-create-poi__field">
                <Form.Label>Descripción</Form.Label>
                <Form.Control
                    as="textarea"
                    rows={4}
                    {...descriptionRegistration}
                    onChange={(event) => {
                        void descriptionRegistration.onChange(event);
                        markFieldEdited("desc");
                    }}
                    isInvalid={editedFields.desc && !!errors.desc}
                    isValid={editedFields.desc && !errors.desc}
                    defaultValue={poi?.description}
                />
                <Form.Control.Feedback type="invalid">
                    {errors.desc?.message as string}
                </Form.Control.Feedback>
            </Form.Group>

            <Row className="g-3 ot-create-poi__field">
                <Col md={6}>
                    <Form.Group controlId="poiCity">
                        <Form.Label>Ciudad</Form.Label>
                        <Form.Control
                            type="text"
                            {...cityRegistration}
                            onChange={(event) => {
                                void cityRegistration.onChange(event);
                                markFieldEdited("city");
                            }}
                            isInvalid={editedFields.city && !!errors.city}
                            isValid={editedFields.city && !errors.city}
                            defaultValue={poi?.city}
                        />
                        <Form.Control.Feedback type="invalid">
                            {errors.city?.message as string}
                        </Form.Control.Feedback>
                    </Form.Group>
                </Col>
                <Col md={6}>
                    <Form.Group controlId="poiAddress">
                        <Form.Label>Dirección</Form.Label>
                        <Form.Control
                            type="text"
                            {...addressRegistration}
                            onChange={(event) => {
                                void addressRegistration.onChange(event);
                                markFieldEdited("address");
                            }}
                            isInvalid={editedFields.address && !!errors.address}
                            isValid={editedFields.address && !errors.address}
                            defaultValue={poi?.address}
                        />
                        <Form.Control.Feedback type="invalid">
                            {errors.address?.message as string}
                        </Form.Control.Feedback>
                    </Form.Group>
                </Col>
            </Row>

            <Row className="g-3 ot-create-poi__field ot-create-poi__field--last">
                <Col md={6}>
                    <Form.Group controlId="poiLat">
                        <Form.Label>Latitud</Form.Label>
                        <Form.Control
                            type="text"
                            placeholder="Ej. 40.4168"
                            {...latitudeRegistration}
                            onChange={(event) => {
                                void latitudeRegistration.onChange(event);
                                markFieldEdited("lat");
                            }}
                            isInvalid={editedFields.lat && !!errors.lat}
                            isValid={editedFields.lat && !errors.lat}
                            defaultValue={poi?.coords.split(',')[0]}
                        />
                        <Form.Control.Feedback type="invalid">
                            {errors.lat?.message as string}
                        </Form.Control.Feedback>
                    </Form.Group>
                </Col>
                <Col md={6}>
                    <Form.Group controlId="poiLng">
                        <Form.Label>Longitud</Form.Label>
                        <Form.Control
                            type="text"
                            placeholder="Ej. -3.7038"
                            {...longitudeRegistration}
                            onChange={(event) => {
                                void longitudeRegistration.onChange(event);
                                markFieldEdited("lng");
                            }}
                            isInvalid={editedFields.lng && !!errors.lng}
                            isValid={editedFields.lng && !errors.lng}
                            defaultValue={poi?.coords.split(',')[1]}
                        />
                        <Form.Control.Feedback type="invalid">
                            {errors.lng?.message as string}
                        </Form.Control.Feedback>
                    </Form.Group>
                </Col>
            </Row>
            <div className="ot-create-poi__map">
                <InteractiveMap pois={[mapPoi]} />
            </div>
        </Card>
    );
}