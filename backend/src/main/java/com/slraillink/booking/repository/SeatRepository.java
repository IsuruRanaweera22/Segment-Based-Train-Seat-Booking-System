package com.slraillink.booking.repository;

import com.slraillink.booking.domain.CoachType;
import com.slraillink.booking.domain.Seat;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import jakarta.persistence.LockModeType;
import java.util.List;
import java.util.Optional;

public interface SeatRepository extends JpaRepository<Seat, Long> {

    @Query("""
            SELECT s FROM Seat s
            JOIN FETCH s.coach c
            WHERE c.type = :coachType
            ORDER BY c.coachNumber, s.seatNumber
            """)
    List<Seat> findAllByCoachType(@Param("coachType") CoachType coachType);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT s FROM Seat s JOIN FETCH s.coach WHERE s.id = :id")
    Optional<Seat> findByIdForUpdate(@Param("id") Long id);
}
