package es.urjc.tfg.optitour.e2e;

import static io.restassured.RestAssured.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.sql.SQLException;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import javax.sql.rowset.serial.SerialBlob;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.crypto.password.PasswordEncoder;

import io.restassured.http.ContentType;
import io.restassured.response.Response;

import es.urjc.tfg.optitour.BaseIntegrationTest;
import es.urjc.tfg.optitour.DTO.ImageDTO;
import es.urjc.tfg.optitour.DTO.PointOfInterestIdListDTO;
import es.urjc.tfg.optitour.DTO.TourCreateDTO;
import es.urjc.tfg.optitour.DTO.TourDTO;
import es.urjc.tfg.optitour.model.Image;
import es.urjc.tfg.optitour.model.Tour;
import es.urjc.tfg.optitour.model.User;
import es.urjc.tfg.optitour.model.PointOfInterest;
import es.urjc.tfg.optitour.repository.PointOfInterestRepository;
import es.urjc.tfg.optitour.repository.ImageRepository;
import es.urjc.tfg.optitour.repository.TourRepository;
import es.urjc.tfg.optitour.repository.UserRepository;
import es.urjc.tfg.optitour.security.jwt.LoginRequest;
import io.restassured.RestAssured;
import java.util.ArrayList;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
public class TourControllerE2ETest extends BaseIntegrationTest {
        @Autowired
        private TourRepository repository;

        @Autowired
        private ImageRepository imageRepository;

        @Autowired
        private PointOfInterestRepository poiRepository;

        @Autowired
        private UserRepository userRepository;

        @Autowired
        private PasswordEncoder passwordEncoder;

        @Autowired
        private JdbcTemplate jdbcTemplate;

        // First of all, we configure the random port where the api will run:
        @LocalServerPort
        private int port;

        List<String> tourNames;
        List<String> tourDescriptions;

        @BeforeEach
        void setUp() throws SQLException {
                RestAssured.port = port;
                RestAssured.baseURI = "https://localhost";
                RestAssured.useRelaxedHTTPSValidation();
                jdbcTemplate.execute("TRUNCATE TABLE tour RESTART IDENTITY CASCADE");
                jdbcTemplate.execute("TRUNCATE TABLE point_of_interest RESTART IDENTITY CASCADE");
                jdbcTemplate.execute("TRUNCATE TABLE users RESTART IDENTITY CASCADE");

                repository.deleteAll();

                tourNames = new ArrayList<>();
                tourDescriptions = new ArrayList<>();

                for (int i = 0; i < 30; i++) {
                        String name = "Test tour " + i;
                        String desc = "Test description " + i;
                        tourNames.add(name);
                        tourDescriptions.add(desc);

                        Tour tour = new Tour(name, desc);
                        List<PointOfInterest> pois = new ArrayList<>();
                        for (int j = 0; j < 3; j++) {
                                PointOfInterest poi = new PointOfInterest("Test POI " + j, "Test desc " + j,
                                                "Test city", "TestAddress", "TestCoords");
                                Image poiImage = new Image();
                                poiImage.setImageFile(new SerialBlob(new byte[] { 1, 2, 3 }));
                                poiImage.setPoi(poi);
                                poi.getImages().add(poiImage);
                                pois.add(poiRepository.save(poi));
                        }
                        tour.setPois(pois);

                        for (int imageIndex = 0; imageIndex < 2; imageIndex++) {
                                Image image = new Image();
                                image.setImageFile(new SerialBlob(new byte[] { 1, 2, 3 }));
                                image.setTour(tour);
                                tour.getImages().add(image);
                        }

                        repository.save(tour);
                }

                userRepository.save(new User("admin@optitour.com", passwordEncoder.encode("Admin1234"), "admin",
                                "111 111 111", false, "USER", "ADMIN"));
        }

        private String getAdminAuthToken() {
                LoginRequest credentials = new LoginRequest("admin@optitour.com", "Admin1234");

                return given()
                                .contentType(ContentType.JSON)
                                .body(credentials)
                                .when()
                                .post("/api/v1/auth/login")
                                .then()
                                .statusCode(200)
                                .extract().cookie("AuthToken");
        }

        private long getFirstId() {
                return repository.findAll().stream()
                                .filter(t -> "Test tour 0".equals(t.getName()))
                                .findFirst()
                                .map(Tour::getId)
                                .orElseThrow();
        }

        @Test
        @DisplayName("Checks if pageable tour endpoint works properly")
        void pagaebleToursTest() {
                List<TourDTO> result = get("/api/v1/tour/?page=0&size=5")
                                .then()
                                .statusCode(200)
                                .extract().jsonPath().getList("content", TourDTO.class);

                assertThat(result, hasSize(5));

                for (int i = 0; i < 5; i++) {
                        assertThat(result.get(i).id(), equalTo((long) i + 1));
                        assertThat(result.get(i).name(), equalTo(tourNames.get(i)));
                        assertThat(result.get(i).description(), equalTo(tourDescriptions.get(i)));
                }

                for (TourDTO tour : result) {
                        assertNotNull(tour.images());
                        assertFalse(tour.images().isEmpty());

                        for (ImageDTO image : tour.images())
                                assertTrue(image.id() > 0);
                }
        }

        @Test
        @DisplayName("getToursById should return the correct tour and its points")
        void getTourByIdE2ETest() {
                long firstId = getFirstId();

                TourDTO result = get("/api/v1/tour/" + firstId)
                                .then()
                                .statusCode(200)
                                .extract().as(TourDTO.class);

                assertNotNull(result);
                assertEquals("Test tour 0", result.name());
                assertEquals("Test description 0", result.description());
                assertNotNull(result.pois());

                List<es.urjc.tfg.optitour.DTO.PointOfInterestNoListDTO> resultList = result.pois();
                assertNotNull(resultList);
                assertEquals("Test POI 1", resultList.get(1).name());
                assertEquals("Test desc 1", resultList.get(1).description());
        }

        @Test
        @DisplayName("getToursById called with bad id should return 404 status code")
        void getTourByIdIncorrectIdE2ETest() {
                long invalidId = 10000000;
                get("/api/v1/tour/" + invalidId) // With incorrect id
                                .then()
                                .statusCode(404);
        }

        @Test
        @DisplayName("createTour should create a tour without images in the request body")
        void createTourWithoutImagesE2ETest() {
                String adminToken = getAdminAuthToken();
                long poiId = poiRepository.findAll().get(0).getId();

                Response response = given()
                                .cookie("AuthToken", adminToken)
                                .contentType(ContentType.JSON)
                                .body(Map.of(
                                                "name", "Created tour",
                                                "description", "Tour description",
                                                "price", 12.5,
                                                "selectedPois", Map.of("idList", List.of(poiId))))
                                .when()
                                .post("/api/v1/tour/")
                                .then()
                                .statusCode(201)
                                .extract().response();
                TourDTO result = response.as(TourDTO.class);

                assertTrue(response.getHeader("Location").endsWith("/api/v1/tour/" + result.id()));
                assertEquals("Created tour", result.name());
                assertEquals(12.5, result.price());
                assertTrue(result.images().isEmpty());

                get("/api/v1/tour/" + result.id())
                                .then()
                                .statusCode(404);

                List<Long> visibleTourIdsOnPoi = get("/api/v1/point-of-interest/" + poiId)
                                .then()
                                .statusCode(200)
                                .extract().jsonPath().getList("tours.id", Long.class);
                assertFalse(visibleTourIdsOnPoi.contains(result.id()));

                List<Long> visibleTourIds = get("/api/v1/tour/?page=0&size=100")
                                .then()
                                .statusCode(200)
                                .extract().jsonPath().getList("content.id", Long.class);
                assertFalse(visibleTourIds.contains(result.id()));

                given()
                                .cookie("AuthToken", adminToken)
                                .multiPart("file", "cover.jpg", new byte[] { 4, 5, 6 }, "image/jpeg")
                                .when()
                                .post("/api/v1/tour/" + result.id() + "/image")
                                .then()
                                .statusCode(201);

                get("/api/v1/tour/" + result.id())
                                .then()
                                .statusCode(200)
                                .body("images", hasSize(1));
        }

        @Test
        @DisplayName("uploading multiple images to a tour should persist and associate them")
        void uploadMultipleImagesToTourE2ETest() {
                String adminToken = getAdminAuthToken();
                long firstId = getFirstId();

                Response response = given()
                                .cookie("AuthToken", adminToken)
                                .multiPart("file", "first-image.jpg", new byte[] { 4, 5, 6 }, "image/jpeg")
                                .multiPart("file", "second-image.jpg", new byte[] { 7, 8, 9 }, "image/jpeg")
                                .when()
                                .post("/api/v1/tour/" + firstId + "/image")
                                .then()
                                .statusCode(201)
                                .extract().response();
                ImageDTO[] result = response.as(ImageDTO[].class);

                assertNotNull(result);
                assertEquals(2, result.length);
                String location = response.getHeader("Location");
                assertTrue(location.endsWith("/api/v1/image/" + result[0].id()));
                get(location).then().statusCode(200);
                assertTrue(result[0].id() > 0);
                assertTrue(result[1].id() > 0);
                assertEquals(firstId, imageRepository.findById(result[0].id()).orElseThrow().getTour().getId());
                assertEquals(firstId, imageRepository.findById(result[1].id()).orElseThrow().getTour().getId());
        }

        @Test
        @DisplayName("deleteImageFromTour endpoint should delete image from tour and database, returning 204")
        void deleteImageFromTourE2ETest() {
                String adminToken = getAdminAuthToken();
                long firstId = getFirstId();
                TourDTO tour = get("/api/v1/tour/" + firstId)
                                .then()
                                .statusCode(200)
                                .extract().as(TourDTO.class);
                long imageId = tour.images().get(0).id();

                given()
                                .cookie("AuthToken", adminToken)
                                .when()
                                .delete("/api/v1/tour/" + firstId + "/image/" + imageId)
                                .then()
                                .statusCode(204);

                TourDTO updatedTour = get("/api/v1/tour/" + firstId)
                                .then()
                                .statusCode(200)
                                .extract().as(TourDTO.class);
                assertFalse(updatedTour.images().stream().anyMatch(image -> image.id() == imageId));
                assertTrue(imageRepository.findById(imageId).isEmpty());
        }

        @AfterEach
        void tearDown() {
                jdbcTemplate.execute("TRUNCATE TABLE tour RESTART IDENTITY CASCADE");
                jdbcTemplate.execute("TRUNCATE TABLE point_of_interest RESTART IDENTITY CASCADE");
        }

        @Test
        @DisplayName("deleteTour endpoint should delete the correct tour and return the correct tour object")
        public void deleteTourE2ETest() {
                String adminToken = getAdminAuthToken();
                long firstId = getFirstId();

                Tour deleted = repository.findById(firstId).get();

                TourDTO result = given()
                                .cookie("AuthToken", adminToken)
                                .when()
                                .delete("/api/v1/tour/" + firstId)
                                .then()
                                .statusCode(200)
                                .extract().as(TourDTO.class);

                assertNotNull(result);
                assertEquals(deleted.getName(), result.name());
                assertEquals(deleted.getDescription(), result.description());

                Optional<Tour> op = repository.findById(firstId);
                assertTrue(op.isEmpty());
        }

        @Test
        @DisplayName("deleteTour with no auth should return 403 status code")
        public void deleteTourNoAuthE2ETest() {
                given()
                                .when()
                                .delete("/api/v1/delete/" + 1) // As we are not authenticated, we can use any tour id
                                .then()
                                .statusCode(403);
        }

        @Test
        @DisplayName("createTour with correct data should return the correct tour dto and save it in database")
        public void createTourE2ETest() {
                String adminToken = getAdminAuthToken();
                TourCreateDTO newTour = new TourCreateDTO("New tour", "New tour description", 10.0,
                                new PointOfInterestIdListDTO(List.of(1L, 2L, 3L)));

                TourDTO result = given()
                                .cookie("AuthToken", adminToken)
                                .contentType(ContentType.JSON)
                                .body(newTour)
                                .when()
                                .post("/api/v1/tour/")
                                .then()
                                .statusCode(201)
                                .extract().as(TourDTO.class);

                Optional<Tour> op = repository.findByName("New tour");
                assertFalse(op.isEmpty());

                Tour saved = op.get();
                assertEquals(result.name(), saved.getName());
                assertEquals(result.description(), saved.getDescription());
                assertEquals(result.price(), saved.getPrice());

                for (int i = 0; i < 3; i++)
                        assertEquals(newTour.selectedPois().idList().get(i), result.pois().get(i).id());
        }

        @Test
        @DisplayName("createTour with no admin auth should return 403 status code")
        public void createTourNoAuthE2ETest() {
                given()
                                .contentType(ContentType.JSON)
                                .body(new TourCreateDTO("New tour", "New tour description", 10.0,
                                                new PointOfInterestIdListDTO(List.of(1L, 2L, 3L))))
                                .when()
                                .post("/api/v1/tour/")
                                .then()
                                .statusCode(403);
        }

        @Test
        @DisplayName("editTour controller should return correct dto object")
        public void editTourE2ETest() {
                String adminToken = getAdminAuthToken();

                TourCreateDTO editedTour = new TourCreateDTO("Edited tour", "Edited tour description", 10.0,
                                new PointOfInterestIdListDTO(List.of(1L, 2L)));

                long firstId = getFirstId();

                TourDTO result = given()
                                .cookie("AuthToken", adminToken)
                                .contentType(ContentType.JSON)
                                .body(editedTour)
                                .when()
                                .put("/api/v1/tour/" + firstId)
                                .then()
                                .statusCode(200)
                                .extract().as(TourDTO.class);

                assertNotNull(result);
                assertEquals(editedTour.name(), result.name());
                assertEquals(editedTour.description(), result.description());
                assertEquals(editedTour.price(), result.price());
                assertEquals(2, result.pois().size());
        }

        @Test
        @DisplayName("editTour with no admin auth should return 403 status code")
        public void editTourNoAuthE2ETest() {
                given()
                                .contentType(ContentType.JSON)
                                .body(new TourCreateDTO("New tour", "New tour description", 10.0,
                                                new PointOfInterestIdListDTO(List.of(1L, 2L, 3L))))
                                .when()
                                .post("/api/v1/tour/" + getFirstId())
                                .then()
                                .statusCode(403);
        }
}
