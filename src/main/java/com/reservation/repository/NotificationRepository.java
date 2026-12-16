package com.reservation.repository;

import com.reservation.entity.Notification;
import com.reservation.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Set;

public interface NotificationRepository extends JpaRepository<Notification, Long> {

    List<Notification> findByUserOrderByCreatedAtDesc(User user);

    List<Notification> findByUserAndReadFalseOrderByCreatedAtDesc(User user);

    @Query("""
        SELECT n FROM Notification n
        WHERE n.user = :user AND n.read = false
        ORDER BY n.createdAt DESC
        """)
    List<Notification> findTop5ByUserAndReadFalseOrderByCreatedAtDesc(@Param("user") User user);

    long countByUserAndReadFalse(User user);

    @Query("""
        SELECT n.relatedBookingId FROM Notification n
        WHERE n.relatedBookingId IN :bookingIds
        """)
    Set<Long> findRelatedBookingIds(@Param("bookingIds") Set<Long> bookingIds);
}