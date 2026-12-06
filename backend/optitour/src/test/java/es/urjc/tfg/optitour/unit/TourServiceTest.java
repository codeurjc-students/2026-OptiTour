package es.urjc.tfg.optitour.unit;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

import java.util.ArrayList;
import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.web.server.ResponseStatusException;

import es.urjc.tfg.optitour.DTO.PointOfInterestIdListDTO;
import es.urjc.tfg.optitour.DTO.TourCreateDTO;
import es.urjc.tfg.optitour.DTO.TourDTO;
import es.urjc.tfg.optitour.mapper.TourMapper;
import es.urjc.tfg.optitour.model.Image;
import es.urjc.tfg.optitour.model.PointOfInterest;
import es.urjc.tfg.optitour.model.Tour;
import es.urjc.tfg.optitour.repository.PointOfInterestRepository;
import es.urjc.tfg.optitour.repository.TourRepository;
import es.urjc.tfg.optitour.service.TourService;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class TourServiceTest {
	TourRepository repositoryMock;
	TourService service;
	List<Tour> tours;
	TourMapper mapperMock;
	PointOfInterestRepository poiRepositoryMock;
	List<PointOfInterest> pois;

	// Given: We have a mocked database with 3 tours
	@BeforeEach
	void setUpMocks() {
		// We create a mock for the database repository, using the mockito library
		repositoryMock = mock(TourRepository.class);
		poiRepositoryMock = mock(PointOfInterestRepository.class);
		mapperMock = mock(TourMapper.class);

		// Now, we can create a testService whitch database is the mock we created
		service = new TourService(repositoryMock, mapperMock, poiRepositoryMock);

		// We create an example list
		tours = new ArrayList<>();

		for (int i = 0; i < 3; i++) {
			Tour tour = new Tour("Test tour " + i, "Test desc " + i);
			tour.getImages().add(new Image());
			tours.add(tour);
		}

		pois = new ArrayList<>();

		for (int i = 0; i < 3; i++) {
			PointOfInterest newPoi = new PointOfInterest("Test POI " + i, "Test desc " + i, "Test city", "TestAddress",
					"TestCoords");
			newPoi.getImages().add(new Image());
			newPoi.setId(i + 1);
			newPoi.setTours(tours);
			pois.add(newPoi);
			tours.get(i).setPois(pois);
		}
	}

	@Test
	@DisplayName("getPagedTours method should return the requested page")
	void getPagedToursTest() {
		PageRequest pageRequest = PageRequest.of(0, 2);
		when(repositoryMock.findAllWithImages(pageRequest))
				.thenReturn(new PageImpl<>(tours.subList(0, 2), pageRequest, tours.size()));

		Page<Tour> result = service.getPagedTours(pageRequest);

		assertEquals(2, result.getContent().size());
		assertEquals(3, result.getTotalElements());
		assertEquals("Test tour 0", result.getContent().get(0).getName());
		verify(repositoryMock).findAllWithImages(pageRequest);
	}

	@Test
	@DisplayName("getTourById method should return the corresponding tour in database and have the correc POI list")
	void getTourByIdTest() {
		// We return the optional object if ID is correct.
		when(repositoryMock.findById(1)).thenReturn(Optional.of(tours.get(1)));

		// When: We call the method with correct ID
		Tour correctResult = service.getTourById(1);

		// Then: we check if tour received is the correct one.
		assertNotNull(correctResult);
		assertEquals(correctResult.getName(), "Test tour 1");
		assertEquals(correctResult.getDescription(), "Test desc 1");
		assertNotNull(correctResult.getPois());

		List<PointOfInterest> resultList = correctResult.getPois();
		assertNotNull(resultList);
		assertEquals(resultList.get(1).getName(), "Test POI 1");
		assertEquals(resultList.get(1).getDescription(), "Test desc 1");
	}

	@Test
	@DisplayName("getTourById should throw if is called with bad id")
	void getTourByIdIncorrectId() {
		ResponseStatusException ex = assertThrows(ResponseStatusException.class, () -> {
			service.getTourById(5);
		});

		assertEquals("404 NOT_FOUND \"No existe ningún tour con el ID 5.\"", ex.getMessage());
	}

	@Test
	@DisplayName("deleteTourById should call repository method and return correcto dto object")
	public void deleteTourByIdTest() {
		Tour deleted = tours.get(0);
		when(repositoryMock.findById(0)).thenReturn(Optional.of(deleted));
		when(mapperMock.toDTO(deleted)).thenReturn(
				new TourDTO(deleted.getId(), deleted.getName(), deleted.getDescription(), true, 0.0, List.of(),
						List.of()));

		TourDTO result = service.deleteTourById(0);

		assertNotNull(result);
		assertEquals(deleted.getName(), result.name());
		assertEquals(deleted.getDescription(), result.description());
		verify(repositoryMock).delete(any(Tour.class));
	}

	@Test
	@DisplayName("deleteTourById should throw expcetion with incorrect id")
	public void deleteTourByIdIncorrectIdTest() {
		ResponseStatusException e = assertThrows(ResponseStatusException.class, () -> {
			service.deleteTourById(1000);
		});

		assertEquals("404 NOT_FOUND \"No existe ningún tour con el ID 1000.\"", e.getMessage());
	}

	@Test
	@DisplayName("addImagesToTour should associate images and save the tour")
	void addImagesToTourTest() {
		Tour targetTour = tours.get(0);
		Image image = new Image();
		when(repositoryMock.findById(targetTour.getId())).thenReturn(Optional.of(targetTour));
		when(repositoryMock.save(targetTour)).thenReturn(targetTour);

		List<Image> result = service.addImagesToTour(targetTour.getId(), List.of(image));

		assertEquals(List.of(image), result);
		assertEquals(targetTour, image.getTour());
		assertTrue(targetTour.getImages().contains(image));
		verify(repositoryMock).save(targetTour);
	}

	@Test
	@DisplayName("deleteImageFromTour should remove image from tour")
	void deleteImageFromTourTest() {
		Tour targetTour = tours.get(0);
		targetTour.getImages().clear();
		Image image = new Image();
		image.setId(15);
		image.setTour(targetTour);
		Image remainingImage = new Image();
		remainingImage.setId(16);
		remainingImage.setTour(targetTour);
		targetTour.getImages().addAll(List.of(image, remainingImage));
		when(repositoryMock.findById(targetTour.getId())).thenReturn(Optional.of(targetTour));

		service.deleteImageFromTour(targetTour.getId(), image.getId());

		assertEquals(List.of(remainingImage), targetTour.getImages());
	}

	@Test
	@DisplayName("deleteImageFromTour should not remove the last image")
	void deleteLastImageFromTourTest() {
		Tour targetTour = tours.get(0);
		targetTour.getImages().clear();
		Image image = new Image();
		image.setId(15);
		image.setTour(targetTour);
		targetTour.getImages().add(image);
		when(repositoryMock.findById(targetTour.getId())).thenReturn(Optional.of(targetTour));

		ResponseStatusException exception = assertThrows(ResponseStatusException.class,
				() -> service.deleteImageFromTour(targetTour.getId(), image.getId()));

		assertEquals("400 BAD_REQUEST \"El tour debe conservar al menos una imagen.\"", exception.getMessage());
		assertEquals(List.of(image), targetTour.getImages());
	}

	@Test
	@DisplayName("deleteImageFromTour should throw when called with incorrect imageId")
	void deleteImageFromTourIncorrectImageTest() {
		Tour targetTour = tours.get(0);
		when(repositoryMock.findById(targetTour.getId())).thenReturn(Optional.of(targetTour));

		ResponseStatusException exception = assertThrows(ResponseStatusException.class,
				() -> service.deleteImageFromTour(targetTour.getId(), 100));

		assertEquals("404 NOT_FOUND \"No existe ninguna imagen con el id 100 en el tour 0\"",
				exception.getMessage());
		verify(repositoryMock, never()).save(targetTour);
	}

	@Test
	@DisplayName("createTour should call repository save method")
	public void createTourTest() {
		TourCreateDTO newTour = new TourCreateDTO("New Tour", "New tour description", 10.0,
				new PointOfInterestIdListDTO(List.of(1L, 2L, 3L)));

		when(repositoryMock.findByName("New Tour")).thenReturn(Optional.empty());
		when(poiRepositoryMock.findById(1)).thenReturn(Optional.of(pois.get(0)));
		when(poiRepositoryMock.findById(2)).thenReturn(Optional.of(pois.get(1)));
		when(poiRepositoryMock.findById(3)).thenReturn(Optional.of(pois.get(2)));

		Tour result = service.createTour(newTour);

		assertNotNull(result);
		assertEquals(newTour.name(), result.getName());
		assertEquals(newTour.description(), result.getDescription());
		assertEquals(newTour.price(), result.getPrice());

		for (int i = 0; i < 3; i++)
			assertEquals(newTour.selectedPois().idList().get(i), result.getPois().get(i).getId());

		verify(repositoryMock).save(any(Tour.class));
	}

	@Test
	@DisplayName("createTour should throw when called with repeated name")
	public void crateTourRepeatedNameTest() {
		when(repositoryMock.findByName("Test tour 0")).thenReturn(Optional.of(tours.get(0)));

		TourCreateDTO newTour = new TourCreateDTO("Test tour 0", "New tour description", 10.0,
				new PointOfInterestIdListDTO(List.of(1L, 2L, 3L)));

		ResponseStatusException e = assertThrows(ResponseStatusException.class, () -> {
			service.createTour(newTour);
		});

		assertEquals(
				"400 BAD_REQUEST \"Ya exisite un tour con este nombre. Prueba con otro nombre e inténtalo de nuevo.\"",
				e.getMessage());
	}

	@Test
	@DisplayName("createTour with pois from different cities should throw")
	public void createTourDifferentCitiesTest() {
		TourCreateDTO newTour = new TourCreateDTO("New Tour", "New tour description", 10.0,
				new PointOfInterestIdListDTO(List.of(1L, 2L, 3L)));

		PointOfInterest differentPoi = new PointOfInterest("Test POI " + 3, "Test desc " + 3, "Other city",
				"TestAddress",
				"TestCoords");
		differentPoi.setId(4);
		differentPoi.getImages().add(new Image());

		when(repositoryMock.findByName("New Tour")).thenReturn(Optional.empty());
		when(poiRepositoryMock.findById(1)).thenReturn(Optional.of(pois.get(0)));
		when(poiRepositoryMock.findById(2)).thenReturn(Optional.of(pois.get(1)));
		when(poiRepositoryMock.findById(3)).thenReturn(Optional.of(differentPoi));

		ResponseStatusException e = assertThrows(ResponseStatusException.class, () -> {
			service.createTour(newTour);
		});

		assertEquals(
				"400 BAD_REQUEST \"Sólo se pueden seleccionar puntos de interés dentro de una misma ciudad.\"",
				e.getMessage());
	}

	@Test
	@DisplayName("createTour with incorrect poi id should throw")
	public void createTourInccorrectPoiIdTest() {
		TourCreateDTO newTour = new TourCreateDTO("New tour", "New tour description", 10.0,
				new PointOfInterestIdListDTO(List.of(1L, 2L, 4L)));

		when(poiRepositoryMock.findById(1)).thenReturn(Optional.of(pois.get(0)));
		when(poiRepositoryMock.findById(2)).thenReturn(Optional.of(pois.get(1)));

		ResponseStatusException e = assertThrows(ResponseStatusException.class, () -> {
			service.createTour(newTour);
		});

		assertEquals(
				"404 NOT_FOUND \"No existe ningún punto de interés con el ID 4.\"",
				e.getMessage());
	}

	@Test
	@DisplayName("createTour should reject POIs without images")
	void createTourWithPoiWithoutImagesTest() {
		TourCreateDTO newTour = new TourCreateDTO("New tour", "New tour description", 10.0,
				new PointOfInterestIdListDTO(List.of(4L)));
		PointOfInterest pendingPoi = new PointOfInterest("Pending POI", "Description", "Test city", "Address",
				"Coords");
		pendingPoi.setId(4);
		when(repositoryMock.findByName("New tour")).thenReturn(Optional.empty());
		when(poiRepositoryMock.findById(4)).thenReturn(Optional.of(pendingPoi));

		ResponseStatusException exception = assertThrows(ResponseStatusException.class,
				() -> service.createTour(newTour));

		assertEquals("400 BAD_REQUEST \"El punto de interés con ID 4 debe tener al menos una imagen.\"",
				exception.getMessage());
	}

	@Test
	@DisplayName("editTourById should change data in a tour")
	public void editTourByIdTest() {
		when(repositoryMock.findById(0)).thenReturn(Optional.of(tours.get(0)));
		when(poiRepositoryMock.findById(1)).thenReturn(Optional.of(pois.get(0)));
		when(poiRepositoryMock.findById(2)).thenReturn(Optional.of(pois.get(1)));

		TourCreateDTO edited = new TourCreateDTO("Edited tour", "Edited tour description", 100.0,
				new PointOfInterestIdListDTO(List.of(1L, 2L)));

		Tour result = service.editTourById(0, edited);

		assertNotNull(result);
		assertEquals(edited.name(), result.getName());
		assertEquals(edited.description(), result.getDescription());
		assertEquals(edited.price(), result.getPrice());
		assertEquals(2, result.getPois().size());

		verify(repositoryMock).save(any(Tour.class));
	}

	@Test
	@DisplayName("editTourById should throw if called with incorrect id")
	public void editTourByIdIncorrectIdTest() {
		ResponseStatusException e = assertThrows(ResponseStatusException.class, () -> {
			service.editTourById(0, new TourCreateDTO("Edited tour", "Edited tour description", 100.0,
					new PointOfInterestIdListDTO(List.of(1L, 2L))));
		});

		assertEquals(
				"404 NOT_FOUND \"No existe ningún tour con el ID 0.\"",
				e.getMessage());
	}

	@Test
	@DisplayName("editTourById should throw if called with pois from different cities")
	public void editTourByIdDifferentCitiesTest() {
		TourCreateDTO editedTour = new TourCreateDTO("Edited tour", "Edited tour description", 100.0,
				new PointOfInterestIdListDTO(List.of(1L, 2L, 3L)));

		PointOfInterest differentPoi = new PointOfInterest("Test POI " + 3, "Test desc " + 3, "Other city",
				"TestAddress",
				"TestCoords");
		differentPoi.setId(4);
		differentPoi.getImages().add(new Image());

		when(repositoryMock.findById(0)).thenReturn(Optional.of(tours.get(0)));
		when(poiRepositoryMock.findById(1)).thenReturn(Optional.of(pois.get(0)));
		when(poiRepositoryMock.findById(2)).thenReturn(Optional.of(pois.get(1)));
		when(poiRepositoryMock.findById(3)).thenReturn(Optional.of(differentPoi));

		ResponseStatusException e = assertThrows(ResponseStatusException.class, () -> {
			service.editTourById(0, editedTour);
		});

		assertEquals(
				"400 BAD_REQUEST \"Sólo se pueden seleccionar puntos de interés dentro de una misma ciudad.\"",
				e.getMessage());
	}

	@Test
	@DisplayName("editTourById should throw if called with incorrect poi ids")
	public void editTourByIdIncorrectPoiIdTest() {
		TourCreateDTO editedTour = new TourCreateDTO("Edited tour", "Edited tour description", 10.0,
				new PointOfInterestIdListDTO(List.of(1L, 2L, 4L)));

		when(repositoryMock.findById(0)).thenReturn(Optional.of(tours.get(0)));
		when(poiRepositoryMock.findById(1)).thenReturn(Optional.of(pois.get(0)));
		when(poiRepositoryMock.findById(2)).thenReturn(Optional.of(pois.get(1)));

		ResponseStatusException e = assertThrows(ResponseStatusException.class, () -> {
			service.editTourById(0, editedTour);
		});

		assertEquals(
				"404 NOT_FOUND \"No existe ningún punto de interés con el ID 4.\"",
				e.getMessage());
	}
}