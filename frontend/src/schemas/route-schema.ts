import z from "zod";

export const routeSchema = z.object({
    name: z.string().trim().min(1, "El nombre es obligatorio"),
    description: z.string().trim().min(1, "La descripción es obligatoria"),
    images: z.custom<FileList>(
        (value) => typeof FileList !== "undefined" && value instanceof FileList
    ).optional(),
});
