package com.slraillink.booking.service;

import com.slraillink.booking.domain.Booking;
import com.slraillink.booking.domain.BookingStatus;
import com.slraillink.booking.domain.CoachType;
import com.slraillink.booking.domain.Seat;
import com.slraillink.booking.domain.Station;
import com.slraillink.booking.dto.AvailableSeatDto;
import com.slraillink.booking.dto.BookingResponse;
import com.slraillink.booking.dto.CreateBookingRequest;
import com.slraillink.booking.dto.FareQuoteDto;
import com.slraillink.booking.dto.SeatMapDto;
import com.slraillink.booking.dto.SeatMapRowDto;
import com.slraillink.booking.dto.SegmentBookingDto;
import com.slraillink.booking.exception.BookingConflictException;
import com.slraillink.booking.exception.InvalidJourneyException;
import com.slraillink.booking.exception.ResourceNotFoundException;
import com.slraillink.booking.repository.BookingRepository;
import com.slraillink.booking.repository.SeatRepository;
import com.slraillink.booking.repository.StationRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

@Service
public class BookingService {

    private final StationRepository stationRepository;
    private final SeatRepository seatRepository;
    private final BookingRepository bookingRepository;
    private final FareService fareService;

    public BookingService(StationRepository stationRepository,
                          SeatRepository seatRepository,
                          BookingRepository bookingRepository,
                          FareService fareService) {
        this.stationRepository = stationRepository;
        this.seatRepository = seatRepository;
        this.bookingRepository = bookingRepository;
        this.fareService = fareService;
    }

    @Transactional(readOnly = true)
    public List<AvailableSeatDto> findAvailableSeats(Long fromStationId, Long toStationId) {
        Journey journey = resolveJourney(fromStationId, toStationId);
        BigDecimal fare = fareService.calculateFare(journey.from(), journey.to());

        List<Seat> seats = seatRepository.findAllByCoachType(CoachType.RESERVED);
        List<AvailableSeatDto> available = new ArrayList<>();

        for (Seat seat : seats) {
            List<Booking> active = bookingRepository.findActiveBySeatId(seat.getId(), BookingStatus.CONFIRMED);
            if (!hasOverlap(active, journey.from(), journey.to())) {
                available.add(new AvailableSeatDto(
                        seat.getId(),
                        seat.getCoach().getCoachNumber(),
                        seat.getSeatNumber(),
                        fare,
                        toSegmentDtos(active)
                ));
            }
        }

        return available;
    }

    @Transactional(readOnly = true)
    public SeatMapDto getSeatMap(Long fromStationId, Long toStationId) {
        Journey journey = resolveJourney(fromStationId, toStationId);
        BigDecimal fare = fareService.calculateFare(journey.from(), journey.to());
        List<Seat> seats = seatRepository.findAllByCoachType(CoachType.RESERVED);

        List<SeatMapRowDto> rows = new ArrayList<>();
        for (Seat seat : seats) {
            List<Booking> active = bookingRepository.findActiveBySeatId(seat.getId(), BookingStatus.CONFIRMED);
            boolean available = !hasOverlap(active, journey.from(), journey.to());
            rows.add(new SeatMapRowDto(
                    seat.getId(),
                    seat.getCoach().getCoachNumber(),
                    seat.getSeatNumber(),
                    available,
                    fare,
                    toSegmentDtos(active)
            ));
        }

        return new SeatMapDto(fromStationId, toStationId, rows);
    }

    @Transactional(readOnly = true)
    public FareQuoteDto quoteFare(Long fromStationId, Long toStationId) {
        Journey journey = resolveJourney(fromStationId, toStationId);
        double distance = fareService.journeyDistanceKm(journey.from(), journey.to());
        BigDecimal fare = fareService.calculateFare(journey.from(), journey.to());
        return new FareQuoteDto(fromStationId, toStationId, distance, fare);
    }

    @Transactional
    public BookingResponse createBooking(CreateBookingRequest request) {
        Journey journey = resolveJourney(request.fromStationId(), request.toStationId());

        Seat seat = seatRepository.findByIdForUpdate(request.seatId())
                .orElseThrow(() -> new ResourceNotFoundException("Seat not found"));

        if (seat.getCoach().getType() != CoachType.RESERVED) {
            throw new InvalidJourneyException("Only reserved coach seats support segment booking");
        }

        boolean overlap = bookingRepository.existsOverlappingBooking(
                seat.getId(),
                journey.from().getSequenceOrder(),
                journey.to().getSequenceOrder()
        );

        if (overlap) {
            throw new BookingConflictException("This seat is no longer available for the selected segment");
        }

        Booking booking = new Booking();
        booking.setSeat(seat);
        booking.setFromStation(journey.from());
        booking.setToStation(journey.to());
        booking.setPassengerName(request.passengerName().trim());
        booking.setPassengerEmail(request.passengerEmail().trim().toLowerCase());
        booking.setFare(fareService.calculateFare(journey.from(), journey.to()));
        booking.setStatus(BookingStatus.CONFIRMED);

        Booking saved = bookingRepository.save(booking);
        return toResponse(bookingRepository.findDetailedById(saved.getId()).orElseThrow());
    }

    @Transactional(readOnly = true)
    public BookingResponse getBooking(Long id) {
        Booking booking = bookingRepository.findDetailedById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Booking not found"));
        return toResponse(booking);
    }

    private Journey resolveJourney(Long fromStationId, Long toStationId) {
        Station from = stationRepository.findById(fromStationId)
                .orElseThrow(() -> new ResourceNotFoundException("Origin station not found"));
        Station to = stationRepository.findById(toStationId)
                .orElseThrow(() -> new ResourceNotFoundException("Destination station not found"));
        fareService.validateJourney(from, to);
        return new Journey(from, to);
    }

    private boolean hasOverlap(List<Booking> bookings, Station from, Station to) {
        int fromOrder = from.getSequenceOrder();
        int toOrder = to.getSequenceOrder();
        return bookings.stream().anyMatch(b ->
                b.getFromStation().getSequenceOrder() < toOrder
                        && b.getToStation().getSequenceOrder() > fromOrder
        );
    }

    private List<SegmentBookingDto> toSegmentDtos(List<Booking> bookings) {
        return bookings.stream()
                .map(b -> new SegmentBookingDto(
                        b.getId(),
                        b.getFromStation().getName(),
                        b.getToStation().getName(),
                        b.getFromStation().getSequenceOrder(),
                        b.getToStation().getSequenceOrder()
                ))
                .toList();
    }

    private BookingResponse toResponse(Booking booking) {
        return new BookingResponse(
                booking.getId(),
                booking.getSeat().getId(),
                booking.getSeat().getCoach().getCoachNumber(),
                booking.getSeat().getSeatNumber(),
                booking.getFromStation().getName(),
                booking.getToStation().getName(),
                booking.getPassengerName(),
                booking.getPassengerEmail(),
                booking.getFare(),
                booking.getStatus().name(),
                booking.getCreatedAt()
        );
    }

    private record Journey(Station from, Station to) {
    }
}
