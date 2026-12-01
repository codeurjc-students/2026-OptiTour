import type { PointOfInterestIdListDTO } from "./point-of-interest-id-list-dto";

export interface TourCreateDTO {
    name: string,
    description: string,
    price: number,
    selectedPois: PointOfInterestIdListDTO,
}