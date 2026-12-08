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

    @GetMapping("/")
    public Page<TourDTO> getPagedTours(
            @PageableDefault(sort = "id", direction = Sort.Direction.ASC) Pageable pageable) {
        return service.getPagedTours(pageable).map(mapper::toDTO);
    }

    @GetMapping("/{id}")
    public TourDTO getTourById(@PathVariable long id) {
        Tour tour = service.getTourByIdWithImages(id);
        return mapper.toDTO(tour);
    }

    @DeleteMapping("/{id}")
    public TourDTO deleteTour(@PathVariable long id) {
        return service.deleteTourById(id);
    }

    @PostMapping("/")
    public ResponseEntity<TourDTO> createTour(@Valid @RequestBody TourCreateDTO newTourBody) {
        Tour newTour = service.createTour(newTourBody);
        URI location = fromCurrentRequest().path("/{id}").buildAndExpand(newTour.getId()).toUri();
        return ResponseEntity.created(location).body(mapper.toDTO(newTour));
    }

    @PostMapping("/{id}/image")
    public ResponseEntity<List<ImageDTO>> uploadImageFiles(@PathVariable long id,
            @RequestParam("file") Collection<MultipartFile> imageFiles) throws IOException {
        List<InputStream> streams = new ArrayList<>();
        for (MultipartFile imageFile : imageFiles) {
            streams.add(imageFile.getInputStream());
        }

        List<Image> images = imageService.createImageList(streams);
        images = service.addImagesToTour(id, images);

        URI location = fromCurrentContextPath().path("/api/v1/image/{id}").buildAndExpand(images.get(0).getId()).toUri();
        return ResponseEntity.created(location).body(imageMapper.toDTOs(images));
    }

    @DeleteMapping("/{tourId}/image/{imageId}")
    public ResponseEntity<Void> deleteImageFromTour(@PathVariable long tourId, @PathVariable long imageId) {
        service.deleteImageFromTour(tourId, imageId);
        return ResponseEntity.noContent().build();
    }

    @PutMapping("/{id}")
    public TourDTO editTour(@Valid @RequestBody TourCreateDTO newTour, @PathVariable long id) {
        return mapper.toDTO(service.editTourById(id, newTour));
    }
}