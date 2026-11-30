package es.urjc.tfg.optitour.DTO;

import java.util.List;

import es.urjc.tfg.optitour.model.Image;
import jakarta.validation.Valid;
import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record TourCreateDTO(
        @NotBlank(message = "El nombre es obligatorio.")
        @Size(max = 30, message = "El nombre no puede superar los 30 caracteres.")
        String name,

        @NotBlank(message = "La descripción es obligatoria.")
        @Size(max = 300, message = "La descripción no puede superar los 300 caracteres.")
        String description,

        @NotNull(message = "El precio es obligatorio.")
        @DecimalMin(value = "0.0", message = "El precio no puede ser negativo.")
        @DecimalMax(value = "999999.0", message = "El precio no puede superar los 999.999 euros.")
        Double price,

        @NotNull(message = "Debes seleccionar al menos un punto de interés.")
        @Valid
        PointOfInterestIdListDTO selectedPois,

        @NotEmpty(message = "Debes seleccionar al menos una imagen.")
        List<Image> selectedImages) {

}