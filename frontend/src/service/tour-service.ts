import type { TourDTO } from "../dto/tour-dto";
import type { PageResponse } from "../routes/page-response";
import { ApiError } from "./api-error";
import { API_BASE_URL } from "./api-config";
import type { TourCreateDTO } from "../dto/tour-create-dto";
import type { ImageDTO } from "../dto/image-dto";

const base_tour_url = 'tour';

export async function getToursByPage(page: number, size: number): Promise<PageResponse<TourDTO>> {
    const url = `${API_BASE_URL}/${base_tour_url}/?page=${page}&size=${size}`;

    const response = await fetch(url);

    if (!response.ok) {
        const errorData = await response.json();
        throw new Error(errorData.message);
    }

    return await response.json();
}

export async function getTourById(id: number) {
    const url = `${API_BASE_URL}/${base_tour_url}/${id}`;

    const response = await fetch(url);

    if (!response.ok) {
        const errorData = await response.json();
        throw new ApiError(errorData.message, errorData.status, errorData.error);
    }

    return await response.json();
}

export async function deleteTourById(id: number) {
    const url = `${API_BASE_URL}/${base_tour_url}/${id}`;

    const response = await fetch(url, {
        credentials: "include",
        method: "DELETE"
    });

    if (!response.ok) {
        const errorData = await response.json();
        throw new ApiError(errorData.message, errorData.status, errorData.error);
    }

    return await response.json();
}

export async function createTour(body: TourCreateDTO): Promise<TourDTO> {
    const url = `${API_BASE_URL}/${base_tour_url}/`;

    const response = await fetch(url, {
        headers: { "Content-Type": "application/json" },
        method: "POST",
        credentials: "include",
        body: JSON.stringify(body)
    });

    if (!response.ok) {
        const errorData = await response.json();
        throw new ApiError(errorData.message, errorData.status, errorData.error);
    }

    return await response.json();
}

export async function uploadTourImages(images: File[], id: number): Promise<ImageDTO[]> {
    if (images.length === 0) return [];

    const url = `${API_BASE_URL}/${base_tour_url}/${id}/image`;
    const formData = new FormData();
    images.forEach((image) => formData.append("file", image));

    const response = await fetch(url, {
        method: "POST",
        credentials: "include",
        body: formData
    });

    if (!response.ok) {
        const errorData = await response.json();
        throw new ApiError(errorData.message, errorData.status, errorData.error);
    }

    return await response.json();
}

export async function editTourById(id: number, newTour: TourCreateDTO) {
    const url = `${API_BASE_URL}/${base_tour_url}/${id}`;

    const response = await fetch(url, {
        headers: { "Content-Type": "application/json" },
        method: "PUT",
        credentials: "include",
        body: JSON.stringify(newTour)
    });

    if (!response.ok) {
        const errorData = await response.json();
        throw new ApiError(errorData.message, errorData.status, errorData.error);
    }

    return await response.json();
}

export async function deleteTourImage(tourId: number, imageId: number): Promise<void> {
    const url = `${API_BASE_URL}/${base_tour_url}/${tourId}/image/${imageId}`;

    const response = await fetch(url, {
        credentials: "include",
        method: "DELETE"
    });

    if (!response.ok) {
        const errorData = await response.json().catch(() => ({}));
        throw new ApiError(errorData.message, errorData.status, errorData.error);
    }
}