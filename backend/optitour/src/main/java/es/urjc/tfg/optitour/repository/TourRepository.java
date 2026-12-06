package es.urjc.tfg.optitour.repository;

import java.util.Optional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import es.urjc.tfg.optitour.model.Tour;

public interface TourRepository extends JpaRepository<Tour, Long> {
    public Optional<Tour> findById(long id);

    public Optional<Tour> findByName(String name);

    @Query("SELECT t FROM Tour t WHERE SIZE(t.images) > 0")
    Page<Tour> findAllWithImages(Pageable pageable);
}
