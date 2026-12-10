package es.urjc.tfg.optitour.controller;

import java.sql.SQLException;

import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.core.io.Resource;

import es.urjc.tfg.optitour.service.ImageService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;

import org.springframework.http.MediaType;
import org.springframework.http.MediaTypeFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

@RestController
@RequestMapping("/api/v1/image/")
@Tag(name = "Images", description = "Endpoints for retrieving stored image files and random image IDs")
public class ImageController {
    private final ImageService imageService;

    public ImageController(ImageService imageService) {
        this.imageService = imageService;
    }

    @Operation(summary = "Get image file by ID", description = "Retrieves the binary file of a stored image by its ID.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Image file retrieved successfully"),
            @ApiResponse(responseCode = "404", description = "Image not found", content = @Content)
    })
    @GetMapping("/{id}")
    public ResponseEntity<Object> getImageFile(
            @Parameter(description = "ID of the image to retrieve") @PathVariable long id) throws SQLException {
        Resource imageFile = imageService.getImageFile(id);

        MediaType mediaType = MediaTypeFactory
                .getMediaType(imageFile)
                .orElse(MediaType.IMAGE_JPEG);

        return ResponseEntity.ok().contentType(mediaType).body(imageFile);
    }

    // As login shows random images, it's necessary to show ramdonly an available
    // id. So, we replace random selector logic to backend. In here, we can
    // query the database for available IDs.

    @Operation(summary = "Get random image ID", description = "Retrieves a random ID from the available images stored in the system.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Random image ID retrieved successfully"),
            @ApiResponse(responseCode = "404", description = "No images stored in the system", content = @Content)
    })
    @GetMapping("/random")
    public Long getRandomId() {
        return imageService.getRandomId();
    }
}