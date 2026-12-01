import z from "zod";

export const routeSchema = z.object({
    name: z.string().trim().min(1, "El nombre es obligatorio"),
    description: z.string().trim().min(1, "La descripción es obligatoria"),
    price: z.string().trim()
        .min(1, "El precio es obligatorio")
        .refine((value) => Number.isFinite(Number(value)), "Introduce un precio válido")
        .transform(Number)
        .pipe(z.number().min(0, "El precio no puede ser negativo")),
    images: z.custom<File[] | FileList>(
        (value) =>
            (typeof FileList !== "undefined" && value instanceof FileList) ||
            (Array.isArray(value) && value.every((file) => typeof File !== "undefined" && file instanceof File))
    ).optional(),
});
