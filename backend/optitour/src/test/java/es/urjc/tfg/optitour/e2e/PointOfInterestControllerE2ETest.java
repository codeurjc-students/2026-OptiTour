package es.urjc.tfg.optitour.e2e;

import static io.restassured.RestAssured.get;
import static io.restassured.RestAssured.given;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.hasSize;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.sql.SQLException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;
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

import es.urjc.tfg.optitour.BaseIntegrationTest;
import es.urjc.tfg.optitour.DTO.CreatedDatesDTO;
import es.urjc.tfg.optitour.DTO.ImageDTO;
import es.urjc.tfg.optitour.DTO.PointOfInterestCreateDTO;
import es.urjc.tfg.optitour.DTO.PointOfInterestDTO;
import es.urjc.tfg.optitour.DTO.PointOfInterestNoListDTO;
import es.urjc.tfg.optitour.DTO.TourDTO;
import es.urjc.tfg.optitour.model.Image;
import es.urjc.tfg.optitour.model.PointOfInterest;
import es.urjc.tfg.optitour.model.Tour;
import es.urjc.tfg.optitour.model.User;
import es.urjc.tfg.optitour.repository.ImageRepository;
import es.urjc.tfg.optitour.repository.PointOfInterestRepository;
import es.urjc.tfg.optitour.repository.TourRepository;
import es.urjc.tfg.optitour.repository.UserRepository;
import es.urjc.tfg.optitour.security.jwt.LoginRequest;
import io.restassured.RestAssured;
import io.restassured.http.ContentType;
import io.restassured.response.Response;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
public class PointOfInterestControllerE2ETest extends BaseIntegrationTest {
        @Autowired
        private PointOfInterestRepository repository;

        @Autowired
        private ImageRepository imageRepository;

        @Autowired
        private UserRepository userRepository;

        @Autowired
        private TourRepository tourRepository;

        @Autowired
        private PasswordEncoder passwordEncoder;

        @Autowired
        private JdbcTemplate jdbcTemplate;

        @LocalServerPort
        private int port;

        private List<String> poiNames;
        private List<String> poiDescriptions;

        @BeforeEach
        void setup() throws SQLException {
                RestAssured.port = port;
                RestAssured.baseURI = "https://localhost";
                RestAssured.useRelaxedHTTPSValidation();

                jdbcTemplate.execute("TRUNCATE TABLE tour RESTART IDENTITY CASCADE");
                jdbcTemplate.execute("TRUNCATE TABLE point_of_interest RESTART IDENTITY CASCADE");

                repository.deleteAll();
                userRepository.deleteAll();

                User adminUser = new User("admin@optitour.com", passwordEncoder.encode("Admin1234"), "admin",
                                "111 111 111",
                                false, "USER", "ADMIN");
                userRepository.save(adminUser);

                User newUser = new User("example@example.com", passwordEncoder.encode("demo1234"), "example",
                                "111 111 111",
                                false,
                                "USER");
                userRepository.save(newUser);

                poiNames = new ArrayList<>();
                poiDescriptions = new ArrayList<>();

                List<Tour> tours = new ArrayList<>();

                for (int i = 0; i < 3; i++) {
                        Tour newTour = new Tour("Test tour " + i, "Test desc " + i);
                        newTour.setPois(new ArrayList<>());
                        Image tourImage = new Image();
                        tourImage.setImageFile(new SerialBlob(new byte[] { 1, 2, 3 }));
                        tourImage.setTour(newTour);
                        newTour.getImages().add(tourImage);
                        tours.add(newTour);
                }

                List<PointOfInterest> pois = new ArrayList<>();
                for (int i = 0; i < 10; i++) {
                        String name = "Poi name " + i;
                        String desc = "Poi desc " + i;
                        poiNames.add(name);
                        poiDescriptions.add(desc);

                        PointOfInterest poi = new PointOfInterest(name, desc, "sample city", "sample address",
                                        "sample coords");
                        poi.setTours(tours);

                        Image image = new Image();
                        image.setImageFile(new SerialBlob(new byte[] { 1, 2, 3 }));
                        image.setPoi(poi);
                        poi.getImages().add(image);
                        Image secondImage = new Image();
                        secondImage.setImageFile(new SerialBlob(new byte[] { 4, 5, 6 }));
                        secondImage.setPoi(poi);
                        poi.getImages().add(secondImage);

                        LocalDate date = LocalDate.of(2026, 12, 25);
                        LocalTime time = LocalTime.of(20, 0);
                        LocalDateTime sample = LocalDateTime.of(date, time);

                        poi.setCreatedAt(sample);
                        pois.add(poi);
                }

                repository.saveAll(pois);

                for (Tour tour : tours) {
                        tour.setPois(pois);
                }

                tourRepository.saveAll(tours);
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

        private String getUserAuthToken() {
                LoginRequest credentials = new LoginRequest("example@example.com", "demo1234");

                return given()
                                .contentType(ContentType.JSON)
                                .body(credentials)
                                .when()
                                .post("/api/v1/auth/login")
                                .then()
                                .statusCode(200)
                                .extract().cookie("AuthToken");
        }

        private long getFirstPoiId() {
                return repository.findAll().stream()
                                .filter(p -> "Poi name 0".equals(p.getName()))
                                .findFirst()
                                .map(PointOfInterest::getId)
                                .orElseThrow();
        }

        private long getFirstTourId() {
                return tourRepository.findAll().stream()
                                .filter(p -> "Test tour 0".equals(p.getName()))
                                .findFirst()
                                .map(Tour::getId)
                                .orElseThrow();
        }

        @Test
        @DisplayName("Checks if getPointOfInterestById endpoint returns the correct POI")
        void getPointOfInterestByIdE2ETest() {
                long firstId = getFirstPoiId();

                PointOfInterestDTO result = get("/api/v1/point-of-interest/" + firstId)
                                .then()
                                .statusCode(200)
                                .extract().as(PointOfInterestDTO.class);

                assertNotNull(result);
                assertEquals("Poi name 0", result.name());
                assertEquals("Poi desc 0", result.description());
                assertEquals("sample city", result.city());
                assertEquals("sample address", result.address());
                assertEquals("sample coords", result.coords());
                assertNotNull(result.tours());
        }

        @Test
        @DisplayName("Checks if getPointOfInterestById endpoint responds with 404 code if id is not correct")
        void getPointOfInterestByIdIncorrectIdE2ETest() {
                long invalidId = 100000000;
                get("/api/v1/point-of-interest/" + invalidId)
                                .then()
                                .statusCode(404);
        }

        @Test
        @DisplayName("Checks if pageable point of interest endpoint works properly")
        void pageablePoisE2ETest() {
                String adminToken = getAdminAuthToken();

                List<PointOfInterestDTO> result = given()
                                .cookie("AuthToken", adminToken)
                                .when()
                                .get("/api/v1/point-of-interest/?page=0&size=5")
                                .then()
                                .statusCode(200)
                                .extract().jsonPath().getList("content", PointOfInterestDTO.class);

                assertThat(result, hasSize(5));

                for (int i = 0; i < 5; i++) {
                        assertThat(result.get(i).id(), equalTo((long) i + 1));
                        assertThat(result.get(i).name(), equalTo(poiNames.get(i)));
                        assertThat(result.get(i).description(), equalTo(poiDescriptions.get(i)));
                        assertThat(result.get(i).city(), equalTo("sample city"));
                        assertThat(result.get(i).address(), equalTo("sample address"));
                        assertThat(result.get(i).coords(), equalTo("sample coords"));
                }

                for (PointOfInterestDTO poi : result) {
                        assertNotNull(poi.images());
                        assertFalse(poi.images().isEmpty());
                        for (ImageDTO image : poi.images()) {
                                assertTrue(image.id() > 0);
                        }
                }
        }

        @Test
        @DisplayName("createPoi controller should make a POST request and create a new poi")
        public void createPoiE2ETest() {
                String adminToken = getAdminAuthToken();

                Response response = given()
                                .cookie("AuthToken", adminToken)
                                .contentType(ContentType.JSON)
                                .body(new PointOfInterestCreateDTO("New POI", "New POI desc", "Test city",
                                                "Test Address",
                                                "1.11111,1.11111"))
                                .when()
                                .post("/api/v1/point-of-interest/")
                                .then()
                                .statusCode(201)
                                .extract().response();
                PointOfInterestDTO result = response.as(PointOfInterestDTO.class);

                // We check if both DTO and domain object are correct
                assertNotNull(result);
                assertTrue(response.getHeader("Location")
                                .endsWith("/api/v1/point-of-interest/" + result.id()));
                assertEquals("New POI", result.name());
                assertEquals("New POI desc", result.description());
                assertEquals("Test city", result.city());
                assertEquals("Test Address", result.address());
                assertEquals("1.11111,1.11111", result.coords());

                PointOfInterest createdPoiObject = repository.findByName("New POI").get();
                assertNotNull(createdPoiObject);
                assertEquals("New POI", createdPoiObject.getName());
                assertEquals("New POI desc", createdPoiObject.getDescription());
                assertEquals("Test city", createdPoiObject.getCity());
                assertEquals("Test Address", createdPoiObject.getAddress());
                assertEquals("1.11111,1.11111", createdPoiObject.getCoords());

                get("/api/v1/point-of-interest/" + result.id())
                                .then()
                                .statusCode(404);

                List<Long> visiblePoiIds = given()
                                .cookie("AuthToken", adminToken)
                                .when()
                                .get("/api/v1/point-of-interest/?page=0&size=100")
                                .then()
                                .statusCode(200)
                                .extract().jsonPath().getList("content.id", Long.class);
                assertFalse(visiblePoiIds.contains(result.id()));

                given()
                                .cookie("AuthToken", adminToken)
                                .multiPart("file", "cover.jpg", new byte[] { 4, 5, 6 }, "image/jpeg")
                                .when()
                                .post("/api/v1/point-of-interest/" + result.id() + "/image")
                                .then()
                                .statusCode(201);

                get("/api/v1/point-of-interest/" + result.id())
                                .then()
                                .statusCode(200)
                                .body("images", hasSize(1));
        }

        @Test
        @DisplayName("uploading multiple images to a poi should return and persist all images")
        void uploadMultipleImagesToPoiE2ETest() {
                String adminToken = getAdminAuthToken();
                long firstId = getFirstPoiId();
                byte[] firstImage = { 4, 5, 6 };
                byte[] secondImage = { 7, 8, 9 };

                Response response = given()
                                .cookie("AuthToken", adminToken)
                                .multiPart("file", "first-image.jpg", firstImage, "image/jpeg")
                                .multiPart("file", "second-image.jpg", secondImage, "image/jpeg")
                                .when()
                                .post("/api/v1/point-of-interest/" + firstId + "/image")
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

                Image firstCreatedImage = imageRepository.findById(result[0].id()).orElseThrow();
                Image secondCreatedImage = imageRepository.findById(result[1].id()).orElseThrow();
                assertEquals(firstId, firstCreatedImage.getPoi().getId());
                assertEquals(firstId, secondCreatedImage.getPoi().getId());
        }

        @Test
        @DisplayName("deletePoi controller should delete the correct POI in database, be disattached from tours, and return deleted resource")
        public void deletePoiE2ETEst() {
                String adminToken = getAdminAuthToken();
                Long firstId = getFirstPoiId();

                PointOfInterest deleted = repository.findById(firstId).get();

                PointOfInterestDTO result = given()
                                .cookie("AuthToken", adminToken)
                                .when()
                                .delete("/api/v1/point-of-interest/" + firstId)
                                .then()
                                .statusCode(200)
                                .extract().as(PointOfInterestDTO.class);

                Optional<PointOfInterest> op = repository.findById(firstId);
                assertTrue(op.isEmpty());

                TourDTO firstTour = get("/api/v1/tour/" + getFirstTourId())
                                .then()
                                .statusCode(200)
                                .extract().as(TourDTO.class);

                List<PointOfInterestNoListDTO> tourPois = firstTour.pois();

                assertEquals(9, tourPois.size());

                assertEquals(deleted.getName(), result.name());
                assertEquals(deleted.getDescription(), result.description());
        }

        @Test
        @DisplayName("deletePoi endpoint should return 403 status code if user is not authenticated as an admin")
        public void deletePoiNoAdminE2ETest() {
                String userToken = getUserAuthToken();
                Long firstId = getFirstPoiId();

                given()
                                .cookie("AuthToken", userToken)
                                .when()
                                .delete("/api/v1/point-of-interest/" + firstId)
                                .then()
                                .statusCode(403);
        }

        @Test
        @DisplayName("deletePoi endpoint called with incorrect id should return 404 status code")
        public void deletePoiIncorrectIdE2ETest() {
                String adminToken = getAdminAuthToken();

                given()
                                .cookie("AuthToken", adminToken)
                                .when()
                                .delete("/api/v1/point-of-interest/1000000")
                                .then()
                                .statusCode(404);
        }

        @Test
        @DisplayName("editPoi endpoint should return the edited object")
        public void editPoiE2ETest() {
                String adminToken = getAdminAuthToken();
                PointOfInterestCreateDTO body = new PointOfInterestCreateDTO("Edited poi name", "Edited poi desc",
                                "Edited poi city", "Edited poi address", "40.4168,-3.7038");
                long firstId = getFirstPoiId();

                PointOfInterestDTO result = given()
                                .cookie("AuthToken", adminToken)
                                .contentType(ContentType.JSON)
                                .body(body)
                                .when()
                                .put("/api/v1/point-of-interest/" + firstId)
                                .then()
                                .statusCode(200)
                                .extract().as(PointOfInterestDTO.class);

                PointOfInterest actual = repository.findById(firstId).get();

                assertEquals(actual.getName(), result.name());
                assertEquals(actual.getDescription(), result.description());
                assertEquals(actual.getCity(), result.city());
                assertEquals(actual.getAddress(), result.address());
                assertEquals(actual.getCoords(), result.coords());
        }

        @Test
        @DisplayName("deleteImageFromPoi endpoint should delete image from poi and database, returning 204")
        public void deleteImageFromPoiE2ETest() {
                String adminToken = getAdminAuthToken();
                long firstPoiId = getFirstPoiId();

                PointOfInterestDTO poi = get("/api/v1/point-of-interest/" + firstPoiId)
                                .then()
                                .statusCode(200)
                                .extract().as(PointOfInterestDTO.class);

                assertFalse(poi.images().isEmpty());
                long imageId = poi.images().get(0).id();

                given()
                                .cookie("AuthToken", adminToken)
                                .when()
                                .delete("/api/v1/point-of-interest/" + firstPoiId + "/image/" + imageId)
                                .then()
                                .statusCode(204);

                PointOfInterestDTO updatedPoi = get("/api/v1/point-of-interest/" + firstPoiId)
                                .then()
                                .statusCode(200)
                                .extract().as(PointOfInterestDTO.class);

                boolean imageStillInPoi = updatedPoi.images().stream()
                                .anyMatch(img -> img.id() == imageId);
                assertFalse(imageStillInPoi);

                assertTrue(imageRepository.findById(imageId).isEmpty());
        }

        @Test
        @DisplayName("deleting the last image from a POI should be rejected")
        void deleteLastPoiImageE2ETest() {
                String adminToken = getAdminAuthToken();
                long poiId = getFirstPoiId();
                PointOfInterestDTO poi = get("/api/v1/point-of-interest/" + poiId)
                                .then()
                                .statusCode(200)
                                .extract().as(PointOfInterestDTO.class);
                List<ImageDTO> images = poi.images();
                assertFalse(images.isEmpty());

                for (int i = 0; i < images.size() - 1; i++) {
                        given()
                                        .cookie("AuthToken", adminToken)
                                        .when()
                                        .delete("/api/v1/point-of-interest/" + poiId + "/image/"
                                                        + images.get(i).id())
                                        .then()
                                        .statusCode(204);
                }

                ImageDTO lastImage = images.get(images.size() - 1);

                given()
                                .cookie("AuthToken", adminToken)
                                .when()
                                .delete("/api/v1/point-of-interest/" + poiId + "/image/" + lastImage.id())
                                .then()
                                .statusCode(400);

                PointOfInterestDTO unchangedPoi = get("/api/v1/point-of-interest/" + poiId)
                                .then()
                                .statusCode(200)
                                .extract().as(PointOfInterestDTO.class);
                assertEquals(1, unchangedPoi.images().size());
                assertEquals(lastImage.id(), unchangedPoi.images().get(0).id());
        }

        @Test
        @DisplayName("getPoiChartData endpoint should return a CreatedDatesDTO object with the correct date list")
        public void getPoiChartDataE2ETest() {
                String adminToken = getAdminAuthToken();

                CreatedDatesDTO result = given()
                                .cookie("AuthToken", adminToken)
                                .when()
                                .get("/api/v1/point-of-interest/date")
                                .then()
                                .statusCode(200)
                                .extract().as(CreatedDatesDTO.class);

                List<LocalDateTime> resultList = result.createdDates();
                assertNotNull(resultList);
                assertEquals(10, resultList.size());

                for (LocalDateTime date : resultList)
                        assertEquals(LocalDate.of(date.getYear(), date.getMonth(), date.getDayOfMonth()),
                                        LocalDate.of(2026, 12, 25));

        }

        @Test
        @DisplayName("getPoiChartData endpoint should return 403 if user is not admin")
        public void getPoiChartDataNoAuthE2ETest() {
                String userToken = getUserAuthToken();

                given()
                                .cookie("AuthToken", userToken)
                                .when()
                                .get("/api/v1/point-of-interest/date")
                                .then()
                                .statusCode(403);
        }

        // ---------------- FIELD VALIDATION TESTS --------------------------------
        // ---------------- NAME VALIDATION TESTS --------------------------------

        @Test
        @DisplayName("create poi with blank name should return 400 status code")
        void blankNameCreatePoiE2ETest() {
                String adminToken = getAdminAuthToken();
                PointOfInterestCreateDTO dto = new PointOfInterestCreateDTO(
                                "", "New POI desc", "Test city", "Test Address", "1.11111,1.11111");

                given()
                                .cookie("AuthToken", adminToken)
                                .contentType(ContentType.JSON)
                                .body(dto)
                                .when()
                                .post("/api/v1/point-of-interest/")
                                .then()
                                .statusCode(400)
                                .body("message", equalTo("El nombre es obligatorio"));
        }

        @Test
        @DisplayName("create poi with more than 30 characters in name should return 400 status code")
        void tooMuchCharsNameCreatePoiE2ETest() {
                String adminToken = getAdminAuthToken();
                PointOfInterestCreateDTO dto = new PointOfInterestCreateDTO(
                                "a".repeat(31), "New POI desc", "Test city", "Test Address", "1.11111,1.11111");

                given()
                                .cookie("AuthToken", adminToken)
                                .contentType(ContentType.JSON)
                                .body(dto)
                                .when()
                                .post("/api/v1/point-of-interest/")
                                .then()
                                .statusCode(400)
                                .body("message", equalTo("El nombre no puede superar los 30 caracteres"));
        }

        // ---------------- DESCRIPTION VALIDATION TESTS

        @Test
        @DisplayName("create poi with blank description should return 400 status code")
        void blankDescriptionCreatePoiE2ETest() {
                String adminToken = getAdminAuthToken();
                PointOfInterestCreateDTO dto = new PointOfInterestCreateDTO(
                                "New POI", "", "Test city", "Test Address", "1.11111,1.11111");

                given()
                                .cookie("AuthToken", adminToken)
                                .contentType(ContentType.JSON)
                                .body(dto)
                                .when()
                                .post("/api/v1/point-of-interest/")
                                .then()
                                .statusCode(400)
                                .body("message", equalTo("La descripción es obligatoria"));
        }

        @Test
        @DisplayName("create poi with more than 300 characters in description should return 400 status code")
        void tooMuchCharsDescriptionCreatePoiE2ETest() {
                String adminToken = getAdminAuthToken();
                PointOfInterestCreateDTO dto = new PointOfInterestCreateDTO(
                                "New POI", "a".repeat(301), "Test city", "Test Address", "1.11111,1.11111");

                given()
                                .cookie("AuthToken", adminToken)
                                .contentType(ContentType.JSON)
                                .body(dto)
                                .when()
                                .post("/api/v1/point-of-interest/")
                                .then()
                                .statusCode(400)
                                .body("message", equalTo("La descripción no puede superar los 300 caracteres"));
        }

        // ---------------- CITY VALIDATION TESTS --------------------------------

        @Test
        @DisplayName("create poi with blank city should return 400 status code")
        void blankCityCreatePoiE2ETest() {
                String adminToken = getAdminAuthToken();
                PointOfInterestCreateDTO dto = new PointOfInterestCreateDTO(
                                "New POI", "New POI desc", "", "Test Address", "1.11111,1.11111");

                given()
                                .cookie("AuthToken", adminToken)
                                .contentType(ContentType.JSON)
                                .body(dto)
                                .when()
                                .post("/api/v1/point-of-interest/")
                                .then()
                                .statusCode(400)
                                .body("message", equalTo("La ciudad es obligatoria"));
        }

        @Test
        @DisplayName("create poi with more than 30 characters in city should return 400 status code")
        void tooMuchCharsCityCreatePoiE2ETest() {
                String adminToken = getAdminAuthToken();
                PointOfInterestCreateDTO dto = new PointOfInterestCreateDTO(
                                "New POI", "New POI desc", "a".repeat(31), "Test Address", "1.11111,1.11111");

                given()
                                .cookie("AuthToken", adminToken)
                                .contentType(ContentType.JSON)
                                .body(dto)
                                .when()
                                .post("/api/v1/point-of-interest/")
                                .then()
                                .statusCode(400)
                                .body("message", equalTo("La ciudad no puede superar los 30 caracteres"));
        }

        // ---------------- ADDRESS VALIDATION TESTS --------------------------------

        @Test
        @DisplayName("create poi with blank address should return 400 status code")
        void blankAddressCreatePoiE2ETest() {
                String adminToken = getAdminAuthToken();
                PointOfInterestCreateDTO dto = new PointOfInterestCreateDTO(
                                "New POI", "New POI desc", "Test city", "", "1.11111,1.11111");

                given()
                                .cookie("AuthToken", adminToken)
                                .contentType(ContentType.JSON)
                                .body(dto)
                                .when()
                                .post("/api/v1/point-of-interest/")
                                .then()
                                .statusCode(400)
                                .body("message", equalTo("La dirección es obligatoria"));
        }

        @Test
        @DisplayName("create poi with more than 60 characters in address should return 400 status code")
        void tooMuchCharsAddressCreatePoiE2ETest() {
                String adminToken = getAdminAuthToken();
                PointOfInterestCreateDTO dto = new PointOfInterestCreateDTO(
                                "New POI", "New POI desc", "Test city", "a".repeat(61), "1.11111,1.11111");

                given()
                                .cookie("AuthToken", adminToken)
                                .contentType(ContentType.JSON)
                                .body(dto)
                                .when()
                                .post("/api/v1/point-of-interest/")
                                .then()
                                .statusCode(400)
                                .body("message", equalTo("La dirección no puede superar los 60 caracteres"));
        }

        // ---------------- COORDINATES VALIDATION TESTS
        // --------------------------------

        @Test
        @DisplayName("create poi with blank coordinates should return 400 status code")
        void blankCoordsCreatePoiE2ETest() {
                String adminToken = getAdminAuthToken();
                PointOfInterestCreateDTO dto = new PointOfInterestCreateDTO(
                                "New POI", "New POI desc", "Test city", "Test Address", "");

                given()
                                .cookie("AuthToken", adminToken)
                                .contentType(ContentType.JSON)
                                .body(dto)
                                .when()
                                .post("/api/v1/point-of-interest/")
                                .then()
                                .statusCode(400)
                                .body("message", equalTo("Las coordenadas son obligatorias"));
        }

        @Test
        @DisplayName("create poi with invalid coordinates should return 400 status code")
        void invalidCoordsCreatePoiE2ETest() {
                String adminToken = getAdminAuthToken();
                PointOfInterestCreateDTO dto = new PointOfInterestCreateDTO(
                                "New POI", "New POI desc", "Test city", "Test Address", "invalid");

                given()
                                .cookie("AuthToken", adminToken)
                                .contentType(ContentType.JSON)
                                .body(dto)
                                .when()
                                .post("/api/v1/point-of-interest/")
                                .then()
                                .statusCode(400)
                                .body("message", equalTo(
                                                "El formato debe ser 'latitud,longitud' con decimales (ej: 40.4137818,-3.6921271)"));
        }

        @AfterEach
        void tearDown() {
                jdbcTemplate.execute("TRUNCATE TABLE tour RESTART IDENTITY CASCADE");
                jdbcTemplate.execute("TRUNCATE TABLE point_of_interest RESTART IDENTITY CASCADE");
        }
}
