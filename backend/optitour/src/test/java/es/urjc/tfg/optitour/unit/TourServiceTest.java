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
		tours = new ArrayList<Tour>();

		for (int i = 0; i < 3; i++) {
			tours.add(new Tour("Test tour " + i, "Test desc " + i));
		}
	}

	@Test
	@DisplayName("getPagedTours method should return the requested page")
	void getPagedToursTest() {
		PageRequest pageRequest = PageRequest.of(0, 2);
		when(repositoryMock.findAll(pageRequest))
				.thenReturn(new PageImpl<>(tours.subList(0, 2), pageRequest, tours.size()));

		Page<Tour> result = service.getPagedTours(pageRequest);

		assertEquals(2, result.getContent().size());
		assertEquals(3, result.getTotalElements());
		assertEquals("Test tour 0", result.getContent().get(0).getName());
		verify(repositoryMock).findAll(pageRequest);
	}

	@Test
	@DisplayName("getTourById method should return the corresponding tour in database and have the correc POI list")
	void getTourByIdTest() {
		List<PointOfInterest> pois = new ArrayList<PointOfInterest>(); // We add the POI list

		// We'll use the same POI list in all tours for simplicity
		for (int i = 0; i < 3; i++) {
			pois.add(new PointOfInterest("Test POI " + i, "Test desc " + i, "Test city", "TestAddress", "TestCoords"));
			tours.get(i).setPois(pois);
		}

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
}