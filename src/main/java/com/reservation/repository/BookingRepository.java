package com.reservation.repository;

import com.reservation.entity.Booking;
import com.reservation.entity.BookingStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.Optional;
import java.util.Set;

public interface BookingRepository extends JpaRepository<Booking, Long> {

    boolean existsBySlotIdAndStatus(Long slotId, BookingStatus status);

    boolean existsBySlotId(Long slotId);

    @Query("""
        SELECT b.slot.id FROM Booking b
        WHERE b.slot.venue.id = :venueId
          AND b.slot.slotDate = :slotDate
          AND b.status = com.reservation.entity.BookingStatus.CONFIRMED
        """)
    Set<Long> findConfirmedSlotIds(@Param("venueId") Long venueId, @Param("slotDate") LocalDate slotDate);

    @Query("""
        SELECT b FROM Booking b
        JOIN FETCH b.slot s
        JOIN FETCH s.venue v
        WHERE b.user.id = :userId
        ORDER BY s.slotDate DESC, s.startTime DESC
        """)
    List<Booking> findByUserIdWithDetails(@Param("userId") Long userId);

    @Query("""
        SELECT b FROM Booking b
        JOIN FETCH b.user u
        JOIN FETCH b.slot s
        JOIN FETCH s.venue v
        WHERE v.owner.id = :ownerId
        ORDER BY s.slotDate DESC, s.startTime DESC
        """)
    List<Booking> findByOwnerIdWithDetails(@Param("ownerId") Long ownerId);

    @Query("""
        SELECT b FROM Booking b
        JOIN FETCH b.user u
        JOIN FETCH b.slot s
        JOIN FETCH s.venue v
        ORDER BY b.createdAt DESC
        """)
    List<Booking> findAllWithDetails();

    @Query("""
        SELECT b FROM Booking b
        JOIN FETCH b.user u
        JOIN FETCH b.slot s
        JOIN FETCH s.venue v
        WHERE b.id = :id
        """)
    Optional<Booking> findByIdWithDetails(@Param("id") Long id);

    @Query("SELECT COUNT(b) FROM Booking b WHERE b.slot.venue.id = :venueId")
    long countBookingsForVenue(@Param("venueId") Long venueId);

    /**
     * Finds confirmed bookings where the slot starts within the given date/time window.
     * Used by the notification scheduler to find bookings starting in ~30 minutes.
     */
    @Query("""
        SELECT b FROM Booking b
        JOIN FETCH b.user u
        JOIN FETCH b.slot s
        JOIN FETCH s.venue v
        WHERE b.status = com.reservation.entity.BookingStatus.CONFIRMED
          AND (
              (s.slotDate = :startDate AND s.startTime >= :startTime)
              OR (s.slotDate > :startDate AND s.slotDate < :endDate)
              OR (s.slotDate = :endDate AND s.startTime <= :endTime)
          )
        ORDER BY s.slotDate ASC, s.startTime ASC
        """)
    List<Booking> findConfirmedBookingsInTimeWindow(
        @Param("startDate") LocalDate startDate,
        @Param("endDate") LocalDate endDate,
        @Param("startTime") LocalTime startTime,
        @Param("endTime") LocalTime endTime);
}
