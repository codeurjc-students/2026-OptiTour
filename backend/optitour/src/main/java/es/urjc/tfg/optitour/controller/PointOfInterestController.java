package es.urjc.tfg.optitour.controller;

import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import es.urjc.tfg.optitour.DTO.ImageDTO;
import es.urjc.tfg.optitour.DTO.PointOfInterestCreateDTO;
import es.urjc.tfg.optitour.DTO.PointOfInterestDTO;
import es.urjc.tfg.optitour.DTO.CreatedDatesDTO;
import es.urjc.tfg.optitour.mapper.ImageMapper;
import es.urjc.tfg.optitour.mapper.PointOfInterestMapper;
import es.urjc.tfg.optitour.model.Image;
import es.urjc.tfg.optitour.model.PointOfInterest;
import es.urjc.tfg.optitour.service.ImageService;
import es.urjc.tfg.optitour.service.PointOfInterestService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;

import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

import static org.springframework.web.servlet.support.ServletUriComponentsBuilder.fromCurrentRequest;
import static org.springframework.web.servlet.support.ServletUriComponentsBuilder.fromCurrentContextPath;

import java.io.IOException;
import java.io.InputStream;
import java.net.URI;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;

@RestController
@RequestMapping("/api/v1/point-of-interest")
@Tag(name = "Points of Interest", description = "Endpoints for managing points of interest, their images, and statistics")
public class PointOfInterestController {

    private final PointOfInterestService service;
    private final PointOfInterestMapper mapper;
    private final ImageService imageService;
    private final ImageMapper imageMapper;

    public PointOfInterestController(PointOfInterestService service, PointOfInterestMapper mapper,
            ImageService imageService, ImageMapper imageMapper) {
        this.service = service;
        this.mapper = mapper;
        this.imageService = imageService;
        this.imageMapper = imageMapper;
    }

    @Operation(summary = "Get point of interest by ID", description = "Retrieves a complete point of interest with its associated images by its ID.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Point of interest retrieved successfully"),
            @ApiResponse(responseCode = "404", description = "Point of interest not found or has no images", content = @Content)
    })
    @GetMapping("/{id}")
    public PointOfInterestDTO getPoiById(
            @Parameter(description = "ID of the point of interest to retrieve") @PathVariable long id) {
        PointOfInterest poi = service.getPointOfInterestByIdWithImages(id);
        return mapper.toDTO(poi);
    }

    @Operation(summary = "Get paged points of interest", description = "Retrieves a paginated list of points of interest that have at least one image.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Paged list of points of interest retrieved successfully")
    })
    @GetMapping("/")
    public Page<PointOfInterestDTO> getPagedPois(
            @Parameter(description = "Pagination and sorting parameters") @PageableDefault(sort = "id", direction = Sort.Direction.ASC) Pageable pageable) {
        return service.getPagedPois(pageable).map(mapper::toDTO);
    }

    @Operation(summary = "Create a new point of interest", description = "Creates a new point of interest with the specified details.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "201", description = "Point of interest created successfully"),
            @ApiResponse(responseCode = "400", description = "Invalid input data or duplicate point of interest name", content = @Content)
    })
    @PostMapping("/")
    public ResponseEntity<PointOfInterestDTO> createPoi(
            @Valid @RequestBody PointOfInterestCreateDTO newPoiDTO) {
        PointOfInterest newPoi = service.saveNewPoi(newPoiDTO);
        URI location = fromCurrentRequest().path("/{id}").buildAndExpand(newPoi.getId()).toUri();
        return ResponseEntity.created(location).body(mapper.toDTO(newPoi));
    }

    @Operation(summary = "Upload images to a point of interest", description = "Uploads one or more image files and associates them with an existing point of interest.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "201", description = "Images uploaded and associated with the point of interest successfully"),
            @ApiResponse(responseCode = "400", description = "Invalid, null, or empty image file list", content = @Content),
            @ApiResponse(responseCode = "404", description = "Point of interest not found", content = @Content)
    })
    @PostMapping("/{id}/image")
    public ResponseEntity<List<ImageDTO>> uploadImageFiles(
            @Parameter(description = "ID of the point of interest to associate images with") @PathVariable long id,
            @Parameter(description = "Image files to upload") @RequestParam("file") Collection<MultipartFile> imageFiles)
            throws IOException {
        List<InputStream> streams = new ArrayList<>();

        for (MultipartFile imageFile : imageFiles)
            streams.add(imageFile.getInputStream());

        List<Image> images = imageService.createImageList(streams);
        images = service.addImagesToPoi(id, images);

        URI location = fromCurrentContextPath().path("/api/v1/image/{id}").buildAndExpand(images.get(0).getId())
                .toUri();

        return ResponseEntity.created(location).body(imageMapper.toDTOs(images));
    }

    @Operation(summary = "Delete point of interest by ID", description = "Deletes an existing point of interest by its ID, disassociating it from any tours, and returns the deleted data.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Point of interest deleted successfully"),
            @ApiResponse(responseCode = "404", description = "Point of interest not found", content = @Content)
    })
    @DeleteMapping("/{id}")
    public PointOfInterestDTO deletePoi(
            @Parameter(description = "ID of the point of interest to delete") @PathVariable long id) {
        return service.deletePoiById(id);
    }

    @Operation(summary = "Edit point of interest by ID", description = "Updates an existing point of interest's details.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Point of interest updated successfully"),
            @ApiResponse(responseCode = "400", description = "Invalid input data or duplicate point of interest name", content = @Content),
            @ApiResponse(responseCode = "404", description = "Point of interest not found", content = @Content)
    })
    @PutMapping("/{id}")
    public PointOfInterestDTO editPoi(
            @Parameter(description = "ID of the point of interest to update") @PathVariable long id,
            @Valid @RequestBody PointOfInterestCreateDTO body) {
        return mapper.toDTO(service.editPoiById(id, body));
    }

    @Operation(summary = "Delete an image from a point of interest", description = "Removes an image associated with a specific point of interest, provided it keeps at least one image.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "204", description = "Image removed from point of interest successfully", content = @Content),
            @ApiResponse(responseCode = "400", description = "Cannot delete the last remaining image of the point of interest", content = @Content),
            @ApiResponse(responseCode = "404", description = "Point of interest or associated image not found", content = @Content)
    })
    @DeleteMapping("/{poiId}/image/{imageId}")
    public ResponseEntity<Void> deleteImageFromPoi(
            @Parameter(description = "ID of the point of interest") @PathVariable long poiId,
            @Parameter(description = "ID of the image to remove") @PathVariable long imageId) {
        service.deleteImageFromPoi(poiId, imageId);
        return ResponseEntity.noContent().build();
    }

    @Operation(summary = "Get points of interest creation dates", description = "Retrieves the list of creation timestamps for all points of interest.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Points of interest creation dates retrieved successfully")
    })
    @GetMapping("/date")
    public CreatedDatesDTO getPoiChartData() {
        return new CreatedDatesDTO(service.getPoisDates());
    }
}