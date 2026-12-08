package es.urjc.tfg.optitour.e2e;

import java.nio.file.Path;
import java.time.Duration;
import java.util.ArrayList;
import java.util.List;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.support.ui.WebDriverWait;

import static org.openqa.selenium.support.ui.ExpectedConditions.elementToBeClickable;
import static org.openqa.selenium.support.ui.ExpectedConditions.urlToBe;
import static org.openqa.selenium.support.ui.ExpectedConditions.visibilityOfElementLocated;
import static org.hamcrest.Matchers.*;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.hamcrest.MatcherAssert.assertThat;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.ClassPathResource;
import org.springframework.core.io.Resource;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.transaction.support.TransactionTemplate;

import es.urjc.tfg.optitour.model.Image;
import es.urjc.tfg.optitour.model.PointOfInterest;
import es.urjc.tfg.optitour.model.Tour;
import es.urjc.tfg.optitour.repository.PointOfInterestRepository;
import es.urjc.tfg.optitour.repository.TourRepository;
import es.urjc.tfg.optitour.service.ImageService;
import es.urjc.tfg.optitour.service.TourService;

@SpringBootTest
public class TourServiceClientE2ETest {
    protected WebDriver driver;
    private WebDriverWait wait;

    @Autowired
    private PointOfInterestRepository repository;

    @Autowired
    private TourRepository tourRepository;

    @Autowired
    private TourService tourService;

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @Autowired
    private ImageService imageService;

    @Autowired
    private TransactionTemplate transactionTemplate;

    @BeforeEach
    public void setUp() {
        deleteTestTours();
        restoreDefaultPois();
        restoreDefaultTours();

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
            deleteTestTours();
            restoreDefaultPois();
            restoreDefaultTours();
        }
    }

    private void deleteTestTours() {
        try {
            List<Tour> testTours = tourRepository.findAll().stream()
                    .filter(tour -> tour.getName() != null
                            && (tour.getName().startsWith("New Tour ")
                                    || tour.getName().startsWith("Test tour ")
                                    || (tour.getId() != 1L && ("Tour editado".equals(tour.getName())
                                            || "Madrid, España".equals(tour.getName())))))
                    .toList();

            for (Tour tour : testTours) {
                try {
                    tourService.deleteTourById(tour.getId());
                } catch (Exception e) {
                    tourRepository.delete(tour);
                }
            }
            tourRepository.flush();
        } catch (Exception e) {
            System.err.println("Could not delete test tours: " + e.getMessage());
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

    private void restoreDefaultTours() {
        try {
            transactionTemplate.executeWithoutResult(status -> {
                Tour madridTour = tourRepository.findById(1L).orElse(null);
                if (madridTour == null) {
                    jdbcTemplate.update(
                            "INSERT INTO tour (id, name, description, is_public, price) "
                                    + "VALUES (1, 'Madrid, España', 'Descubre la capital de España, sus museos y su vibrante vida nocturna.', TRUE, 0.0)");
                    madridTour = tourRepository.findById(1L)
                            .orElseThrow(
                                    () -> new IllegalStateException("Could not recreate the default Madrid tour."));
                } else {
                    boolean modified = false;
                    if (!"Madrid, España".equals(madridTour.getName())) {
                        madridTour.setName("Madrid, España");
                        modified = true;
                    }
                    if (!"Descubre la capital de España, sus museos y su vibrante vida nocturna."
                            .equals(madridTour.getDescription())) {
                        madridTour.setDescription(
                                "Descubre la capital de España, sus museos y su vibrante vida nocturna.");
                        modified = true;
                    }
                    if (modified) {
                        tourRepository.saveAndFlush(madridTour);
                    }
                }

                if (madridTour != null) {
                    List<PointOfInterest> madridPois = new ArrayList<>();
                    for (long poiId = 1L; poiId <= 5L; poiId++) {
                        PointOfInterest poi = repository.findById(poiId).orElse(null);
                        if (poi == null) {
                            throw new IllegalStateException("Could not restore default POI " + poiId + ".");
                        }
                        madridPois.add(poi);
                    }
                    madridTour.setPois(madridPois);
                    tourRepository.saveAndFlush(madridTour);

                    Integer imageCount = jdbcTemplate.queryForObject(
                            "SELECT COUNT(*) FROM image WHERE tour_id = 1", Integer.class);
                    if (imageCount == null || imageCount == 0) {
                        for (int i = 1; i <= 3; i++) {
                            try {
                                Resource imgRes = new ClassPathResource(
                                        "/sample-images/tour/madrid/madrid-" + i + ".jpg");
                                if (imgRes.exists()) {
                                    Image createdImage = imageService.createImage(imgRes.getInputStream());
                                    createdImage.setTour(madridTour);
                                    imageService.saveImage(createdImage);
                                }
                            } catch (Exception ignored) {
                            }
                        }
                    }
                }
            });
        } catch (Exception e) {
            throw new IllegalStateException("Could not restore default tours.", e);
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
    @DisplayName("Check if paginated tour list in frontend is correct")
    public void paginatedToursClientE2ETest() {
        driver.get("http://localhost:5173");
        try {
            Thread.sleep(1000);
        } catch (Exception e) {
        }

        wait.until(visibilityOfElementLocated(By.className("ot-tour-card__title")));

        WebElement tourTitle = driver.findElement(By.className("ot-tour-card__title"));
        String listItemText = tourTitle.getText();

        assertThat(listItemText, containsString("Madrid, España"));

        WebElement tourDesc = driver.findElement(By.className("ot-tour-desc"));
        String tourDescText = tourDesc.getText();

        assertThat(tourDescText,
                containsString("Descubre la capital de España, sus museos y su vibrante vida nocturna."));
    }

    @Test
    @DisplayName("Checks if loadMore botton works properly")
    public void loadMoreTest() throws InterruptedException {
        driver.get("http://localhost:5173");

        WebElement loadMoreButton = wait.until(elementToBeClickable(By.className("load-more-button")));

        ((JavascriptExecutor) driver).executeScript("arguments[0].scrollIntoView(true);", loadMoreButton);
        Thread.sleep(500);

        loadMoreButton.click();

        WebElement newTourCard = wait.until(visibilityOfElementLocated(By.xpath(
                "//div[contains(@class, 'ot-tour-card__title') and text()='Roma, Italia']")));

        String romaTitle = newTourCard.getText();
        assertThat(romaTitle, containsString("Roma, Italia"));
    }

    @Test
    @DisplayName("Checks if tour detail page works properly")
    public void tourDetailTest() {
        driver.get("http://localhost:5173");

        WebElement seeMoreButton = wait.until(elementToBeClickable(By.cssSelector("a[href='/tour/1']")));
        ((JavascriptExecutor) driver).executeScript("arguments[0].click();", seeMoreButton);

        WebElement title = wait.until(visibilityOfElementLocated(By.className("ot-tour-detail__title")));
        WebElement desc = wait.until(visibilityOfElementLocated(
                By.xpath("//*[text()='Descubre la capital de España, sus museos y su vibrante vida nocturna.']")));

        assertEquals("Madrid, España", title.getText());
        assertEquals("Descubre la capital de España, sus museos y su vibrante vida nocturna.", desc.getText());

        WebElement poiTitle = wait.until(visibilityOfElementLocated(
                By.xpath("//*[text()='Museo del Prado']")));

        assertEquals("Museo del Prado", poiTitle.getText());
    }

    @Test
    @DisplayName("Check if tour not found page works properly")
    public void tourNotFoundTest() {
        driver.get("http://localhost:5173/tour/100");

        WebElement title = wait.until(visibilityOfElementLocated(By.tagName("h1")));
        WebElement errorCard = driver.findElement(By.className("ot-error-card"));

        assertEquals("404: Tour no encontrado", title.getText());
        assertEquals("No existe ningún tour con el ID 100.", errorCard.getText());
    }

    @Test
    @DisplayName("Checks if tour deletion workflow works properly")
    public void deleteTourClientE2ETest() throws Exception {
        String testTourName = "Test tour deletion " + System.currentTimeMillis();
        Tour createdTour = new Tour(testTourName, "Tour created for the deletion E2E test.",
                new ArrayList<>(), 0.0, true);
        Image testImage = new Image();
        testImage.setImageFile(new javax.sql.rowset.serial.SerialBlob(new byte[] { 1, 2, 3 }));
        testImage.setTour(createdTour);
        createdTour.getImages().add(testImage);
        tourRepository.saveAndFlush(createdTour);

        driver.get("http://localhost:5173/admin/tours");
        login("admin@optitour.com", "Admin1234");

        wait.until(urlToBe("http://localhost:5173/admin/tours"));
        wait.until(visibilityOfElementLocated(By.className("ot-tour-list-item")));

        List<WebElement> pageButtons = driver
                .findElements(By.cssSelector(".ot-pagination-bar button.ot-pagination-bar__btn"));
        if (pageButtons.size() > 1) {
            String lastPageAriaLabel = pageButtons.get(pageButtons.size() - 1).getAttribute("aria-label");
            By targetPageSelector = By
                    .cssSelector("button[aria-label='" + lastPageAriaLabel + "'][aria-current='page']");
            wait.until(d -> {
                if (!d.findElements(targetPageSelector).isEmpty()) {
                    return true;
                }
                if (d.findElements(By.className("ot-spinner-wrap")).isEmpty()) {
                    List<WebElement> buttons = d
                            .findElements(By.cssSelector(".ot-pagination-bar button.ot-pagination-bar__btn"));
                    if (!buttons.isEmpty()) {
                        WebElement btn = buttons.get(buttons.size() - 1);
                        ((JavascriptExecutor) d).executeScript("arguments[0].scrollIntoView({block: 'center'});", btn);
                        ((JavascriptExecutor) d).executeScript("arguments[0].click();", btn);
                    }
                }
                return !d.findElements(targetPageSelector).isEmpty();
            });
        }

        WebElement testTour = wait.until(visibilityOfElementLocated(By.xpath(
                "//div[contains(@class,'ot-tour-list-item')][.//span[contains(@class,'ot-list-item__title') and text()='"
                        + testTourName + "']]")));
        testTour.findElement(By.className("btn-outline-danger")).click();

        WebElement confirmButton = wait.until(visibilityOfElementLocated(By.className("ot-modal__nav-btn")));
        confirmButton.click();

        WebElement confirmText = wait.until(visibilityOfElementLocated(By.id("confirmMessage")));
        assertEquals("Se ha eliminado correctamente el tour " + testTourName, confirmText.getText());
    }

    @Test
    @DisplayName("Checks if tour builder works properly")
    public void createTourClientE2ETest() {
        String createdTourName = "New Tour " + System.currentTimeMillis();
        driver.get("http://localhost:5173/tour-builder");
        login("admin@optitour.com", "Admin1234");

        wait.until(visibilityOfElementLocated(By.className("ot-route-builder__add-btn")));

        List<WebElement> addPoiButtons = driver
                .findElements(By.className("ot-route-builder__add-btn"));

        addPoiButtons.get(0).click();
        addPoiButtons.get(1).click();
        addPoiButtons.get(2).click();

        WebElement calculateRouteButton = driver.findElement(By.className("ot-route-builder__calc-btn"));
        calculateRouteButton.click();

        WebElement nameField = wait.until(visibilityOfElementLocated(By.id("routeName")));
        WebElement descField = driver.findElement(By.id("routeDescription"));
        WebElement priceField = driver.findElement(By.id("routePrice"));
        WebElement imageField = driver.findElement(By.id("upload-route-images"));
        WebElement submitButton = driver.findElement(By.className("ot-route-builder__form-submit"));

        nameField.sendKeys(createdTourName);
        descField.sendKeys("New tour description");
        priceField.sendKeys(String.valueOf(10.0));

        String firstImagePath = Path.of("..", "..", "docs", "images", "tour-service-e2e-test.png")
                .toAbsolutePath().normalize().toString();
        String secondImagePath = Path.of("..", "..", "docs", "images", "tour-service-client-integration-test.png")
                .toAbsolutePath().normalize().toString();
        imageField.sendKeys(firstImagePath + "\n" + secondImagePath);
        wait.until(driver -> driver.findElements(By.className("ot-image-upload-field__image-slot")).size() == 2);

        wait.until(elementToBeClickable(submitButton)).click();
        wait.until(urlToBe("http://localhost:5173/admin/tours"));

        WebElement seeDetailButton = wait.until(elementToBeClickable(By.className("ot-modal__nav-btn")));
        seeDetailButton.click();

        WebElement tourTitle = wait.until(visibilityOfElementLocated(By.className("ot-tour-detail__title")));
        assertEquals(createdTourName, tourTitle.getText());
    }

    @Test
    @DisplayName("Checks if tour builder works properly for tour edition")
    public void editTourClientE2ETest() {
        driver.get("http://localhost:5173/admin/tours");
        login("admin@optitour.com", "Admin1234");

        wait.until(visibilityOfElementLocated(By.id("editButton")));
        List<WebElement> editButtons = driver.findElements(By.id("editButton"));
        editButtons.get(0).click();

        wait.until(urlToBe("http://localhost:5173/admin/tours/edit/1"));
        wait.until(visibilityOfElementLocated(By.className("ot-route-builder__remove-btn")));
        List<WebElement> removeButtons = driver.findElements(By.className("ot-route-builder__remove-btn"));

        for (WebElement removeButton : removeButtons)
            assertEquals("Quitar del tour", removeButton.getText());

        WebElement calcButton = driver.findElement(By.className("ot-route-builder__calc-btn"));
        calcButton.click();

        WebElement formTitle = wait.until(visibilityOfElementLocated(By.className("ot-panel-subtitle")));
        assertEquals("Editando: Madrid, España", formTitle.getText());

        WebElement nameField = driver.findElement(By.id("routeName"));
        WebElement descField = driver.findElement(By.id("routeDescription"));
        WebElement priceField = driver.findElement(By.id("routePrice"));
        WebElement submitButton = driver.findElement(By.className("ot-route-builder__form-submit"));

        assertEquals("Madrid, España", nameField.getAttribute("value"));
        assertEquals("Descubre la capital de España, sus museos y su vibrante vida nocturna.",
                descField.getAttribute("value"));
        assertEquals("0", priceField.getAttribute("value"));

        nameField.clear();
        nameField.sendKeys("Edited Tour");

        submitButton.click();

        wait.until(urlToBe("http://localhost:5173/admin/tours"));

        WebElement seeDetailModalButton = wait
                .until(elementToBeClickable(By.cssSelector(".ot-modal__nav-btn")));
        seeDetailModalButton.click();

        WebElement editedTourTitle = wait.until(visibilityOfElementLocated(By.className("ot-tour-detail__title")));

        assertEquals("Edited Tour", editedTourTitle.getText());
    }
}