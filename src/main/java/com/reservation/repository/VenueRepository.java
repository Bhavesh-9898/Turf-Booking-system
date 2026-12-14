package com.reservation.repository;

import com.reservation.entity.Venue;
import com.reservation.entity.VenueType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface VenueRepository extends JpaRepository<Venue, Long> {

    List<Venue> findByOwnerIdOrderByCreatedAtDesc(Long ownerId);

    List<Venue> findAllByOrderByCreatedAtDesc();

    boolean existsByNameIgnoreCaseAndOwnerId(String name, Long ownerId);

    @Query("""
        SELECT v FROM Venue v
        WHERE v.active = true
          AND (:type IS NULL OR v.type = :type)
          AND (:city IS NULL OR LOWER(v.city) LIKE LOWER(CONCAT('%', :city, '%')))
        ORDER BY v.createdAt DESC
        """)
    List<Venue> searchActiveVenues(@Param("type") VenueType type, @Param("city") String city);
}
