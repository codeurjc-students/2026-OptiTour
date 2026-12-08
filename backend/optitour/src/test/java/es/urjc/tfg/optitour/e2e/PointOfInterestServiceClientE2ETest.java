package es.urjc.tfg.optitour.e2e;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.openqa.selenium.support.ui.ExpectedConditions.elementToBeClickable;
import static org.openqa.selenium.support.ui.ExpectedConditions.invisibilityOfElementLocated;
import static org.openqa.selenium.support.ui.ExpectedConditions.urlToBe;
import static org.openqa.selenium.support.ui.ExpectedConditions.visibilityOfElementLocated;

import java.nio.file.Path;
import java.time.Duration;
import java.util.List;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.TimeoutException;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.logging.LogType;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.core.io.ClassPathResource;
import org.springframework.core.io.Resource;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.transaction.support.TransactionTemplate;

import es.urjc.tfg.optitour.model.Image;
import es.urjc.tfg.optitour.model.PointOfInterest;
import es.urjc.tfg.optitour.repository.PointOfInterestRepository;
import es.urjc.tfg.optitour.repository.TourRepository;
import es.urjc.tfg.optitour.service.ImageService;
import es.urjc.tfg.optitour.service.PointOfInterestService;

@SpringBootTest
public class PointOfInterestServiceClientE2ETest {
    protected WebDriver driver;
    private WebDriverWait wait;

    @Autowired
    PointOfInterestRepository repository;

    @Autowired
    private PointOfInterestService poiService;

    @Autowired
    private TourRepository tourRepository;

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @Autowired
    private ImageService imageService;

    @Autowired
    private TransactionTemplate transactionTemplate;

    @BeforeEach
    public void setUp() {
        deleteTestPois();
        restoreDefaultPois();

        ChromeOptions options = new ChromeOptions();
        options.setAcceptInsecureCerts(true);
        options.addArguments("--ignore-certificate-errors");
        options.addArguments("--headless=new");
        options.addArguments("--no-sandbox");
        options.addArguments("--disable-dev-shm-usage");
        options.addArguments("--disable-gpu");
        options.addArguments("--window-size=1920,1080");

        driver = new ChromeDriver(options);
        wait = new WebDriverWait(driver, Duration.ofSeconds(15));
    }

    @AfterEach
    public void tearDown() {
        try {
            if (driver != null) {
                driver.quit();
            }
        } finally {
            deleteTestPois();
            restoreDefaultPois();
        }
    }

    private void deleteTestPois() {
        try {
            List<PointOfInterest> testPois = repository.findAll().stream()
                    .filter(poi -> poi.getName() != null
                            && (poi.getName().startsWith("New POI ")
                                    || poi.getName().startsWith("Test POI ")
                                    || (poi.getId() != 1L && ("Punto de interés editado".equals(poi.getName())
                                            || "Museo del Prado".equals(poi.getName())))))
                    .toList();

            for (PointOfInterest poi : testPois) {
                try {
                    poiService.deletePoiById(poi.getId());
                } catch (Exception e) {
                    repository.delete(poi);
                }
            }
            repository.flush();
        } catch (Exception e) {
            System.err.println("Could not delete test POIs: " + e.getMessage());
        }
    }

    private void restoreDefaultPois() {
        try {
            transactionTemplate.executeWithoutResult(status -> {
                PointOfInterest prado = repository.findById(1L).orElse(null);
                if (prado == null) {
                    jdbcTemplate.update(
                            "INSERT INTO point_of_interest (id, name, description, city, address, coords, created_at) "
                                    + "VALUES (1, 'Museo del Prado', 'Pinacoteca con obras maestras de Velázquez y Goya.', "
                                    + "'Madrid', 'Calle de Ruiz de Alarcón, 23', '40.4137818,-3.6921271', NOW())");
                    prado = repository.findById(1L)
                            .orElseThrow(() -> new IllegalStateException("Could not recreate the default Prado POI."));
                } else {
                    boolean modified = false;
                    if (!"Museo del Prado".equals(prado.getName())) {
                        prado.setName("Museo del Prado");
                        modified = true;
                    }
                    if (!"Pinacoteca con obras maestras de Velázquez y Goya.".equals(prado.getDescription())) {
                        prado.setDescription("Pinacoteca con obras maestras de Velázquez y Goya.");
                        modified = true;
                    }
                    if (!"Madrid".equals(prado.getCity())) {
                        prado.setCity("Madrid");
                        modified = true;
                    }
                    if (!"Calle de Ruiz de Alarcón, 23".equals(prado.getAddress())) {
                        prado.setAddress("Calle de Ruiz de Alarcón, 23");
                        modified = true;
                    }
                    if (!"40.4137818,-3.6921271".equals(prado.getCoords())) {
                        prado.setCoords("40.4137818,-3.6921271");
                        modified = true;
                    }
                    if (modified) {
                        repository.saveAndFlush(prado);
                    }
                }

                if (prado != null) {
                    final PointOfInterest finalPrado = prado;
                    tourRepository.findAll().stream()
                            .filter(t -> "Madrid, España".equals(t.getName()))
                            .findFirst()
                            .ifPresent(madridTour -> {
                                if (madridTour.getPois().stream().noneMatch(p -> p.getId() == 1L)) {
                                    madridTour.getPois().add(0, finalPrado);
                                    tourRepository.saveAndFlush(madridTour);
                                }
                            });

                    Integer imageCount = jdbcTemplate.queryForObject(
                            "SELECT COUNT(*) FROM image WHERE poi_id = 1", Integer.class);
                    if (imageCount == null || imageCount == 0) {
                        for (int i = 1; i <= 3; i++) {
                            try {
                                Resource imgRes = new ClassPathResource(
                                        "/sample-images/poi/madrid/museo-del-prado/museo-del-prado-" + i + ".jpg");
                                if (imgRes.exists()) {
                                    Image createdImage = imageService.createImage(imgRes.getInputStream());
                                    createdImage.setPoi(finalPrado);
                                    imageService.saveImage(createdImage);
                                }
                            } catch (Exception ignored) {
                            }
                        }
                    }
                }
            });
        } catch (Exception e) {
            throw new IllegalStateException("Could not restore default POIs.", e);
        }
    }

    private void login(String email, String password) {
        WebElement emailField = wait.until(visibilityOfElementLocated(By.id("loginEmail")));
        WebElement passField = driver.findElement(By.id("loginPassword"));
        WebElement submitButton = driver.findElement(By.className("ot-login__submit"));

        emailField.sendKeys(email);
        passField.sendKeys(password);
        submitButton.click();
    }

    @Test
    @DisplayName("Checks if poi detail page renders properly with production data")
    public void poiDetailPageTest() {
        // We go directly to tour detail page.
        // We already tested se more button on index, it's not necessary to start in
        // index.
        driver.get("http://localhost:5173/tour/1");

        WebElement seeMoreButton = wait.until(elementToBeClickable(By.cssSelector("a[href='/point-of-interest/1']")));
        ((JavascriptExecutor) driver).executeScript("arguments[0].click();", seeMoreButton);

        WebElement title = wait.until(visibilityOfElementLocated(By.className("ot-poi-detail__title")));
        WebElement desc = wait.until(visibilityOfElementLocated(
                By.xpath("//*[text()='Pinacoteca con obras maestras de Velázquez y Goya.']")));
        WebElement cityAndAddress = wait.until(visibilityOfElementLocated(
                By.xpath("//dt[text()='Ciudad y dirección']/following-sibling::dd")));
        WebElement coords = wait.until(visibilityOfElementLocated(
                By.xpath("//*[text()='40.4137818,-3.6921271']")));

        assertEquals("Museo del Prado", title.getText());
        assertEquals("Pinacoteca con obras maestras de Velázquez y Goya.", desc.getText());
        assertEquals("Madrid: Calle de Ruiz de Alarcón, 23", cityAndAddress.getText());
        assertEquals("40.4137818,-3.6921271", coords.getText());

        WebElement availableTour = wait.until(visibilityOfElementLocated(
                By.xpath("//*[text()='Madrid, España']")));
        assertEquals("Madrid, España", availableTour.getText());

    }

    @Test
    @DisplayName("Checks if poi not found page works properly")
    public void poiNotFoundTest() {
        driver.get("http://localhost:5173/point-of-interest/1000");

        WebElement title = wait.until(visibilityOfElementLocated(By.tagName("h1")));
        WebElement errorCard = driver.findElement(By.className("ot-error-card"));

        assertEquals("404: Punto de interés no encontrado", title.getText());
        assertEquals("No existe ningún punto de interés con el ID 1000.", errorCard.getText());
    }

    @Test
    @DisplayName("Checks if pagination in poi panel works properly")
    public void poiManagementClientE2ETest() {
        driver.get("http://localhost:5173/admin/poi");
        login("admin@optitour.com", "Admin1234");

        wait.until(visibilityOfElementLocated(By.className("ot-list-item__title")));
        List<WebElement> items = driver.findElements(By.className("ot-list-item__title"));

        assertNotNull(items);
        assertEquals(10, items.size());

        List<WebElement> pageButtons = driver.findElements(By.className("ot-pagination-bar__btn"));
        WebElement pageButton = pageButtons.get(1);
        pageButton.click();

        wait.until(invisibilityOfElementLocated((By.className("ot-spinner"))));

        wait.until(visibilityOfElementLocated(By.className("ot-list-item__title")));
        List<WebElement> moreItems = driver.findElements(By.className("ot-list-item__title"));
        WebElement firstTitle = driver.findElement(By.className("ot-list-item__title"));

        assertNotNull(moreItems);
        assertEquals(10, moreItems.size());
        assertEquals("Catedral y Giralda", firstTitle.getText());
    }

    @Test
    @DisplayName("Checks if poi ammount displayed is correct")
    public void poiManagementAmmountClientE2ETest() {
        driver.get("http://localhost:5173/admin/poi");
        login("admin@optitour.com", "Admin1234");

        wait.until(visibilityOfElementLocated(By.className("ot-list-item__title")));
        WebElement ammountCard = wait.until(visibilityOfElementLocated(By.className("ot-stat-card__value")));
        assertEquals(repository.count(), Integer.parseInt(ammountCard.getText()));
    }

    @Test
    @DisplayName("Checks if poi creation form works properly, and then the detail is showed")
    public void poiCreationFormClientE2ETest() {
        driver.get("http://localhost:5173/admin/addpoi");
        login("admin@optitour.com", "Admin1234");

        wait.until(urlToBe("http://localhost:5173/admin/addpoi"));

        String createdPoiName = "New POI " + System.currentTimeMillis();
        WebElement nameField = wait.until(visibilityOfElementLocated(By.id("poiName")));
        WebElement descField = driver.findElement(By.id("poiDescription"));
        WebElement cityField = driver.findElement(By.id("poiCity"));
        WebElement addressField = driver.findElement(By.id("poiAddress"));
        WebElement latitudeField = driver.findElement(By.id("poiLat"));
        WebElement longitudeField = driver.findElement(By.id("poiLng"));
        WebElement imageField = driver.findElement(By.id("upload-image"));

        nameField.sendKeys(createdPoiName);
        descField.sendKeys("New POI desc");
        cityField.sendKeys("Test City");
        addressField.sendKeys("Test address");
        latitudeField.sendKeys("1.11111");
        longitudeField.sendKeys("1.11111");
        String firstImagePath = Path.of("..", "..", "docs", "images", "tour-service-e2e-test.png")
                .toAbsolutePath().normalize().toString();
        String secondImagePath = Path.of("..", "..", "docs", "images", "tour-service-client-integration-test.png")
                .toAbsolutePath().normalize().toString();
        imageField.sendKeys(firstImagePath + "\n" + secondImagePath);

        // Wait for image slots to be rendered, ensuring React processed the file inputs
        wait.until(driver -> driver.findElements(By.className("ot-image-upload-field__image-slot")).size() == 2);

        try {
            Thread.sleep(1000);
        } catch (InterruptedException ignored) {
        }

        WebElement submitButton = wait.until(elementToBeClickable(By.className("ot-create-poi__submit")));
        ((JavascriptExecutor) driver).executeScript("arguments[0].scrollIntoView({block: 'center'});", submitButton);
        try {
            submitButton.click();
        } catch (Exception e) {
            ((JavascriptExecutor) driver).executeScript("arguments[0].click();", submitButton);
        }

        try {
            wait.until(driver -> driver.getCurrentUrl().equals("http://localhost:5173/admin/poi")
                    || !driver.findElements(By.className("ot-error-card")).isEmpty());
        } catch (TimeoutException e) {
            String url = driver.getCurrentUrl();
            String btnText = "";
            String btnDisabled = "";
            try {
                WebElement btn = driver.findElement(By.className("ot-create-poi__submit"));
                btnText = btn.getText();
                btnDisabled = String.valueOf(btn.getAttribute("disabled"));
            } catch (Exception ignored) {
            }
            List<WebElement> invalidFeedbacks = driver.findElements(By.className("invalid-feedback"));
            StringBuilder feedbackMsg = new StringBuilder();
            for (WebElement fb : invalidFeedbacks) {
                if (fb.isDisplayed() && !fb.getText().isBlank()) {
                    feedbackMsg.append("[").append(fb.getText()).append("] ");
                }
            }
            List<WebElement> errorCards = driver.findElements(By.className("ot-error-card"));
            StringBuilder errorCardMsg = new StringBuilder();
            for (WebElement ec : errorCards) {
                errorCardMsg.append("[").append(ec.getText()).append("] ");
            }
            StringBuilder consoleLogs = new StringBuilder();
            try {
                for (var entry : driver.manage().logs().get(LogType.BROWSER)) {
                    consoleLogs.append("[").append(entry.getLevel()).append("] ").append(entry.getMessage())
                            .append(" ");
                }
            } catch (Exception ignored) {
            }
            throw new AssertionError("POI creation timeout after 15s! URL: " + url
                    + " | Submit button text: '" + btnText + "'"
                    + " | Button disabled attr: '" + btnDisabled + "'"
                    + " | Validation errors: " + feedbackMsg
                    + " | Error card: " + errorCardMsg
                    + " | Browser console: " + consoleLogs, e);
        }

        assertEquals("http://localhost:5173/admin/poi", driver.getCurrentUrl(),
                () -> {
                    List<WebElement> errors = driver.findElements(By.className("ot-error-card"));
                    return errors.isEmpty() ? "POI creation timed out without navigating to /admin/poi"
                            : "POI creation failed: " + errors.get(0).getText();
                });
        WebElement modalNavButton = wait
                .until(elementToBeClickable(By.className("ot-modal__nav-btn")));
        ((JavascriptExecutor) driver).executeScript("arguments[0].click();", modalNavButton);

        PointOfInterest newPoi = repository.findByName(createdPoiName).get();
        assertNotNull(newPoi);

        wait.until(urlToBe("http://localhost:5173/point-of-interest/" + newPoi.getId()));

        WebElement poiName = wait.until(visibilityOfElementLocated(By.className("ot-poi-detail__title")));
        assertEquals(createdPoiName, poiName.getText());
    }

    @Test
    @DisplayName("Checks if poi creation form should show error card if name is repeated")
    public void poiCreationFormClientRepeatedNameE2ETest() {
        driver.get("http://localhost:5173/admin/addpoi");
        login("admin@optitour.com", "Admin1234");

        wait.until(urlToBe("http://localhost:5173/admin/addpoi"));

        WebElement nameField = wait.until(visibilityOfElementLocated(By.id("poiName")));
        WebElement descField = driver.findElement(By.id("poiDescription"));
        WebElement cityField = driver.findElement(By.id("poiCity"));
        WebElement addressField = driver.findElement(By.id("poiAddress"));
        WebElement latitudeField = driver.findElement(By.id("poiLat"));
        WebElement longitudeField = driver.findElement(By.id("poiLng"));
        WebElement imageField = driver.findElement(By.id("upload-image"));

        nameField.sendKeys("Puerta del Sol");
        descField.sendKeys("New POI desc");
        cityField.sendKeys("Test City");
        addressField.sendKeys("Test address");
        latitudeField.sendKeys("1.11111");
        longitudeField.sendKeys("1.11111");
        String firstImagePath = Path.of("..", "..", "docs", "images", "tour-service-e2e-test.png")
                .toAbsolutePath().normalize().toString();
        String secondImagePath = Path.of("..", "..", "docs", "images", "tour-service-client-integration-test.png")
                .toAbsolutePath().normalize().toString();
        imageField.sendKeys(firstImagePath + "\n" + secondImagePath);

        wait.until(driver -> driver.findElements(By.className("ot-image-upload-field__image-slot")).size() == 2);

        try {
            Thread.sleep(1000);
        } catch (InterruptedException ignored) {
        }

        WebElement submitButton = wait.until(elementToBeClickable(By.className("ot-create-poi__submit")));
        ((JavascriptExecutor) driver).executeScript("arguments[0].scrollIntoView({block: 'center'});", submitButton);
        try {
            submitButton.click();
        } catch (Exception e) {
            ((JavascriptExecutor) driver).executeScript("arguments[0].click();", submitButton);
        }

        WebElement errorCard = wait.until(visibilityOfElementLocated(By.className("ot-error-card")));
        assertEquals(
                "Ya exisite un punto de interés con este nombre. Prueba con otro nombre e inténtalo de nuevo",
                errorCard.getText());
    }

    @Test
    @DisplayName("Checks if poi deletion works properly")
    public void poiDeletionE2EClientTest() {
        driver.get("http://localhost:5173/admin/poi");
        login("admin@optitour.com", "Admin1234");

        wait.until(urlToBe("http://localhost:5173/admin/poi"));
        wait.until(visibilityOfElementLocated(By.className("btn-outline-danger")));

        List<WebElement> allDeleteButtons = driver.findElements(By.className("btn-outline-danger"));
        WebElement firstDeleteButton = allDeleteButtons.get(0);
        firstDeleteButton.click();

        WebElement confirmButton = wait.until(visibilityOfElementLocated(By.className("ot-modal__nav-btn")));
        confirmButton.click();

        WebElement confirmMessage = wait.until(visibilityOfElementLocated(By.id("confirmMessage")));
        assertEquals("Se ha eliminado el siguiente punto de interés:\n" +
                "Museo del Prado", confirmMessage.getText().replace("\r\n", "\n"));
    }

    @Test
    @DisplayName("Checks if editing poi form works properly with correct data.")
    public void editPoiClientE2ETest() {
        driver.get("http://localhost:5173/admin/poi/edit/1");

        login("admin@optitour.com", "Admin1234");

        WebElement nameField = wait.until(visibilityOfElementLocated(By.id("poiName")));
        WebElement submitButton = driver.findElement(By.className("ot-create-poi__submit"));

        nameField.clear();
        nameField.sendKeys("Punto de interés editado");
        submitButton.click();

        wait.until(urlToBe("http://localhost:5173/admin/poi"));
        WebElement detailButton = wait
                .until(visibilityOfElementLocated(By.className("ot-modal__nav-btn")));
        detailButton.click();

        wait.until(urlToBe("http://localhost:5173/point-of-interest/1"));
        WebElement poiTitle = wait.until(visibilityOfElementLocated(By.className("ot-poi-detail__title")));

        assertEquals("Punto de interés editado", poiTitle.getText());
    }

    @Test
    @DisplayName("Checks if errorcard appears in case of duplicated name")
    public void editPoiRepeatedNameClientE2ETest() {
        driver.get("http://localhost:5173/admin/poi/edit/1");

        login("admin@optitour.com", "Admin1234");

        WebElement nameField = wait.until(visibilityOfElementLocated(By.id("poiName")));
        WebElement submitButton = driver.findElement(By.className("ot-create-poi__submit"));

        nameField.clear();
        nameField.sendKeys("Puerta del Sol");
        submitButton.click();

        WebElement errorCard = wait.until(visibilityOfElementLocated(By.className("ot-error-card")));
        assertEquals(
                "Ya exisite un punto de interés con este nombre. Prueba con otro nombre e inténtalo de nuevo",
                errorCard.getText());
    }
}
