import { Button } from 'react-bootstrap';
import { Link, useLocation } from 'react-router-dom';
import PanelSearch from '../../../components/panel-search/panel-search';
import ListItem from '../../../components/list-item/list-item';
import PaginationBar from '../../../components/pagination-bar/pagination-bar';
import { useEffect, useState } from 'react';
import type { TourDTO } from '../../../dto/tour-dto';
import { deleteTourById, getToursByPage } from '../../../service/tour-service';
import Spinner from '../../../components/spinner/spinner';
import ErrorCard from '../../../components/error-card/error-card';
import { API_BASE_URL } from '../../../service/api-config';
import './tour-management.css';
import ActionModal from '../../../components/action-modal/action-modal';
import FeedbackModal from '../../../components/feedback-modal/feedback-modal';

export function meta() {
    return [
        { title: "Gestión de Tours | OptiTour" },
    ];
}

export default function GestionToursPage() {
    const location = useLocation();
    const [tours, setTours] = useState<TourDTO[]>([]);
    const [isLoading, setIsLoading] = useState<boolean>(false);
    const [error, setError] = useState<string | null>(null);
    const [totalPages, setTotalPages] = useState<number>(0);
    const [currentPage, setCurrentPage] = useState<number>(0);
    const [isLoadingDelete, setIsLoadingDelete] = useState<boolean>(false);
    const [deleteError, setDeleteError] = useState<string | null>(null);
    const [showActionModal, setShowActionModal] = useState<boolean>(false);
    const [tourToDelete, setTourToDelete] = useState<TourDTO>();
    const [showFeedbackModal, setShowFeedbackModal] = useState<boolean>(location.state?.showModal);
    const [feedbackModalMessage, setFeedbackModalMessage] = useState<string>(location.state?.modalMessage);
    const [feedbackModalTitle, setFeedbackModalTitle] = useState<string>(location.state?.modalTitle);
    const [modalButtonText, setModalButtonText] = useState<string>(location.state?.buttonText);
    const [feedbackModalNavButton, setFeedbackModalNavButton] = useState<boolean>(location.state?.navButton);
    const [feedbackModalNavButtonText, setFeedbackModalNavButtonText] = useState<string>(location.state?.navButtonText);
    const [feedbackModalNavUrl, setFeedbackModalNavUrl] = useState<string>(location.state?.navUrl);

    async function handleLoadTours(page: number, size: number) {
        setIsLoading(true);
        setError(null);
        try {
            const response = await getToursByPage(page, size);
            setTours(response.content);
            setTotalPages(response.page.totalPages);

            setCurrentPage(page);
        }
        catch (err) {
            err instanceof Error
                ? setError(err.message)
                : setError("Se ha producido un error al cargar los tours.");
        }
        finally {
            setIsLoading(false);
        }
    }

    async function handleDeleteTour(id: number) {
        setIsLoadingDelete(true);
        try {
            const response = await deleteTourById(id);
            setTours(tours.filter((tour) => { return tour.id != response.id }));
            setShowFeedbackModal(true);
            setFeedbackModalMessage("Se ha eliminado correctamente el tour " + response.name);
            setFeedbackModalTitle("Se ha eliminado correctamente");
            setModalButtonText("Entendido");
            setFeedbackModalNavButton(false);
            setFeedbackModalNavButtonText("Sí, ver detalle");
            setFeedbackModalNavUrl(`/tour/${id}`);

            // If tour list is empty after deletion, screen will be empty.
            // If admin deletes the last tour in the page, we go to the last page
            if (tours.length === 1) {
                const newCurrentPage = currentPage - 1;
                setCurrentPage(newCurrentPage);

                const newTotalPages = totalPages - 1;
                setTotalPages(newTotalPages);

                handleLoadTours(currentPage - 1, 10);
            }
        }
        catch (err) {
            err instanceof Error
                ? setDeleteError(err.message)
                : setDeleteError("Se ha producido un error al borrar el tour " + id);
        }
        finally {
            setIsLoadingDelete(false);
        }
    }

    function handleOpenActionModal(tour: TourDTO) {
        setShowActionModal(true);
        setTourToDelete(tour);
    }

    function handleDeleteActionModalClose() {
        setShowActionModal(false);
        window.history.replaceState({}, '');
    }

    function handleFeedbackModalClose() {
        setShowFeedbackModal(false);
        window.history.replaceState({}, '');
    }


    useEffect(() => { handleLoadTours(0, 10) }, []);
    return (
        <>
            <ActionModal
                show={showActionModal}
                onHide={handleDeleteActionModalClose}
                title="¿Seguro que quieres borrar este tour?"
                message={tourToDelete ? `Se borrará permanentemente el siguiente tour:\n${tourToDelete!.name}\nSe desvincularán los puntos de interés asociados y las imágenes también serán eliminadas del sistema.` : ""}
                actionButtonHandler={() => { handleDeleteTour(tourToDelete!.id); handleDeleteActionModalClose() }}
                actionButtonText={isLoadingDelete ? "Borrando..." : "Sí, borrar"}
                closeButtonText="No, volver al panel"
                actionError={deleteError!}
            />

            <FeedbackModal
                show={showFeedbackModal}
                onHide={handleFeedbackModalClose}
                title={feedbackModalTitle}
                message={feedbackModalMessage}
                buttonText={modalButtonText}
                navButton={feedbackModalNavButton}
                navButtonText={feedbackModalNavButtonText}
                navUrl={feedbackModalNavUrl}
            />

            <div>
                <div className="ot-panel-header">
                    <h1 className="ot-panel-title">Gestión de tours</h1>
                    <Link to="/tour-builder" className="btn ot-panel-action ot-panel-action--inline text-decoration-none">
                        <i className="bi bi-plus-circle" />
                        Crear tour público
                    </Link>
                </div>

                <h2 className="ot-panel-subtitle">Lista de tours</h2>
                <PanelSearch placeholder="Busca tours por nombre" />

                {deleteError && <ErrorCard text={deleteError} />}

                <div className="ot-tour-list-container">
                    {isLoading ? (
                        <Spinner />
                    ) : error ? (
                        <ErrorCard text={error} />
                    ) : (
                        tours.map((tour, index) => (
                            <div
                                key={tour.id}
                                className="ot-tour-list-item"
                                style={{
                                    animationDelay: `${index * 0.05}s`
                                }}
                            >
                                <ListItem
                                    imageSrc={tour.images && tour.images.length > 0 ? `${API_BASE_URL}/image/${tour.images[0].id}` : undefined}
                                    title={tour.name}
                                    actions={
                                        <>
                                            <Link
                                                className="btn btn-primary"
                                                to={`/admin/tours/edit/${tour.id}`}
                                                state={{ tour }}
                                                id="editButton"
                                            >
                                                <i className="bi bi-pencil me-2" />
                                                Editar
                                            </Link>
                                            <Button as={Link as any} to={`/tour/${tour.id}`}>
                                                <i className="bi bi-eye me-2" />
                                                Ver detalle
                                            </Button>
                                            <Button variant="outline-danger" onClick={() => { handleOpenActionModal(tour) }}>
                                                <i className="bi bi-trash3 me-2" />
                                                Eliminar
                                            </Button>
                                        </>
                                    }
                                />
                            </div>
                        ))
                    )}
                </div>

                <PaginationBar
                    totalPages={totalPages}
                    currentPage={currentPage + 1}
                    onPageChange={(page) => { handleLoadTours(page - 1, 10) }} className="mt-4 pt-2" />
            </div>
        </>
    );
}