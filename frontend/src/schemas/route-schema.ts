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
        )
    ).optional(),
    existingImages: z.array(z.object({ id: z.number() })).optional(),
    deletedImageIds: z.array(z.number()).optional(),
}).superRefine((data, ctx) => {
    const files = data.images ? Array.from(data.images) : [];
    const existingImageCount = data.existingImages?.length ?? 0;

    if (files.length + existingImageCount === 0) {
        ctx.addIssue({
            code: z.ZodIssueCode.custom,
            message: "Debes seleccionar al menos una imagen",
            path: ["images"],
        });
    }

    if (!files.every((file) => file.size <= MAX_FILE_SIZE)) {
        ctx.addIssue({
            code: z.ZodIssueCode.custom,
            message: "Cada imagen debe pesar menos de 15 MB",
            path: ["images"],
        });
    }

    if (!files.every((file) =>
        ACCEPTED_IMAGE_TYPES.includes(file.type) || /\.(jpe?g|png|webp)$/i.test(file.name)
    )) {
        ctx.addIssue({
            code: z.ZodIssueCode.custom,
            message: "Solo se permiten imágenes JPG, PNG o WEBP",
            path: ["images"],
        });
    }
});
