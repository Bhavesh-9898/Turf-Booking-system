package com.reservation.repository;

import com.reservation.entity.TimeSlot;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.Optional;

public interface TimeSlotRepository extends JpaRepository<TimeSlot, Long> {

    List<TimeSlot> findByVenueIdAndSlotDateOrderByStartTimeAsc(Long venueId, LocalDate slotDate);

    boolean existsByVenueIdAndSlotDateAndStartTime(Long venueId, LocalDate slotDate, LocalTime startTime);

    boolean existsByVenueIdAndSlotDateAndStartTimeAndIdNot(Long venueId, LocalDate slotDate,
                                                           LocalTime startTime, Long id);

    @Query("SELECT ts FROM TimeSlot ts JOIN FETCH ts.venue WHERE ts.id = :id")
    Optional<TimeSlot> findByIdWithVenue(@Param("id") Long id);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT ts FROM TimeSlot ts JOIN FETCH ts.venue WHERE ts.id = :id")
    Optional<TimeSlot> findByIdWithLock(@Param("id") Long id);
}
