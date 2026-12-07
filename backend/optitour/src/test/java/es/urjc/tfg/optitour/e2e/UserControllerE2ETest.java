package es.urjc.tfg.optitour.e2e;

import static io.restassured.RestAssured.get;
import static io.restassured.RestAssured.given;
import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.hamcrest.Matchers.equalTo;

import java.nio.charset.StandardCharsets;

import javax.sql.rowset.serial.SerialBlob;
import javax.sql.rowset.serial.SerialException;

import java.sql.Blob;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;
import java.util.Optional;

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
import es.urjc.tfg.optitour.DTO.UserDTO;
import es.urjc.tfg.optitour.DTO.UserEditDTO;
import es.urjc.tfg.optitour.DTO.BannedStatsDTO;
import es.urjc.tfg.optitour.DTO.CreatedDatesDTO;
import es.urjc.tfg.optitour.DTO.ImageDTO;
import es.urjc.tfg.optitour.DTO.PasswordDTO;
import es.urjc.tfg.optitour.DTO.PasswordEditDTO;
import es.urjc.tfg.optitour.DTO.UserCreateDTO;
import es.urjc.tfg.optitour.mapper.UserMapper;
import es.urjc.tfg.optitour.model.User;
import es.urjc.tfg.optitour.repository.UserRepository;
import es.urjc.tfg.optitour.security.jwt.LoginRequest;
import io.restassured.RestAssured;
import io.restassured.http.ContentType;
import io.restassured.response.Response;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
public class UserControllerE2ETest extends BaseIntegrationTest {
        private String getAdminAuthToken() {
                LoginRequest credentials = new LoginRequest("admin@optitour.com", "demo1234");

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
                return repository.findByEmail("example@example.com").orElseThrow().getId();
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

        @Autowired
        private UserRepository repository;

        @Autowired
        private JdbcTemplate jdbcTemplate;

        @Autowired
        PasswordEncoder encoder;

        @Autowired
        UserMapper mapper;

        @LocalServerPort
        private int port;

        @BeforeEach
        void setup() throws SerialException, SQLException {
                RestAssured.port = port;
                RestAssured.baseURI = "https://localhost";
                RestAssured.useRelaxedHTTPSValidation();
                jdbcTemplate.execute("TRUNCATE TABLE tour RESTART IDENTITY CASCADE");
                jdbcTemplate.execute("TRUNCATE TABLE point_of_interest RESTART IDENTITY CASCADE");
                jdbcTemplate.execute("TRUNCATE TABLE users RESTART IDENTITY CASCADE");

                repository.deleteAll();

                User newUser = new User("example@example.com", encoder.encode("demo1234"), "example", "111 111 111",
                                false,
                                "USER");
                User otherUser = new User("example1@example.com", encoder.encode("demo1234"), "example1", "111 111 111",
                                true,
                                "USER");
                User adminUser = new User("admin@optitour.com", encoder.encode("demo1234"), "admin", "111 111 111",
                                false,
                                "USER", "ADMIN");

                Blob imageFile = new SerialBlob("fake image".getBytes(StandardCharsets.UTF_8));
                newUser.setProfileImage(imageFile);

                LocalDate date = LocalDate.of(2026, 12, 25);
                LocalTime time = LocalTime.of(20, 0);
                LocalDateTime sample = LocalDateTime.of(date, time);

                newUser.setCreatedAt(sample);
                otherUser.setCreatedAt(sample);
                adminUser.setCreatedAt(sample);

                repository.save(newUser);
                repository.save(adminUser);
                repository.save(otherUser);
        }

        @Test
        @DisplayName("Calling api at /user/{id}/image should return correct user id")
        public void downloadImageTestE2ETest() {
                long firstId = getFirstId();

                byte[] result = get("/api/v1/user/" + firstId + "/image")
                                .then()
                                .statusCode(200)
                                .extract().asByteArray();

                assertNotNull(result);
                assertArrayEquals("fake image".getBytes(StandardCharsets.UTF_8), result);
        }

        @Test
        @DisplayName("Calling api at /user/{id}/image with incorrect id should respond with 404")
        public void downloadImageTestBadIdE2ETest() {
                get("/api/v1/user/1000/image")
                                .then()
                                .statusCode(404);
        }

        @Test
        @DisplayName("Posting at /user should create a new user")
        public void signUpE2ETest() throws SerialException, SQLException {
                UserCreateDTO newUser = new UserCreateDTO(
                                "other@example.com",
                                "111 111 111",
                                "other",
                                "Demo1234");

                Response response = given()
                                .contentType(ContentType.JSON)
                                .body(newUser)
                                .when()
                                .post("api/v1/user/")
                                .then()
                                .statusCode(201)
                                .extract().response();
                UserDTO createdDTO = response.as(UserDTO.class);

                assertNotNull(createdDTO);
                assertTrue(response.getHeader("Location").endsWith("/api/v1/user/" + createdDTO.id()));
                assertEquals(newUser.email(), createdDTO.email());
                assertEquals(newUser.userName(), createdDTO.userName());
                assertEquals(newUser.phoneNumber(), createdDTO.phoneNumber());
                assertEquals(false, createdDTO.isBanned());
                assertTrue(createdDTO.roles().contains("USER"));

                Optional<User> createdOp = repository.findById(createdDTO.id());
                User created = createdOp.get();

                assertNotNull(created);
                assertEquals("other@example.com", created.getEmail());
                assertEquals("other", created.getUserName());
        }

        @Test
        @DisplayName("Posting at /user/{id}/image should create a new profile image in correct user")
        public void uploadImageE2ETest() throws SerialException, SQLException {
                long firstId = getFirstId();

                // It's necessary to be logged in in order to upload images
                String authToken = getUserAuthToken();

                Response response = given()
                                .cookie("AuthToken", authToken)
                                .multiPart("file", "profile-image.jpg",
                                                "new image".getBytes(StandardCharsets.UTF_8), "image/jpeg")
                                .when()
                                .post("/api/v1/user/" + firstId + "/image")
                                .then()
                                .statusCode(201)
                                .extract().response();
                ImageDTO result = response.as(ImageDTO.class);

                assertNotNull(result);
                String location = response.getHeader("Location");
                assertTrue(location.endsWith("/api/v1/user/" + firstId + "/image"));
                get(location).then().statusCode(200);

                User user = repository.findById(firstId).get();
                assertNotNull(user.getProfileImage());
        }

        @Test
        @DisplayName("Posting at /user/{id}/image with bad id should response with 404")
        public void uploadImageBadIdE2ETest() {
                LoginRequest credentials = new LoginRequest("example@example.com", "demo1234");
                String authToken = given()
                                .contentType(ContentType.JSON)
                                .body(credentials)
                                .when()
                                .post("api/v1/auth/login")
                                .then()
                                .statusCode(200)
                                .extract().cookie("AuthToken");

                given()
                                .cookie("AuthToken", authToken)
                                .multiPart("file", "profile-image.jpg",
                                                "new image".getBytes(StandardCharsets.UTF_8), "image/jpeg")
                                .when()
                                .post("/api/v1/user/1000/image")
                                .then()
                                .statusCode(404);
        }

        @Test
        @DisplayName("Posting at /user/{id}/image with empty image should respond with 400")
        public void uploadImageEmptyImageE2ETest() {
                long firstId = getFirstId();

                LoginRequest credentials = new LoginRequest("example@example.com", "demo1234");
                String authToken = given()
                                .contentType(ContentType.JSON)
                                .body(credentials)
                                .when()
                                .post("api/v1/auth/login")
                                .then()
                                .statusCode(200)
                                .extract().cookie("AuthToken");

                given()
                                .cookie("AuthToken", authToken)
                                .multiPart("file", "empty-image.jpg", new byte[0], "image/jpeg")
                                .when()
                                .post("/api/v1/user/" + firstId + "/image")
                                .then()
                                .statusCode(400);
        }

        @Test
        @DisplayName("banUser should negate isBanned field in indicated user")
        public void banUserE2ETest() {
                String adminToken = getAdminAuthToken();

                long firstId = getFirstId();

                UserDTO user = given()
                                .cookie("AuthToken", adminToken)
                                .when()
                                .put("/api/v1/user/" + firstId + "/ban")
                                .then()
                                .statusCode(200)
                                .extract().as(UserDTO.class);

                assertTrue(user.isBanned());
        }

        @Test
        @DisplayName("banUser should return 403 status when called with no admin auth")
        public void banUserNoAdminE2ETest() {
                long firstId = getFirstId();

                given()
                                .when()
                                .put("/api/v1/user/" + firstId + "/ban")
                                .then()
                                .statusCode(403);
        }

        @Test
        @DisplayName("getUser should return the correct user")
        public void getUserE2ETest() {
                String adminToken = getAdminAuthToken();

                long firstId = getFirstId();

                UserDTO user = given()
                                .cookie("AuthToken", adminToken)
                                .when()
                                .get("/api/v1/user/" + firstId)
                                .then()
                                .extract().as(UserDTO.class);

                assertEquals("example@example.com", user.email());
                assertEquals("example", user.userName());
        }

        @Test
        @DisplayName("getUser should return 403 status when called with no admin auth")
        public void getUserNoAdminE2ETest() {
                long firstId = getFirstId();

                given()
                                .when()
                                .get("/api/v1/user/" + firstId)
                                .then()
                                .statusCode(403);
        }

        @Test
        @DisplayName("logging as a blocked user should return an error message")
        public void logAsBlockedUserE2Etest() {
                LoginRequest loginCredentials = new LoginRequest("example1@example.com", "demo1234");

                given()
                                .contentType(ContentType.JSON)
                                .body(loginCredentials)
                                .when()
                                .post("/api/v1/auth/login")
                                .then()
                                .statusCode(403)
                                .body("message", equalTo(
                                                "Tu cuenta ha sido bloqueada. \n Contacta con el administrador para más información."));
        }

        @Test
        @DisplayName("deleteUser endpoint should delete and return the logged user")
        public void deleteUserE2ETest() {
                String userToken = getUserAuthToken();

                UserDTO deletedUser = given()
                                .cookie("AuthToken", userToken)
                                .contentType(ContentType.JSON)
                                .body(new PasswordDTO("demo1234"))
                                .when()
                                .delete("/api/v1/user/")
                                .then()
                                .statusCode(200)
                                .extract().as(UserDTO.class);

                assertEquals("example@example.com", deletedUser.email());
                assertTrue(repository.findByEmail("example@example.com").isEmpty());
        }

        @Test
        @DisplayName("deleteUser endpoint called with incorrect pass should return 403 status code")
        public void deleteUserIncorrectPassE2ETest() {
                String userToken = getUserAuthToken();

                given()
                                .cookie("AuthToken", userToken)
                                .contentType(ContentType.JSON)
                                .body(new PasswordDTO("incorrect"))
                                .when()
                                .delete("/api/v1/user/")
                                .then()
                                .statusCode(403);
        }

        @Test
        @DisplayName("deleteUser endpoint called to delete a unique admin should return 403 status code")
        public void deleteUserUniqueAmdinE2ETest() {
                String adminToken = getAdminAuthToken();

                given()
                                .cookie("AuthToken", adminToken)
                                .contentType(ContentType.JSON)
                                .body(new PasswordDTO("Admin1234"))
                                .when()
                                .delete("/api/v1/user/")
                                .then()
                                .statusCode(403);

        }

        @Test
        @DisplayName("editUser controller should modify logged user")
        public void editUserE2ETest() {
                String userToken = getUserAuthToken();

                UserEditDTO editedUser = new UserEditDTO("updated@example.com", "123 456 789", "updated");

                Response response = given()
                                .cookie("AuthToken", userToken)
                                .contentType(ContentType.JSON)
                                .body(editedUser)
                                .when()
                                .put("/api/v1/user/")
                                .then()
                                .statusCode(200)
                                .extract().response();
                UserDTO updatedUser = response.as(UserDTO.class);

                assertEquals(editedUser.email(), updatedUser.email());
                assertEquals(editedUser.phoneNumber(), updatedUser.phoneNumber());
                assertEquals(editedUser.userName(), updatedUser.userName());
                assertNotNull(response.getCookie("AuthToken"));
                assertNotNull(response.getCookie("RefreshToken"));

                given()
                                .cookie("AuthToken", response.getCookie("AuthToken"))
                                .multiPart("file", "profile-image.jpg",
                                                "new image".getBytes(StandardCharsets.UTF_8), "image/jpeg")
                                .when()
                                .post("/api/v1/user/" + updatedUser.id() + "/image")
                                .then()
                                .statusCode(201);

                given()
                                .cookie("AuthToken", response.getCookie("AuthToken"))
                                .when()
                                .get("/api/v1/auth/logged")
                                .then()
                                .statusCode(200)
                                .body("email", equalTo(editedUser.email()));

                String refreshedAuthToken = given()
                                .cookie("RefreshToken", response.getCookie("RefreshToken"))
                                .when()
                                .post("/api/v1/auth/refresh")
                                .then()
                                .statusCode(200)
                                .extract().cookie("AuthToken");

                given()
                                .cookie("AuthToken", refreshedAuthToken)
                                .when()
                                .get("/api/v1/auth/logged")
                                .then()
                                .statusCode(200)
                                .body("email", equalTo(editedUser.email()));
        }

        @Test
        @DisplayName("editUser with repeated email should return 400 status code")
        public void editUserRepeatedEmailE2ETest() {
                String userToken = getUserAuthToken();

                UserEditDTO editedUser = new UserEditDTO("example1@example.com", "123 456 789", "updated");

                given()
                                .cookie("AuthToken", userToken)
                                .contentType(ContentType.JSON)
                                .body(editedUser)
                                .when()
                                .put("/api/v1/user/")
                                .then()
                                .statusCode(400);
        }

        @Test
        @DisplayName("editUser with repeated username should return 400 status code")
        public void editUserRepeatedUserNameE2ETest() {
                String userToken = getUserAuthToken();

                UserEditDTO editedUser = new UserEditDTO("example@example.com", "123 456 789", "example1");

                given()
                                .cookie("AuthToken", userToken)
                                .contentType(ContentType.JSON)
                                .body(editedUser)
                                .when()
                                .put("/api/v1/user/")
                                .then()
                                .statusCode(400);
        }

        @Test
        @DisplayName("editPassword shoud return new password and change logged user password")
        public void editPassword2ETest() {
                String userToken = getUserAuthToken();

                PasswordEditDTO body = new PasswordEditDTO("demo1234", "Edited1234");
                PasswordDTO result = given()
                                .cookie("AuthToken", userToken)
                                .contentType(ContentType.JSON)
                                .body(body)
                                .when()
                                .put("/api/v1/user/password")
                                .then()
                                .statusCode(200)
                                .extract().as(PasswordDTO.class);

                assertEquals(body.newPassword(), result.password());

                Optional<User> op = repository.findByEmail("example@example.com");
                User editedUser = op.get();
                assertTrue(encoder.matches(body.newPassword(), editedUser.getPassword()));
        }

        @Test
        @DisplayName("editPassword endpoint should return 403 if password is incorrect")
        public void editPasswordIncorrectPasswordE2ETest() {
                String userToken = getUserAuthToken();
                PasswordEditDTO body = new PasswordEditDTO("incorrect", "Edited1234");
                given()
                                .cookie("AuthToken", userToken)
                                .contentType(ContentType.JSON)
                                .body(body)
                                .when()
                                .put("/api/v1/user/password")
                                .then()
                                .statusCode(403);
        }

        @Test
        @DisplayName("signupAdmin endpoint should create a new user with the ADMIN role")
        public void signupAdminE2ETest() {
                String adminToken = getAdminAuthToken();

                UserCreateDTO newAdmin = new UserCreateDTO("new@optitour.com", "111 111 111", "New Admin", "Admin1234");

                Response response = given()
                                .cookie("AuthToken", adminToken)
                                .contentType(ContentType.JSON)
                                .body(newAdmin)
                                .when()
                                .post("/api/v1/user/admin")
                                .then()
                                .statusCode(201)
                                .extract().response();
                UserDTO result = response.as(UserDTO.class);

                assertNotNull(result);
                assertTrue(response.getHeader("Location").endsWith("/api/v1/user/" + result.id()));
                assertEquals(newAdmin.email(), result.email());
                assertEquals(newAdmin.userName(), result.userName());
                assertEquals(newAdmin.phoneNumber(), result.phoneNumber());
                assertEquals(false, result.isBanned());
                assertTrue(result.roles().contains("ADMIN"));

                User createdAdmin = repository.findById(result.id()).orElseThrow();
                assertNotNull(createdAdmin);
                assertEquals(newAdmin.email(), createdAdmin.getEmail());
                assertEquals(newAdmin.userName(), createdAdmin.getUserName());
                assertEquals(newAdmin.phoneNumber(), createdAdmin.getPhoneNumber());
                assertEquals(false, createdAdmin.getIsBanned());
                assertTrue(createdAdmin.getRoles().contains("ADMIN"));
        }

        @Test
        @DisplayName("signupAdmin with repeated email should return 400 status code")
        public void signupAdminRepeatedEmailE2ETest() {
                String adminToken = getAdminAuthToken();

                UserCreateDTO newAdmin = new UserCreateDTO("admin@optitour.com", "111 111 111", "New Admin",
                                "Admin1234");

                given()
                                .cookie("AuthToken", adminToken)
                                .contentType(ContentType.JSON)
                                .body(newAdmin)
                                .when()
                                .post("/api/v1/user/admin")
                                .then()
                                .statusCode(400);
        }

        @Test
        @DisplayName("signupAdmin with repeated username should return 400 status code")
        public void signupAdminRepeatedUserE2ETest() {
                String adminToken = getAdminAuthToken();

                UserCreateDTO newAdmin = new UserCreateDTO("new@optitour.com", "111 111 111", "admin",
                                "Admin1234");

                given()
                                .cookie("AuthToken", adminToken)
                                .contentType(ContentType.JSON)
                                .body(newAdmin)
                                .when()
                                .post("/api/v1/user/admin")
                                .then()
                                .statusCode(400);
        }

        @Test
        @DisplayName("Checks if pageable point of interest endpoint works properly")
        void pageableUsers2ETest() {
                String adminToken = getAdminAuthToken();

                List<UserDTO> result = given()
                                .cookie("AuthToken", adminToken)
                                .when()
                                .get("/api/v1/user/?page=0&size=2")
                                .then()
                                .statusCode(200)
                                .extract().jsonPath().getList("content", UserDTO.class);

                assertNotNull(result);
                assertEquals(2, result.size());

                assertEquals("example@example.com", result.get(0).email());
                assertEquals("admin@optitour.com", result.get(1).email());
        }

        @Test
        @DisplayName("Checks if pageable point of interest endpoint works properly")
        void pageableUsersNoAuthE2ETest() {
                String userToken = getUserAuthToken();

                given()
                                .cookie("AuthToken", userToken)
                                .when()
                                .get("/api/v1/user/?page=0&size=2")
                                .then()
                                .statusCode(403);
        }

        @Test
        @DisplayName("getUserChartData should return a CreatedDatesDTO objetc with the correct date")
        public void getUserChartDataE2ETest() {
                String adminToken = getAdminAuthToken();

                CreatedDatesDTO result = given()
                                .cookie("AuthToken", adminToken)
                                .when()
                                .get("/api/v1/user/date")
                                .then()
                                .statusCode(200)
                                .extract().as(CreatedDatesDTO.class);

                List<LocalDateTime> resultList = result.createdDates();
                assertNotNull(resultList);
                assertEquals(3, resultList.size());

                for (LocalDateTime date : resultList)
                        assertEquals(LocalDate.of(date.getYear(), date.getMonth(), date.getDayOfMonth()),
                                        LocalDate.of(2026, 12, 25));
        }

        @Test
        @DisplayName("getUserChartData endpoint should return 403 if user is not admin")
        public void getUserChartDataNoAuthE2ETest() {
                String userToken = getUserAuthToken();

                given()
                                .cookie("AuthToken", userToken)
                                .when()
                                .get("/api/v1/user/date")
                                .then()
                                .statusCode(403);
        }

        @Test
        @DisplayName("getBannedChartData endpoint should return the correct boolean list into a CreateDateDTO objetct")
        public void getBannedChartDataE2ETest() {
                String adminToken = getAdminAuthToken();

                BannedStatsDTO result = given()
                                .cookie("AuthToken", adminToken)
                                .when()
                                .get("/api/v1/user/banned")
                                .then()
                                .statusCode(200)
                                .extract().as(BannedStatsDTO.class);

                List<Boolean> resultList = result.bannedList();

                assertNotNull(resultList);
                assertEquals(3, resultList.size());

                List<Boolean> actual = repository.findAllBanned();

                for (int i = 0; i < 3; i++)
                        assertEquals(actual.get(i), resultList.get(i));
        }

        @Test
        @DisplayName("getBannedChartData endpoint should return 403 if user is not admin")
        public void getbannedChartDataNoAuthE2ETest() {
                String userToken = getUserAuthToken();

                given()
                                .cookie("AuthToken", userToken)
                                .when()
                                .get("/api/v1/user/banned")
                                .then()
                                .statusCode(403);
        }

        // ---------------- FIELD VALIDATION TESTS --------------------------------
        // ---------------- EMAIL VALIDATION TESTS --------------------------------

        @Test
        @DisplayName("signup user with blank email should return 400 status code")
        public void blankEmailSingupE2ETest() {
                UserCreateDTO dto = new UserCreateDTO(
                                "",
                                "111 111 111",
                                "example",
                                "Demo1234");
                given()
                                .contentType(ContentType.JSON)
                                .body(dto)
                                .when()
                                .post("/api/v1/user/")
                                .then()
                                .statusCode(400)
                                .body("message", equalTo(
                                                "El correo electrónico es obligatorio."));
        }

        @Test
        @DisplayName("signup user with invalid email should return 400 status code")
        public void invalidEmailSingupE2ETest() {
                UserCreateDTO dto = new UserCreateDTO(
                                "invalid",
                                "111 111 111",
                                "example",
                                "Demo1234");
                given()
                                .contentType(ContentType.JSON)
                                .body(dto)
                                .when()
                                .post("/api/v1/user/")
                                .then()
                                .statusCode(400)
                                .body("message", equalTo(
                                                "El correo electrónico debe tener un formato válido con un carácter '@'."));
        }

        @Test
        @DisplayName("signup user with 30+ character email should return 400 status code")
        public void thirtyCharsEmailSingupE2ETest() {
                UserCreateDTO dto = new UserCreateDTO(
                                "aaaaaasaaaaaaaa@aaaaaaaaaaa.com", // Email with 31 characters
                                "111 111 111",
                                "example",
                                "Demo1234");
                given()
                                .contentType(ContentType.JSON)
                                .body(dto)
                                .when()
                                .post("/api/v1/user/")
                                .then()
                                .statusCode(400)
                                .body("message", equalTo(
                                                "El correo electrónico no puede superar los 30 caracteres."));
        }

        // ---------------- PHONE VALIDATION TESTS --------------------------------

        @Test
        @DisplayName("signup user with 12+ character phone should return 400 status code")
        public void twelveCharPhoneE2ETest() {
                UserCreateDTO dto = new UserCreateDTO(
                                "example@example.com",
                                "111 111 111 111 111", // Phone with 15 characters
                                "example",
                                "Demo1234");
                given()
                                .contentType(ContentType.JSON)
                                .body(dto)
                                .when()
                                .post("/api/v1/user/")
                                .then()
                                .statusCode(400)
                                .body("message", equalTo(
                                                "El teléfono no puede superar los 12 caracteres."));
        }

        @Test
        @DisplayName("signup user with phone with non-number chars should return 400 status code")
        public void notNumberPhoneE2ETest() {
                UserCreateDTO dto = new UserCreateDTO(
                                "example@example.com",
                                "invalid", // Phone with 15 characters
                                "example",
                                "Demo1234");
                given()
                                .contentType(ContentType.JSON)
                                .body(dto)
                                .when()
                                .post("/api/v1/user/")
                                .then()
                                .statusCode(400)
                                .body("message", equalTo(
                                                "El teléfono solo puede contener números, espacios y opcionalmente el símbolo '+' al inicio."));
        }

        // ---------------- USERNAME VALIDATION TESTS --------------------------------

        @Test
        @DisplayName("signup user with blank username should return 400 status code")
        public void notBlankUserE2ETest() {
                UserCreateDTO dto = new UserCreateDTO(
                                "example@example.com",
                                "111 111 111",
                                "",
                                "Demo1234");
                given()
                                .contentType(ContentType.JSON)
                                .body(dto)
                                .when()
                                .post("/api/v1/user/")
                                .then()
                                .statusCode(400)
                                .body("message", equalTo(
                                                "El nombre de usuario es obligatiorio"));
        }

        @Test
        @DisplayName("signup user with 5- char username should return 400 status code")
        public void tooFewCharsUsernameE2ETest() {
                UserCreateDTO dto = new UserCreateDTO(
                                "example@example.com",
                                "111 111 111",
                                "inv", // username with 3 characters
                                "Demo1234");
                given()
                                .contentType(ContentType.JSON)
                                .body(dto)
                                .when()
                                .post("/api/v1/user/")
                                .then()
                                .statusCode(400)
                                .body("message", equalTo(
                                                "El nombre de usuario debe tener entre 5 y 20 caracteres."));
        }

        @Test
        @DisplayName("signup user with 20+ char username should return 400 status code")
        public void tooMuchCharsUsernameE2ETest() {
                UserCreateDTO dto = new UserCreateDTO(
                                "example@example.com",
                                "111 111 111",
                                "invalidinvalidinvalid", // username with 21 characters
                                "Demo1234");
                given()
                                .contentType(ContentType.JSON)
                                .body(dto)
                                .when()
                                .post("/api/v1/user/")
                                .then()
                                .statusCode(400)
                                .body("message", equalTo(
                                                "El nombre de usuario debe tener entre 5 y 20 caracteres."));
        }

        // ---------------- PASSWORD VALIDATION TESTS --------------------------------

        @Test
        @DisplayName("signup user with blank password should return 400 status code")
        public void blankPasswordE2ETest() {
                UserCreateDTO dto = new UserCreateDTO(
                                "example@example.com",
                                "111 111 111",
                                "example",
                                "");
                given()
                                .contentType(ContentType.JSON)
                                .body(dto)
                                .when()
                                .post("/api/v1/user/")
                                .then()
                                .statusCode(400)
                                .body("message", equalTo(
                                                "La contraseña es obligatoria"));
        }

        @Test
        @DisplayName("signup user with 8- char password should return 400 status code")
        public void tooFewCharPasswordE2ETest() {
                UserCreateDTO dto = new UserCreateDTO(
                                "example@example.com",
                                "111 111 111",
                                "example",
                                "inv"); // 3 char password
                given()
                                .contentType(ContentType.JSON)
                                .body(dto)
                                .when()
                                .post("/api/v1/user/")
                                .then()
                                .statusCode(400)
                                .body("message", equalTo(
                                                "La contraseña debe tener entre 8 y 20 caracteres"));
        }

        @Test
        @DisplayName("signup user with 8- char password should return 400 status code")
        public void tooMuchCharPasswordE2ETest() {
                UserCreateDTO dto = new UserCreateDTO(
                                "example@example.com",
                                "111 111 111",
                                "example",
                                "invalidinvalidinvalI1"); // 21 characteres password
                given()
                                .contentType(ContentType.JSON)
                                .body(dto)
                                .when()
                                .post("/api/v1/user/")
                                .then()
                                .statusCode(400)
                                .body("message", equalTo(
                                                "La contraseña debe tener entre 8 y 20 caracteres"));
        }

        @Test
        @DisplayName("signup user with password with no capital letter and not numbers should return 400 status code")
        public void noSecurePasswordE2ETest() {
                UserCreateDTO dto = new UserCreateDTO(
                                "example@example.com",
                                "111 111 111",
                                "example",
                                "insecurepassword");
                given()
                                .contentType(ContentType.JSON)
                                .body(dto)
                                .when()
                                .post("/api/v1/user/")
                                .then()
                                .statusCode(400)
                                .body("message", equalTo(
                                                "La contraseña debe contener al menos una letra mayúscula, una minúscula y un número."));
        }

        @AfterEach
        void tearDown() {
                jdbcTemplate.execute("TRUNCATE TABLE users RESTART IDENTITY CASCADE");
        }
}