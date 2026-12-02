import { Container, Row, Col, Button, Form } from 'react-bootstrap';
import InteractiveMap from '../../components/interactive-map/interactive-map';
import ListItem from '../../components/list-item/list-item';
import PanelSearch from '../../components/panel-search/panel-search';
import './route-builder.css';
import { useEffect, useState } from 'react';
import type { PointOfInterestDTO } from '../../dto/point-of-interest-dto';
import PaginationBar from '../../components/pagination-bar/pagination-bar';
import { getPoisByPage } from '../../service/point-of-interest-service';
import Spinner from '../../components/spinner/spinner';
import ErrorCard from '../../components/error-card/error-card';
import { API_BASE_URL } from '../../service/api-config';
import { useForm } from 'react-hook-form';
import { zodResolver } from '@hookform/resolvers/zod';
import { routeSchema } from '../../schemas/route-schema';
import type z from 'zod';
import { createTour, uploadTourImages } from '../../service/tour-service';
import { useNavigate } from 'react-router-dom';
import ImageUploadField from '../../components/image-upload-field/image-upload-field';

type CreateTourInput = z.input<typeof routeSchema>;
type CreateTourData = z.output<typeof routeSchema>;

export function meta() {
    return [
        { title: "Creador de Rutas | OptiTour" },
    ];
}

const walkIcon = (
    <svg width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="2"
        strokeLinecap="round" strokeLinejoin="round">
        <circle cx="13" cy="4" r="2" />
        <path d="M13 6.5 10.5 11l3 2.5.5 7.5" />
        <path d="m10.5 11-3 1.5L6 16" />
        <path d="m13.5 13.5 3.5 1.5" />
    </svg>
);

const carIcon = (
    <svg width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="2"
        strokeLinecap="round" strokeLinejoin="round">
        <path d="M5 17h14v-4l-1.8-4.2A2 2 0 0 0 15.4 7H8.6a2 2 0 0 0-1.8 1.2L5 13v4Z" />
        <path d="M5 13h14" />
        <circle cx="8" cy="17" r="1.5" />
        <circle cx="16" cy="17" r="1.5" />
    </svg>
);

export default function RouteBuilderPage() {
    const [pois, setPois] = useState<PointOfInterestDTO[]>([]);
    const [isLoading, setIsLoading] = useState<boolean>(false);
    const [error, setError] = useState<string | null>(null);
    const [totalPages, setTotalPages] = useState<number>(0);
    const [currentPage, setCurrentPage] = useState<number>(0);
    const [selectedPois, setSelectedPois] = useState<PointOfInterestDTO[]>([]);
    const [showForm, setShowForm] = useState<boolean>(false);
    const [isSubmitLoading, setIsSubmitLoading] = useState<boolean>(false);
    const [submitError, setSubmitError] = useState<string | null>(null);
    const [editedFields, setEditedFields] = useState<Record<string, boolean>>({});

    const navigate = useNavigate();

    const {
        register,
        handleSubmit: handleFormSubmit,
        setValue,
        formState: { errors, isValid },
    } = useForm<CreateTourInput, undefined, CreateTourData>({
        resolver: zodResolver(routeSchema),
        mode: "onChange"
    });
    const nameRegistration = register("name");
    const descriptionRegistration = register("description");
    const priceRegistration = register("price");
    const imagesRegistration = register("images");

    function markFieldEdited(fieldName: string) {
        setEditedFields((currentFields) => ({ ...currentFields, [fieldName]: true }));
    }

    async function handleLoadPois(page: number, size: number) {
        setIsLoading(true);
        try {
            const response = await getPoisByPage(page, size);
            setPois(response.content);
            setTotalPages(response.page.totalPages);
            setCurrentPage(page);
        }
        catch (err) {
            err instanceof Error
                ? setError(err.message)
                : setError("Se ha producido un error al cargar los puntos de interés.");
        }
        finally {
            setIsLoading(false);
        }
    }

    async function handleCreateTour(data: CreateTourData) {
        setIsSubmitLoading(true);
        try {
            const imagesToUpload = data.images ? Array.from(data.images) : [];
            const response = await createTour({
                name: data.name,
                description: data.description,
                price: data.price,
                selectedPois: { idList: selectedPois.map((poi) => poi.id) }
            });

            await uploadTourImages(imagesToUpload, response.id);

            navigate("/admin/tours", {
                state: {
                    showModal: true,
                    modalTitle: "Tour creado",
                    modalMessage: `Se ha creado el siguiente tour:\n ${response.name}\n ¿Quieres ver su detalle?`,
                    navButton: true,
                    navButtonText: "Sí, ver detalle",
                    navUrl: `/tour/${response.id}`,
                    buttonText: "No, volver al panel",
                }
            });
        }
        catch (err) {
            err instanceof Error
                ? setSubmitError(err.message)
                : setSubmitError("Se ha producido un error al crear el tour.")
        }
        finally {
            setIsSubmitLoading(false);
        }
    }

    function handleAddPoi(poi: PointOfInterestDTO) {
        setSelectedPois([...selectedPois, poi]);
    }

    function handleRemovePoi(poi: PointOfInterestDTO) {
        setSelectedPois(selectedPois.filter((listPoi) => { return listPoi != poi }));
    }

    function handleImagesChange(images: File[]) {
        setValue("images", images, {
            shouldDirty: true,
            shouldValidate: true
        });
    }

    useEffect(() => { handleLoadPois(0, 5) }, []);

    return (
        <Container fluid className="ot-route-builder">
            <Row className="g-3">
                <Col lg={8} className="order-2 order-lg-1 ot-route-builder__map-col">
                    <InteractiveMap pois={selectedPois} />
                </Col>

                <Col lg={4} className="order-1 order-lg-2">
                    <aside className="ot-route-builder__panel">
                        <div className={`ot-route-builder__form-card${showForm ? '' : ' d-none'}`}>
                            <h2 className="ot-panel-subtitle">Completa los detalles del tour</h2>
                            <Form
                                noValidate
                                className="ot-route-builder__form"
                                onSubmit={handleFormSubmit(handleCreateTour)}
                            >
                                <Form.Group className="ot-route-builder__form-field" controlId="routeName">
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
                                    />
                                    <Form.Control.Feedback type="invalid">
                                        {errors.name?.message}
                                    </Form.Control.Feedback>
                                </Form.Group>

                                <Form.Group className="ot-route-builder__form-field" controlId="routeDescription">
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
                                    />
                                    <Form.Control.Feedback type="invalid">
                                        {errors.description?.message}
                                    </Form.Control.Feedback>
                                </Form.Group>

                                <Form.Group className="ot-route-builder__form-field" controlId="routePrice">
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
                                    />
                                    <Form.Control.Feedback type="invalid">
                                        {errors.price?.message}
                                    </Form.Control.Feedback>
                                </Form.Group>

                                <ImageUploadField
                                    inputId="upload-route-images"
                                    inputRegistration={imagesRegistration}
                                    onImagesChange={handleImagesChange}
                                    errorMessage={typeof errors.images?.message === "string" ? errors.images.message : undefined}
                                    className="ot-route-builder__form-field"
                                />

                                {submitError && <ErrorCard text={submitError} />}

                                <div className="ot-route-builder__form-actions">
                                    <Button type="button" className="ot-route-builder__back-btn" onClick={() => { setShowForm(false) }}>
                                        <i className="bi bi-arrow-left me-2" aria-hidden="true" />
                                        Volver
                                    </Button>
                                    <Button type="submit" className="ot-route-builder__form-submit" disabled={!isValid || isSubmitLoading}>
                                        {isSubmitLoading ? "Creando tour..." : "Crear tour"}
                                    </Button>
                                </div>
                            </Form>
                        </div>
                        {!showForm && (
                            <>
                                <h2 className="ot-panel-subtitle">¿Qué quieres visitar?</h2>
                                <PanelSearch placeholder="Busca puntos de interés" />
                                {error ? <ErrorCard text={error} /> :
                                    <>
                                        <div className="ot-route-builder__results-card">
                                            {isLoading ? <Spinner /> : pois.map((poi) => (
                                                <ListItem
                                                    key={poi.id}
                                                    title={poi.name}
                                                    layout="stacked"
                                                    imageSrc={`${API_BASE_URL}/image/${poi.images[0].id}`}
                                                    actions={
                                                        <>
                                                            {
                                                                selectedPois.includes(poi) ?
                                                                    <Button className="ot-route-builder__remove-btn" onClick={() => handleRemovePoi(poi)}>
                                                                        Quitar del tour
                                                                    </Button>
                                                                    :
                                                                    <Button className="ot-route-builder__add-btn" onClick={() => handleAddPoi(poi)}>
                                                                        Añadir al tour
                                                                    </Button>
                                                            }

                                                            <Button href={`/point-of-interest/${poi.id}`} variant="outline-dark">
                                                                Ver detalle
                                                            </Button>
                                                        </>
                                                    }
                                                />
                                            ))}

                                            <PaginationBar
                                                totalPages={totalPages}
                                                currentPage={currentPage + 1}
                                                onPageChange={(page) => { handleLoadPois(page - 1, 5) }} className="mt-2" />
                                        </div>

                                        <div className="ot-route-builder__calc-card">
                                            <Button variant="outline-dark" className="ot-route-builder__calc-btn" disabled={selectedPois.length === 0} onClick={() => { setShowForm(true) }}>
                                                <span className="ot-route-builder__calc-icon">{walkIcon}</span>
                                                Calcular ruta a pie
                                            </Button>
                                            <Button variant="outline-dark" className="ot-route-builder__calc-btn" disabled={selectedPois.length === 0} onClick={() => { setShowForm(true) }}>
                                                <span className="ot-route-builder__calc-icon">{carIcon}</span>
                                                Calcular ruta en coche
                                            </Button>
                                        </div>
                                    </>
                                }
                            </>
                        )}
                    </aside>
                </Col>
            </Row>
        </Container>
    );
}