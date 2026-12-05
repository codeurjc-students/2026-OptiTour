import { useLocation, useParams } from "react-router-dom";
import TourBuilder from "../../../components/tour-builder/tour-builder";
import type { TourDTO } from "../../../dto/tour-dto";
import { editTourById } from "../../../service/tour-service";

export default function EditTourPage() {
    const { id } = useParams();
    const location = useLocation();
    const tour = (location.state as { tour?: TourDTO } | null)?.tour;

    if (!tour) {
        return (
            <p role="status">
                No se han proporcionado los datos del tour {id}. Vuelve a la gestión de tours y selecciona Editar.
            </p>
        );
    }

    return <TourBuilder
        key={tour.id}
        tour={tour}
        onSubmit={(data) => editTourById(parseInt(id!), data)}
        modal={(response) => ({
            showModal: true,
            modalTitle: "Tour editado",
            modalMessage: `Se ha editado el tour ${response.name} \n ¿Quieres ver su detalle?`,
            navButton: true,
            navButtonText: "Sí, ver detalle",
            navUrl: `/tour/${response.id}`,
            buttonText: "No, volver al panel",
        })}
    />;
}
