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

type RouteFormInput = z.input<typeof routeSchema>;
type RouteFormData = z.output<typeof routeSchema>;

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
    const {
        register,
        formState: { errors },
    } = useForm<RouteFormInput, undefined, RouteFormData>({
        resolver: zodResolver(routeSchema),
        mode: "onChange"
    });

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

    function handleAddPoi(poi: PointOfInterestDTO) {
        setSelectedPois([...selectedPois, poi]);
    }

    function handleRemovePoi(poi: PointOfInterestDTO) {
        setSelectedPois(selectedPois.filter((listPoi) => { return listPoi != poi }));
    }

    useEffect(() => { handleLoadPois(0, 5) }, []);

    return (
        <Container fluid className="ot-route-builder">
            <Row className="g-3">
                <Col lg={8} className="ot-route-builder__map-col">
                    <InteractiveMap pois={selectedPois} />
                </Col>

                <Col lg={4}>
                    <aside className="ot-route-builder__panel">
                        {showForm ? (
                            <div className="ot-route-builder__form-card">
                                <h2 className="ot-panel-subtitle">Completa los detalles del tour</h2>
                                <Form
                                    noValidate
                                    className="ot-route-builder__form"
                                    onSubmit={(event) => event.preventDefault()}
                                >
                                    <Form.Group className="ot-route-builder__form-field" controlId="routeName">
                                        <Form.Label>Nombre</Form.Label>
                                        <Form.Control
                                            type="text"
                                            placeholder="Introduce el nombre del tour"
                                            isInvalid={!!errors.name}
                                            {...register("name")}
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
                                            isInvalid={!!errors.description}
                                            {...register("description")}
                                        />
                                        <Form.Control.Feedback type="invalid">
                                            {errors.description?.message}
                                        </Form.Control.Feedback>
                                    </Form.Group>

                                    <Form.Group className="ot-route-builder__form-field" controlId="routeImages">
                                        <Form.Label>Imágenes</Form.Label>
                                        <Button
                                            variant="outline-dark"
                                            className="ot-route-builder__upload-btn"
                                            as="label"
                                            htmlFor="upload-route-images"
                                        >
                                            Subir imágenes
                                        </Button>
                                        <input
                                            {...register("images")}
                                            type="file"
                                            className="d-none"
                                            id="upload-route-images"
                                            accept=".png, .jpg, .webp"
                                            multiple
                                        />
                                        <Form.Control.Feedback type="invalid" className="d-block">
                                            {errors.images?.message}
                                        </Form.Control.Feedback>
                                    </Form.Group>

                                    <div className="ot-route-builder__form-actions">
                                        <Button type="button" className="ot-route-builder__back-btn" onClick={() => { setShowForm(false) }}>
                                            <i className="bi bi-arrow-left me-2" aria-hidden="true" />
                                            Volver
                                        </Button>
                                        <Button type="button" className="ot-route-builder__form-submit">
                                            Crear tour
                                        </Button>
                                    </div>
                                </Form>
                            </div>
                        ) : (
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
                                            <Button variant="outline-dark" className="ot-route-builder__calc-btn" onClick={() => { setShowForm(true) }}>
                                                <span className="ot-route-builder__calc-icon">{walkIcon}</span>
                                                Calcular ruta a pie
                                            </Button>
                                            <Button variant="outline-dark" className="ot-route-builder__calc-btn" onClick={() => { setShowForm(true) }}>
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