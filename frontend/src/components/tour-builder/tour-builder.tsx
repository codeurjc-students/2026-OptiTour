import { Container, Row, Col, Button, Form } from "react-bootstrap";
import { useEffect, useState } from "react";
import { FormProvider, useForm } from "react-hook-form";
import { zodResolver } from "@hookform/resolvers/zod";
import { useNavigate } from "react-router-dom";
import type z from "zod";
import InteractiveMap from "../interactive-map/interactive-map";
import ListItem from "../list-item/list-item";
import PanelSearch from "../panel-search/panel-search";
import PaginationBar from "../pagination-bar/pagination-bar";
import Spinner from "../spinner/spinner";
import ErrorCard from "../error-card/error-card";
import TourFieldsCard from "../tour-fields-card/tour-fields-card";
import type { PointOfInterestDTO } from "../../dto/point-of-interest-dto";
import type { TourDTO } from "../../dto/tour-dto";
import { getPoisByPage } from "../../service/point-of-interest-service";
import { API_BASE_URL } from "../../service/api-config";
import { routeSchema } from "../../schemas/route-schema";
import { deleteTourImage, editTourById, uploadTourImages } from "../../service/tour-service";
import "./tour-builder.css";
import type { TourCreateDTO } from "../../dto/tour-create-dto";

type CreateTourInput = z.input<typeof routeSchema>;
type CreateTourData = z.output<typeof routeSchema>;

interface TourModalState {
    showModal: boolean;
    modalTitle: string;
    modalMessage: string;
    navButton: boolean;
    navButtonText: string;
    navUrl: string;
    buttonText: string;
}

interface TourBuilderProps {
    tour?: TourDTO;
    onSubmit: (body: TourCreateDTO) => Promise<TourDTO>;
    modal: (response: TourDTO) => TourModalState;
}

function getVisiblePois(pagePois: PointOfInterestDTO[], tour?: TourDTO) {
    const tourPoisNotOnPage = tour?.pois?.filter(
        (tourPoi) => !pagePois.some((pagePoi) => pagePoi.id === tourPoi.id)
    ) ?? [];
    return [...tourPoisNotOnPage, ...pagePois];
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

export default function TourBuilder({ tour, onSubmit, modal }: TourBuilderProps) {
    const [pois, setPois] = useState<PointOfInterestDTO[]>([]);
    const [isLoading, setIsLoading] = useState<boolean>(true);
    const [error, setError] = useState<string | null>(null);
    const [totalPages, setTotalPages] = useState<number>(0);
    const [currentPage, setCurrentPage] = useState<number>(0);
    const [selectedPois, setSelectedPois] = useState<PointOfInterestDTO[]>(tour?.pois ?? []);
    const [showForm, setShowForm] = useState<boolean>(false);
    const [isSubmitLoading, setIsSubmitLoading] = useState<boolean>(false);
    const [submitError, setSubmitError] = useState<string | null>(null);
    const [pendingTourId, setPendingTourId] = useState<number | null>(null);

    const navigate = useNavigate();

    const methods = useForm<CreateTourInput, undefined, CreateTourData>({
        resolver: zodResolver(routeSchema),
        mode: "onChange",
        defaultValues: tour ? {
            name: tour.name,
            description: tour.description,
            price: tour.price.toString(),
            existingImages: tour.images,
        } : undefined,
    });
    const {
        handleSubmit: handleFormSubmit,
        formState: { isValid },
    } = methods;

    async function handleLoadPois(page: number, size: number) {
        setIsLoading(true);
        try {
            const response = await getPoisByPage(page, size);
            setPois(getVisiblePois(response.content, tour));
            setTotalPages(response.page.totalPages);
            setCurrentPage(page);
        }
        catch (err) {
            if (err instanceof Error) {
                setError(err.message);
            } else {
                setError("Se ha producido un error al cargar los puntos de interés.");
            }
        }
        finally {
            setIsLoading(false);
        }
    }

    async function handleSubmitButton(data: CreateTourData) {
        setIsSubmitLoading(true);
        try {
            const imagesToUpload = data.images ? Array.from(data.images) : [];
            const body = {
                name: data.name,
                description: data.description,
                price: data.price,
                selectedPois: { idList: selectedPois.map((poi) => poi.id) }
            };
            let response: TourDTO;
            if (tour) {
                response = await onSubmit(body);
            } else if (pendingTourId !== null) {
                response = await editTourById(pendingTourId, body);
            } else {
                response = await onSubmit(body);
                setPendingTourId(response.id);
            }

            await uploadTourImages(imagesToUpload, response.id);
            setPendingTourId(null);

            const deletedImageIds = tour ? data.deletedImageIds ?? [] : [];
            await Promise.all(
                deletedImageIds.map((imageId) => deleteTourImage(response.id, imageId))
            );

            navigate("/admin/tours", {
                state: modal(response)
            });
        }
        catch (err) {
            if (err instanceof Error) {
                setSubmitError(err.message);
            } else {
                setSubmitError("Se ha producido un error al crear el tour.");
            }
        }
        finally {
            setIsSubmitLoading(false);
        }
    }

    function handleAddPoi(poi: PointOfInterestDTO) {
        setSelectedPois((selected) => selected.some((item) => item.id === poi.id)
            ? selected
            : [...selected, poi]);
    }

    function handleRemovePoi(poi: PointOfInterestDTO) {
        setSelectedPois((selected) => selected.filter((item) => item.id !== poi.id));
    }

    useEffect(() => {
        let isActive = true;
        getPoisByPage(0, 5)
            .then((response) => {
                if (!isActive) return;
                setPois(getVisiblePois(response.content, tour));
                setTotalPages(response.page.totalPages);
                setCurrentPage(0);
            })
            .catch((err: unknown) => {
                if (!isActive) return;
                if (err instanceof Error) {
                    setError(err.message);
                } else {
                    setError("Se ha producido un error al cargar los puntos de interés.");
                }
            })
            .finally(() => {
                if (isActive) setIsLoading(false);
            });

        return () => {
            isActive = false;
        };
    }, [tour]);

    return (
        <Container fluid className="ot-route-builder">
            <Row className="g-3">
                <Col lg={8} className="order-2 order-lg-1 ot-route-builder__map-col">
                    <InteractiveMap pois={selectedPois} />
                </Col>

                <Col lg={4} className="order-1 order-lg-2">
                    <aside className="ot-route-builder__panel">
                        <div className={`ot-route-builder__form-card${showForm ? "" : " d-none"}${tour ? "" : " ot-route-builder__form-card--create"}`}>
                            <h2 className="ot-panel-subtitle">
                                {tour ? `Editando: ${tour.name}` : "Completa los detalles del tour"}
                            </h2>
                            <FormProvider {...methods}>
                                <Form
                                    noValidate
                                    className="ot-route-builder__form"
                                    onSubmit={handleFormSubmit(handleSubmitButton)}
                                >
                                    <TourFieldsCard tour={tour} />

                                    {submitError && <ErrorCard text={submitError} />}

                                    <div className="ot-route-builder__form-actions">
                                        <Button type="button" className="ot-route-builder__back-btn" onClick={() => { setShowForm(false) }}>
                                            <i className="bi bi-arrow-left me-2" aria-hidden="true" />
                                            Volver
                                        </Button>
                                        <Button
                                            type="submit"
                                            className="ot-route-builder__form-submit"
                                            disabled={!tour && (!isValid || isSubmitLoading)}
                                        >
                                            {tour ? "Editar Tour" : isSubmitLoading ? tour ? "Editando Tour..." : "Creando tour..." : "Crear tour"}
                                        </Button>
                                    </div>
                                </Form>
                            </FormProvider>
                        </div>
                        {!showForm && (
                            <>
                                <h2 className="ot-panel-subtitle">
                                    {tour ? `Editando tour: ${tour.name}` : "¿Qué quieres visitar?"}
                                </h2>
                                <PanelSearch placeholder="Busca puntos de interés" />
                                {error ? <ErrorCard text={error} /> :
                                    <>
                                        <div className="ot-route-builder__results-card">
                                            {isLoading ? <Spinner /> : pois.map((poi) => {
                                                const isSelected = selectedPois.some((selected) => selected.id === poi.id);

                                                return (
                                                    <ListItem
                                                        key={poi.id}
                                                        title={poi.name}
                                                        layout="stacked"
                                                        imageSrc={poi.images?.[0]?.id
                                                            ? `${API_BASE_URL}/image/${poi.images[0].id}`
                                                            : undefined}
                                                        actions={
                                                            <>
                                                                {isSelected ? (
                                                                    <Button className="ot-route-builder__remove-btn" onClick={() => handleRemovePoi(poi)}>
                                                                        Quitar del tour
                                                                    </Button>
                                                                ) : (
                                                                    <Button className="ot-route-builder__add-btn" onClick={() => handleAddPoi(poi)}>
                                                                        Añadir al tour
                                                                    </Button>
                                                                )}

                                                                <Button href={`/point-of-interest/${poi.id}`} variant="outline-dark">
                                                                    Ver detalle
                                                                </Button>
                                                            </>
                                                        }
                                                    />
                                                );
                                            })}

                                            <PaginationBar
                                                totalPages={totalPages}
                                                currentPage={currentPage + 1}
                                                onPageChange={(page) => { handleLoadPois(page - 1, 5) }} className="mt-2" />
                                        </div>

                                        <div className="ot-route-builder__calc-card">
                                            <Button variant="outline-dark" className="ot-route-builder__calc-btn" disabled={!tour && selectedPois.length === 0} onClick={() => { setShowForm(true) }}>
                                                <span className="ot-route-builder__calc-icon">{walkIcon}</span>
                                                Calcular ruta a pie
                                            </Button>
                                            <Button variant="outline-dark" className="ot-route-builder__calc-btn" disabled={!tour && selectedPois.length === 0} onClick={() => { setShowForm(true) }}>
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
