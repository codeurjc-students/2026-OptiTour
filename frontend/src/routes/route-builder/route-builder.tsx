import TourBuilder from "../../components/tour-builder/tour-builder";
import { createTour } from "../../service/tour-service";

export function meta() {
    return [{ title: "Creador de Rutas | OptiTour" }];
}

export default function RouteBuilderPage() {
    return <TourBuilder
        onSubmit={createTour}
        modal={(response) => ({
            showModal: true,
            modalTitle: "Tour creado",
            modalMessage: `Se ha creado el tour ${response.name}\n ¿Quieres ver su detalle?`,
            navButton: true,
            navButtonText: "Sí, ver detalle",
            navUrl: `/tour/${response.id}`,
            buttonText: "No, volver al panel",
        })}
    />;
}
