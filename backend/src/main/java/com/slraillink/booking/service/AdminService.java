package com.slraillink.booking.service;

import com.slraillink.booking.domain.BookingStatus;
import com.slraillink.booking.domain.Coach;
import com.slraillink.booking.domain.CoachType;
import com.slraillink.booking.dto.AdminStatsDto;
import com.slraillink.booking.dto.CoachOccupancyDto;
import com.slraillink.booking.repository.BookingRepository;
import com.slraillink.booking.repository.CoachRepository;
import com.slraillink.booking.repository.SeatRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;

@Service
public class AdminService {

    private final CoachRepository coachRepository;
    private final SeatRepository seatRepository;
    private final BookingRepository bookingRepository;

    public AdminService(CoachRepository coachRepository,
                        SeatRepository seatRepository,
                        BookingRepository bookingRepository) {
        this.coachRepository = coachRepository;
        this.seatRepository = seatRepository;
        this.bookingRepository = bookingRepository;
    }

    @Transactional(readOnly = true)
    public AdminStatsDto getStats() {
        long totalSeats = seatRepository.findAllByCoachType(CoachType.RESERVED).size();
        long confirmedBookings = bookingRepository.findByStatusOrderByCreatedAtDesc(BookingStatus.CONFIRMED).size();

        List<CoachOccupancyDto> occupancy = new ArrayList<>();
        for (Coach coach : coachRepository.findAllByOrderByCoachNumberAsc()) {
            if (coach.getType() != CoachType.RESERVED) {
                continue;
            }
            long booked = bookingRepository.findByStatusOrderByCreatedAtDesc(BookingStatus.CONFIRMED).stream()
                    .filter(b -> b.getSeat().getCoach().getId().equals(coach.getId()))
                    .count();
            occupancy.add(new CoachOccupancyDto(coach.getCoachNumber(), booked, coach.getSeatCount()));
        }

        return new AdminStatsDto(
                totalSeats,
                confirmedBookings,
                bookingRepository.totalConfirmedRevenue(),
                occupancy
        );
    }
}
