package com.slraillink.booking.repository;

import com.slraillink.booking.domain.Booking;
import com.slraillink.booking.domain.BookingStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

public interface BookingRepository extends JpaRepository<Booking, Long> {

    @Query("""
            SELECT b FROM Booking b
            JOIN FETCH b.fromStation fs
            JOIN FETCH b.toStation ts
            WHERE b.seat.id = :seatId
              AND b.status = :status
            """)
    List<Booking> findActiveBySeatId(@Param("seatId") Long seatId,
                                     @Param("status") BookingStatus status);

    @Query("""
            SELECT COUNT(b) > 0 FROM Booking b
            WHERE b.seat.id = :seatId
              AND b.status = 'CONFIRMED'
              AND b.fromStation.sequenceOrder < :toOrder
              AND b.toStation.sequenceOrder > :fromOrder
            """)
    boolean existsOverlappingBooking(@Param("seatId") Long seatId,
                                     @Param("fromOrder") int fromOrder,
                                     @Param("toOrder") int toOrder);

    @Query("""
            SELECT COALESCE(SUM(b.fare), 0) FROM Booking b
            WHERE b.status = 'CONFIRMED'
            """)
    BigDecimal totalConfirmedRevenue();

    @Query("""
            SELECT b FROM Booking b
            JOIN FETCH b.seat s
            JOIN FETCH s.coach
            JOIN FETCH b.fromStation
            JOIN FETCH b.toStation
            WHERE b.id = :id
            """)
    Optional<Booking> findDetailedById(@Param("id") Long id);

    List<Booking> findByStatusOrderByCreatedAtDesc(BookingStatus status);
}
