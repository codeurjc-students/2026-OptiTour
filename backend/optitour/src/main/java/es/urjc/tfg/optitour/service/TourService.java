package es.urjc.tfg.optitour.service;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import es.urjc.tfg.optitour.DTO.TourCreateDTO;
import es.urjc.tfg.optitour.DTO.TourDTO;
import es.urjc.tfg.optitour.mapper.TourMapper;
import es.urjc.tfg.optitour.model.Image;
import es.urjc.tfg.optitour.model.PointOfInterest;
import es.urjc.tfg.optitour.model.Tour;
import es.urjc.tfg.optitour.repository.PointOfInterestRepository;
import es.urjc.tfg.optitour.repository.TourRepository;

@Service
public class TourService {
    private final TourRepository repository;
    private final PointOfInterestRepository poiRepository;
    private final TourMapper mapper;

    public TourService(TourRepository repository, TourMapper mapper, PointOfInterestRepository poiRepository) {
        this.repository = repository;
        this.mapper = mapper;
        this.poiRepository = poiRepository;
    }

    public void saveTour(Tour tour) {
        repository.save(tour);
    }

    public Tour getTourById(long id) throws ResponseStatusException {
        Optional<Tour> op = repository.findById(id);

        if (op.isPresent()) {
            Tour tour = op.get();
            return tour;
        }

        // We set the exception message in Spanish because we want to show it on screen
        throw new ResponseStatusException(HttpStatus.NOT_FOUND, "No existe ningún tour con el ID " + id + ".");
    }

    public Tour getTourByIdWithImages(long id) {
        Tour tour = getTourById(id);
        if (tour.getImages().isEmpty())
            throw new ResponseStatusException(HttpStatus.NOT_FOUND,
                    "No existe ningún tour completo con el ID " + id + ".");
        return tour;
    }

    public Page<Tour> getPagedTours(Pageable pageable) {
        return repository.findAllWithImages(pageable);
    }

    public TourDTO deleteTourById(long id) {
        Tour deleted = getTourById(id);
        TourDTO dto = mapper.toDTO(deleted);
        repository.delete(deleted);
        return dto;
    }

    public boolean validateRepeatedName(String name) {
        return repository.findByName(name).isEmpty();
    }

    private List<PointOfInterest> createPoiListFromIdList(List<Long> idList) {
        // Tour constructor accepts a PointOfInterest list. We need to convert pois from
        // dto to saved
        // data in database, so we can register the relationship in database

        String city = "";
        List<PointOfInterest> actualPois = new ArrayList<>();
        for (long id : idList) {
            Optional<PointOfInterest> op = poiRepository.findById(id);

            if (op.isEmpty())
                throw new ResponseStatusException(HttpStatus.NOT_FOUND,
                        "No existe ningún punto de interés con el ID " + id + ".");

            PointOfInterest selectedPoi = op.get();
            if (selectedPoi.getImages().isEmpty())
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                        "El punto de interés con ID " + id + " debe tener al menos una imagen.");

            String poiCity = selectedPoi.getCity();
            if (city.isEmpty())
                city = poiCity;
            else if (!city.equals(poiCity))
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                        "Sólo se pueden seleccionar puntos de interés dentro de una misma ciudad.");

            actualPois.add(selectedPoi);
        }

        return actualPois;
    }

    private void associateTourToPoiList(Tour tour, List<PointOfInterest> pois) {
        // We also need to add createdTour to each related poi.
        for (PointOfInterest poi : pois) {
            poi.getTours().add(tour);
            poiRepository.save(poi);
        }
    }

    private void disassociateRemovedPois(Tour tour, List<PointOfInterest> oldList, List<Long> newList) {
        // For tour edition, user can remove pois from tour. We need to reflect this
        // changes in database.
        for (PointOfInterest poi : oldList) {
            if (newList.indexOf(poi.getId()) == -1) {
                List<Tour> tourList = poi.getTours();
                tourList.remove(tour);
                poi.setTours(tourList);
                poiRepository.save(poi);
            }
        }
    }

    public Tour createTour(TourCreateDTO newTour) {
        if (!validateRepeatedName(newTour.name()))
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "Ya exisite un tour con este nombre. Prueba con otro nombre e inténtalo de nuevo.");

        List<PointOfInterest> actualPois = createPoiListFromIdList(newTour.selectedPois().idList());

        Tour createdTour = new Tour(newTour.name(), newTour.description(), actualPois, newTour.price(),
                true);

        associateTourToPoiList(createdTour, actualPois);

        repository.save(createdTour);
        return createdTour;
    }

    public Tour editTourById(long id, TourCreateDTO newTour) {
        Tour target = getTourById(id);
        List<PointOfInterest> oldPoiList = target.getPois();
        List<Long> newPoiList = newTour.selectedPois().idList();
        disassociateRemovedPois(target, oldPoiList, newPoiList);

        target.setName(newTour.name());
        target.setDescription(newTour.description());
        target.setPrice(newTour.price());
        target.setPois(createPoiListFromIdList(newPoiList));

        repository.save(target);
        return target;
    }

    public List<Image> addImagesToTour(long id, List<Image> images) {
        Tour targetTour = getTourById(id);
        if (images == null || images.isEmpty())
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "Debes subir al menos una imagen para completar el tour.");

        for (Image image : images) {
            image.setTour(targetTour);
        }
        targetTour.getImages().addAll(images);
        Tour savedTour = repository.save(targetTour);
        int firstNewImageIndex = savedTour.getImages().size() - images.size();
        return new ArrayList<>(savedTour.getImages().subList(firstNewImageIndex, savedTour.getImages().size()));
    }

    @Transactional
    public void deleteImageFromTour(long tourId, long imageId) {
        Tour target = getTourById(tourId);
        boolean imageExists = target.getImages().stream().anyMatch(image -> image.getId() == imageId);
        if (imageExists && target.getImages().size() == 1)
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "El tour debe conservar al menos una imagen.");

        boolean removed = target.getImages().removeIf(image -> image.getId() == imageId);

        if (!removed)
            throw new ResponseStatusException(HttpStatus.NOT_FOUND,
                    "No existe ninguna imagen con el id " + imageId + " en el tour " + tourId);
    }
}
