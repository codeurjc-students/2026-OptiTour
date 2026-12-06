package es.urjc.tfg.optitour.unit;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import java.sql.Blob;
import java.sql.SQLException;

import javax.sql.rowset.serial.SerialBlob;
import javax.sql.rowset.serial.SerialException;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.web.server.ResponseStatusException;

import es.urjc.tfg.optitour.DTO.PointOfInterestCreateDTO;
import es.urjc.tfg.optitour.DTO.PointOfInterestDTO;
import es.urjc.tfg.optitour.mapper.PointOfInterestMapper;
import es.urjc.tfg.optitour.mapper.TourMapper;
import es.urjc.tfg.optitour.model.Image;
import es.urjc.tfg.optitour.model.PointOfInterest;
import es.urjc.tfg.optitour.model.Tour;
import es.urjc.tfg.optitour.repository.PointOfInterestRepository;
import es.urjc.tfg.optitour.repository.TourRepository;
import es.urjc.tfg.optitour.service.PointOfInterestService;
import es.urjc.tfg.optitour.service.TourService;

public class PointOfInterestServiceTest {

    PointOfInterestRepository repositoryMock;
    TourRepository tourRepositoryMock;
    PointOfInterestMapper mapperMock;
    PointOfInterestService service;
    List<PointOfInterest> pois;
    List<Tour> tours;
    TourMapper tourMapperMock;

    @BeforeEach
    void setUpmocks() throws SerialException, SQLException { // Given: a POI service with mocked repository and sample
                                                             // data
        repositoryMock = mock(PointOfInterestRepository.class);
        tourRepositoryMock = mock(TourRepository.class);
        mapperMock = mock(PointOfInterestMapper.class);

        service = new PointOfInterestService(repositoryMock, mapperMock,
                new TourService(tourRepositoryMock, tourMapperMock, repositoryMock));

        pois = new ArrayList<PointOfInterest>();
        tours = new ArrayList<Tour>();

        for (int i = 0; i < 3; i++) {
            tours.add(new Tour("Test tour " + i, "Test desc " + i));
        }

        for (int i = 0; i < 3; i++) {
            PointOfInterest poi = new PointOfInterest("Poi name " + i, "Poi desc " + i, "sample city", "sample adress",
                    "sample coords");

            List<Image> images = new ArrayList<>();

            for (int j = 0; j < 3; j++) {
                Blob imageFile = new SerialBlob("fake image".getBytes(StandardCharsets.UTF_8));
                Image image = new Image();
                image.setImageFile(imageFile);
                images.add(image);
            }

            poi.setCreatedAt(LocalDateTime.now());
            poi.setImages(images);
            poi.setTours(tours);
            pois.add(poi);
        }

        for (Tour tour : tours) {
            tour.setPois(pois);
        }
    }

    @Test
    @DisplayName("getPoiById should return the correct point of interest")
    void getPoiByIdTest() {
        // Given: the repository returns an optional object with the correct poi
        when(repositoryMock.findById(1)).thenReturn(Optional.of(pois.get(1)));

        // When: we call service method
        PointOfInterest correctResult = service.getPointOfInterestById(1);

        // Then: the received data is correct and not null
        assertNotNull(correctResult);
        assertEquals("Poi name 1", correctResult.getName());
        assertEquals("Poi desc 1", correctResult.getDescription());
        assertEquals("sample city", correctResult.getCity());
        assertEquals("sample adress", correctResult.getAddress());
        assertEquals("sample coords", correctResult.getCoords());
        assertNotNull(correctResult.getTours());
    }

    @Test
    @DisplayName("getPoiById method should throw when is called with bad id")
    void getPoiByIdIncorrectIdTest() {
        // When: we call service method with incorrect id:
        ResponseStatusException ex = assertThrows(ResponseStatusException.class, () -> {
            service.getPointOfInterestById(5);
        });

        // Then: 404 error should be thrown
        assertEquals("404 NOT_FOUND \"No existe ningún punto de interés con el ID 5.\"", ex.getMessage());
    }

    @Test
    @DisplayName("getPagedTours method should return the requested page")
    void getPagedPoisTest() {
        PageRequest pageRequest = PageRequest.of(0, 2);
        when(repositoryMock.findAllWithImages(pageRequest))
                .thenReturn(new PageImpl<>(pois.subList(0, 2), pageRequest, pois.size()));

        Page<PointOfInterest> result = service.getPagedPois(pageRequest);

        assertEquals(2, result.getContent().size());
        assertEquals(3, result.getTotalElements());
        assertEquals("Poi name 0", result.getContent().get(0).getName());
        verify(repositoryMock).findAllWithImages(pageRequest);
    }

    @Test
    @DisplayName("addImagesToPoi should link and add images to the point of interest")
    void addImagesToPoiTest() {
        PointOfInterest poi = pois.get(0);
        poi.getImages().clear();
        Image image = new Image();
        when(repositoryMock.findById(1L)).thenReturn(Optional.of(poi));
        when(repositoryMock.save(poi)).thenReturn(poi);

        List<Image> savedImages = service.addImagesToPoi(1L, List.of(image));

        assertEquals(poi, image.getPoi());
        assertEquals(List.of(image), poi.getImages());
        assertEquals(List.of(image), savedImages);
        verify(repositoryMock).save(poi);
    }

    @Test
    @DisplayName("deleteImageFromPoi should not remove the last image")
    void deleteLastImageFromPoiTest() {
        PointOfInterest poi = pois.get(0);
        Image image = poi.getImages().get(0);
        poi.getImages().clear();
        poi.getImages().add(image);
        image.setId(15);
        when(repositoryMock.findById(0L)).thenReturn(Optional.of(poi));

        ResponseStatusException exception = assertThrows(ResponseStatusException.class,
                () -> service.deleteImageFromPoi(0L, image.getId()));

        assertEquals("400 BAD_REQUEST \"El punto de interés debe conservar al menos una imagen.\"",
                exception.getMessage());
        assertEquals(List.of(image), poi.getImages());
    }

    @Test
    @DisplayName("saveNewPoi should call save repository method")
    public void saveNewPoiTest() {
        // Given: There isn't any Point Of Interest with "New POI" name
        when(repositoryMock.findByName("New POI")).thenReturn(Optional.empty());

        // When: We create a POI with that name
        PointOfInterest result = service
                .saveNewPoi(new PointOfInterestCreateDTO("New POI", "New POI desc", "Test city", "Test address",
                        "1.11111,1.11111"));

        // Then: repository should have saved it and returned object must have the same
        // data.
        verify(repositoryMock).save(any(PointOfInterest.class));
        assertEquals("New POI", result.getName());
        assertEquals("New POI desc", result.getDescription());
        assertEquals("Test city", result.getCity());
        assertEquals("Test address", result.getAddress());
        assertEquals("1.11111,1.11111", result.getCoords());
    }

    @Test
    @DisplayName("saveNewPoi with repeated name should throw exception")
    public void saveNewPoiRepeatedName() {
        when(repositoryMock.findByName("Poi name 0")).thenReturn(Optional.of(pois.get(0)));

        ResponseStatusException e = assertThrows(ResponseStatusException.class, () -> {
            service
                    .saveNewPoi(new PointOfInterestCreateDTO("Poi name 0", "New POI desc", "Test city", "Test address",
                            "1.11111,1.11111"));
        });

        assertEquals(
                "400 BAD_REQUEST \"Ya exisite un punto de interés con este nombre. Prueba con otro nombre e inténtalo de nuevo\"",
                e.getMessage());
    }

    @Test
    @DisplayName("deletePoiById should delete method and return deleted poi")
    public void deletePoiByIdTest() {
        PointOfInterest poi = pois.get(0);
        poi.setTours(new ArrayList<>());

        when(repositoryMock.findById(0L)).thenReturn(Optional.of(poi));

        PointOfInterestDTO expectedDto = new PointOfInterestDTO(
                0L,
                "Poi name 0",
                "Poi desc 0",
                "sample city",
                "sample address",
                "sample coords",
                List.of(),
                List.of(),
                LocalDateTime.now());

        when(mapperMock.toDTO(any(PointOfInterest.class))).thenReturn(expectedDto);

        PointOfInterestDTO result = service.deletePoiById(0L);

        assertNotNull(result);
        assertEquals("Poi name 0", result.name());
        assertEquals("Poi desc 0", result.description());
        verify(repositoryMock).delete(poi);
    }

    @Test
    @DisplayName("deletePoiById with incorrect id should throw an exception")
    public void deltePoiByIdIncorrectIdTest() {
        ResponseStatusException e = assertThrows(ResponseStatusException.class, () -> {
            service.deletePoiById(100);
        });

        assertEquals("404 NOT_FOUND \"No existe ningún punto de interés con el ID 100.\"", e.getMessage());
    }

    @Test
    @DisplayName("editPoiById should call repository save method with correct data and return edited poi instance")
    public void editPoiByIdTest() {
        when(repositoryMock.findById(1)).thenReturn(Optional.of(pois.get(1)));

        PointOfInterestCreateDTO editedPoi = new PointOfInterestCreateDTO("Edited poi name", "Edited poi desc",
                "Edited city", "Edited address", "Edited coords");

        PointOfInterest result = service.editPoiById(1, editedPoi);

        verify(repositoryMock).save(any(PointOfInterest.class));

        assertEquals("Edited poi name", result.getName());
        assertEquals("Edited poi desc", result.getDescription());
        assertEquals("Edited city", result.getCity());
        assertEquals("Edited address", result.getAddress());
        assertEquals("Edited coords", result.getCoords());
    }

    @Test
    @DisplayName("editPoiById should throw exception when called with other poi repeated name")
    public void editPoiByIdRepeatedNameTest() {
        when(repositoryMock.findById(1)).thenReturn(Optional.of(pois.get(1)));
        when(repositoryMock.findByName("Poi name 2")).thenReturn(Optional.of(pois.get(2)));

        PointOfInterestCreateDTO editedPoi = new PointOfInterestCreateDTO("Poi name 2", "Edited poi desc",
                "Edited city", "Edited address", "Edited coords");

        ResponseStatusException e = assertThrows(ResponseStatusException.class, () -> {
            service.editPoiById(1, editedPoi);
        });

        assertEquals(
                "400 BAD_REQUEST \"Ya exisite un punto de interés con este nombre. Prueba con otro nombre e inténtalo de nuevo\"",
                e.getMessage());
    }

    @Test
    @DisplayName("deleteImageFromPoi should throw when called with incorrect imageId")
    public void deleteImageFromPoiIncorrectImageIsTest() {
        when(repositoryMock.findById(1)).thenReturn(Optional.of(pois.get(1)));

        ResponseStatusException e = assertThrows(ResponseStatusException.class, () -> {
            service.deleteImageFromPoi(1, 100);
        });

        assertEquals("404 NOT_FOUND \"No existe ninguna imagen con el id 100 en el punto de interés 1\"",
                e.getMessage());
    }

    @Test()
    @DisplayName("getPoisDates should return all saved poi dates")
    public void getPoisDatesTest() {
        List<LocalDateTime> dates = new ArrayList<>();

        for (int i = 0; i < 3; i++)
            dates.add(pois.get(i).getCreatedAt());

        when(repositoryMock.findAllDates()).thenReturn(dates);
        List<LocalDateTime> result = service.getPoisDates();

        assertNotNull(result);
        assertEquals(3, result.size());

        for (int j = 0; j < 3; j++)
            assertEquals(dates.get(j), result.get(j));
    }
}
