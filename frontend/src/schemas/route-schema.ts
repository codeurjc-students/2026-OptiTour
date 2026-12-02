import z from "zod";

const MAX_FILE_SIZE = 15 * 1024 * 1024;
const ACCEPTED_IMAGE_TYPES = ["image/jpeg", "image/jpg", "image/png", "image/webp"];

export const routeSchema = z.object({
    name: z.string().trim()
        .min(1, "El nombre es obligatorio")
        .max(30, "El nombre no puede superar los 30 caracteres"),
    description: z.string().trim()
        .min(1, "La descripción es obligatoria")
        .max(300, "La descripción no puede superar los 300 caracteres"),
    price: z.string().trim()
        .min(1, "El precio es obligatorio")
        .refine((value) => Number.isFinite(Number(value)), "Introduce un precio válido")
        .transform(Number)
        .pipe(z.number().min(0, "El precio no puede ser negativo")),
    images: z.custom<File[] | FileList>(
        (value) => (
            (typeof FileList !== "undefined" && value instanceof FileList) ||
            (Array.isArray(value) && value.every((file) => typeof File !== "undefined" && file instanceof File))
        ),
        "Debes seleccionar al menos una imagen"
    )
        .refine((files) => files.length > 0, "Debes seleccionar al menos una imagen")
        .refine(
            (files) => Array.from(files).every((file) => file.size <= MAX_FILE_SIZE),
            "Cada imagen debe pesar menos de 15 MB"
        )
        .refine(
            (files) => Array.from(files).every((file) =>
                ACCEPTED_IMAGE_TYPES.includes(file.type) || /\.(jpe?g|png|webp)$/i.test(file.name)
            ),
            "Solo se permiten imágenes JPG, PNG o WEBP"
        ),
});
