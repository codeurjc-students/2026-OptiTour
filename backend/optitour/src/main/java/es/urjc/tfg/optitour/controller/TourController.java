package es.urjc.tfg.optitour.controller;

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
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import static org.springframework.web.servlet.support.ServletUriComponentsBuilder.fromCurrentRequest;
import static org.springframework.web.servlet.support.ServletUriComponentsBuilder.fromCurrentContextPath;

import es.urjc.tfg.optitour.DTO.ImageDTO;
import es.urjc.tfg.optitour.service.TourService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import es.urjc.tfg.optitour.DTO.TourCreateDTO;
import es.urjc.tfg.optitour.DTO.TourDTO;
import es.urjc.tfg.optitour.mapper.ImageMapper;
import es.urjc.tfg.optitour.mapper.TourMapper;
import es.urjc.tfg.optitour.model.Image;
import es.urjc.tfg.optitour.model.Tour;
import es.urjc.tfg.optitour.service.ImageService;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.PutMapping;

@RestController
@RequestMapping("/api/v1/tour")
@Tag(name = "Tours", description = "Endpoints for managing tours and their associated images")
public class TourController {
    private final TourService service;
    private final TourMapper mapper;
    private final ImageService imageService;
    private final ImageMapper imageMapper;

    TourController(TourService service, TourMapper mapper, ImageService imageService, ImageMapper imageMapper) {
        this.service = service;
        this.mapper = mapper;
        this.imageService = imageService;
        this.imageMapper = imageMapper;
    }

    @Operation(summary = "Get paged tours", description = "Retrieves a paginated list of tours that have at least one image.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Paged list of tours retrieved successfully")
    })
    @GetMapping("/")
    public Page<TourDTO> getPagedTours(
            @Parameter(description = "Pagination and sorting parameters") @PageableDefault(sort = "id", direction = Sort.Direction.ASC) Pageable pageable) {
        return service.getPagedTours(pageable).map(mapper::toDTO);
    }

    @Operation(summary = "Get tour by ID", description = "Retrieves a complete tour with its associated images by its ID.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Tour retrieved successfully"),
            @ApiResponse(responseCode = "404", description = "Tour not found or has no images", content = @Content)
    })
    @GetMapping("/{id}")
    public TourDTO getTourById(@Parameter(description = "ID of the tour to retrieve") @PathVariable long id) {
        Tour tour = service.getTourByIdWithImages(id);
        return mapper.toDTO(tour);
    }

    @Operation(summary = "Delete tour by ID", description = "Deletes an existing tour by its ID and returns the deleted tour data.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Tour deleted successfully"),
            @ApiResponse(responseCode = "404", description = "Tour not found", content = @Content)
    })
    @DeleteMapping("/{id}")
    public TourDTO deleteTour(@Parameter(description = "ID of the tour to delete") @PathVariable long id) {
        return service.deleteTourById(id);
    }

    @Operation(summary = "Create a new tour", description = "Creates a new tour with the specified details and existing points of interest.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "201", description = "Tour created successfully"),
            @ApiResponse(responseCode = "400", description = "Invalid input data, duplicate tour name, POI without images, or POIs from different cities", content = @Content),
            @ApiResponse(responseCode = "404", description = "One or more selected points of interest not found", content = @Content)
    })
    @PostMapping("/")
    public ResponseEntity<TourDTO> createTour(@Valid @RequestBody TourCreateDTO newTourBody) {
        Tour newTour = service.createTour(newTourBody);
        URI location = fromCurrentRequest().path("/{id}").buildAndExpand(newTour.getId()).toUri();
        return ResponseEntity.created(location).body(mapper.toDTO(newTour));
    }

    @Operation(summary = "Upload images to a tour", description = "Uploads one or more image files and associates them with an existing tour.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "201", description = "Images uploaded and associated with the tour successfully"),
            @ApiResponse(responseCode = "400", description = "Invalid, null, or empty image file list", content = @Content),
            @ApiResponse(responseCode = "404", description = "Tour not found", content = @Content)
    })
    @PostMapping("/{id}/image")
    public ResponseEntity<List<ImageDTO>> uploadImageFiles(
            @Parameter(description = "ID of the tour to associate images with") @PathVariable long id,
            @Parameter(description = "Image files to upload") @RequestParam("file") Collection<MultipartFile> imageFiles)
            throws IOException {
        List<InputStream> streams = new ArrayList<>();
        for (MultipartFile imageFile : imageFiles) {
            streams.add(imageFile.getInputStream());
        }

        List<Image> images = imageService.createImageList(streams);
        images = service.addImagesToTour(id, images);

        URI location = fromCurrentContextPath().path("/api/v1/image/{id}").buildAndExpand(images.get(0).getId())
                .toUri();
        return ResponseEntity.created(location).body(imageMapper.toDTOs(images));
    }

    @Operation(summary = "Delete an image from a tour", description = "Removes an image associated with a specific tour, provided the tour keeps at least one image.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "204", description = "Image removed from tour successfully", content = @Content),
            @ApiResponse(responseCode = "400", description = "Cannot delete the last remaining image of the tour", content = @Content),
            @ApiResponse(responseCode = "404", description = "Tour or associated image not found", content = @Content)
    })
    @DeleteMapping("/{tourId}/image/{imageId}")
    public ResponseEntity<Void> deleteImageFromTour(
            @Parameter(description = "ID of the tour") @PathVariable long tourId,
            @Parameter(description = "ID of the image to remove") @PathVariable long imageId) {
        service.deleteImageFromTour(tourId, imageId);
        return ResponseEntity.noContent().build();
    }

    @Operation(summary = "Edit tour by ID", description = "Updates an existing tour's details and associated points of interest.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Tour updated successfully"),
            @ApiResponse(responseCode = "400", description = "Invalid input data, POI without images, or POIs from different cities", content = @Content),
            @ApiResponse(responseCode = "404", description = "Tour or one or more selected points of interest not found", content = @Content)
    })
    @PutMapping("/{id}")
    public TourDTO editTour(
            @Valid @RequestBody TourCreateDTO newTour,
            @Parameter(description = "ID of the tour to update") @PathVariable long id) {
        return mapper.toDTO(service.editTourById(id, newTour));
    }
}