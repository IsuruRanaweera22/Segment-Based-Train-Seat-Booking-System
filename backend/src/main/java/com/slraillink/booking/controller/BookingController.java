package com.slraillink.booking.controller;

import com.slraillink.booking.dto.AvailableSeatDto;
import com.slraillink.booking.dto.BookingResponse;
import com.slraillink.booking.dto.CoachDto;
import com.slraillink.booking.dto.CreateBookingRequest;
import com.slraillink.booking.dto.FareQuoteDto;
import com.slraillink.booking.dto.SeatMapDto;
import com.slraillink.booking.dto.StationDto;
import com.slraillink.booking.service.BookingService;
import com.slraillink.booking.service.RouteService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api")
public class BookingController {

    private final RouteService routeService;
    private final BookingService bookingService;

    public BookingController(RouteService routeService, BookingService bookingService) {
        this.routeService = routeService;
        this.bookingService = bookingService;
    }

    @GetMapping("/stations")
    public List<StationDto> stations() {
        return routeService.getStations();
    }

    @GetMapping("/coaches")
    public List<CoachDto> coaches() {
        return routeService.getCoaches();
    }

    @GetMapping("/seats/available")
    public List<AvailableSeatDto> availableSeats(
            @RequestParam Long fromStationId,
            @RequestParam Long toStationId) {
        return bookingService.findAvailableSeats(fromStationId, toStationId);
    }

    @GetMapping("/seats/map")
    public SeatMapDto seatMap(
            @RequestParam Long fromStationId,
            @RequestParam Long toStationId) {
        return bookingService.getSeatMap(fromStationId, toStationId);
    }

    @GetMapping("/fare/quote")
    public FareQuoteDto fareQuote(
            @RequestParam Long fromStationId,
            @RequestParam Long toStationId) {
        return bookingService.quoteFare(fromStationId, toStationId);
    }

    @PostMapping("/bookings")
    @ResponseStatus(HttpStatus.CREATED)
    public BookingResponse createBooking(@Valid @RequestBody CreateBookingRequest request) {
        return bookingService.createBooking(request);
    }

    @GetMapping("/bookings/{id}")
    public BookingResponse getBooking(@PathVariable Long id) {
        return bookingService.getBooking(id);
    }
}
