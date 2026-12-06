package es.urjc.tfg.optitour.mapper;

import java.util.Collection;
import java.util.List;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.ReportingPolicy;

import es.urjc.tfg.optitour.DTO.PointOfInterestDTO;
import es.urjc.tfg.optitour.DTO.TourNoListDTO;
import es.urjc.tfg.optitour.model.PointOfInterest;
import es.urjc.tfg.optitour.model.Tour;

@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.IGNORE, uses = ImageMapper.class)
public interface PointOfInterestMapper {

    @Mapping(target = "tours", expression = "java(toCompleteTourDTOs(poi.getTours()))")
    PointOfInterestDTO toDTO(PointOfInterest poi);

    TourNoListDTO toTourNoListDTO(Tour tour);

    default List<TourNoListDTO> toCompleteTourDTOs(List<Tour> tours) {
        if (tours == null)
            return null;

        return tours.stream()
                .filter(tour -> !tour.getImages().isEmpty())
                .map(this::toTourNoListDTO)
                .toList();
    }

    @Mapping(target = "images", ignore = true)
    PointOfInterest toDomain(PointOfInterestDTO poiDto);

    List<PointOfInterestDTO> toDTOs(Collection<PointOfInterest> pois);

    List<PointOfInterest> toDomain(Collection<PointOfInterestDTO> poiDtos);
}
