package es.urjc.tfg.optitour.DTO;

import java.util.List;

import jakarta.validation.constraints.NotEmpty;

public record PointOfInterestIdListDTO(
        @NotEmpty(message = "Debes seleccionar al menos un punto de interés.") List<Long> idList) {

}