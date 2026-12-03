import type { ImageDTO } from "./image-dto";
import type { PointOfInterestDTO } from "./point-of-interest-dto";

export interface TourDTO {
    id: number,
    name: string,
    description: string,
    isPublic: boolean,
    price: number,
    pois: PointOfInterestDTO[];
    images: ImageDTO[]
}