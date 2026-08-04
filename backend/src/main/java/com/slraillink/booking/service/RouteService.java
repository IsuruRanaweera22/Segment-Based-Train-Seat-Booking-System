package com.slraillink.booking.service;

import com.slraillink.booking.domain.Coach;
import com.slraillink.booking.domain.Station;
import com.slraillink.booking.dto.CoachDto;
import com.slraillink.booking.dto.StationDto;
import com.slraillink.booking.repository.CoachRepository;
import com.slraillink.booking.repository.StationRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class RouteService {

    private final StationRepository stationRepository;
    private final CoachRepository coachRepository;

    public RouteService(StationRepository stationRepository, CoachRepository coachRepository) {
        this.stationRepository = stationRepository;
        this.coachRepository = coachRepository;
    }

    @Transactional(readOnly = true)
    public List<StationDto> getStations() {
        return stationRepository.findAllByOrderBySequenceOrderAsc().stream()
                .map(this::toStationDto)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<CoachDto> getCoaches() {
        return coachRepository.findAllByOrderByCoachNumberAsc().stream()
                .map(this::toCoachDto)
                .toList();
    }

    private StationDto toStationDto(Station station) {
        return new StationDto(
                station.getId(),
                station.getCode(),
                station.getName(),
                station.getSequenceOrder(),
                station.getDistanceKm()
        );
    }

    private CoachDto toCoachDto(Coach coach) {
        return new CoachDto(
                coach.getId(),
                coach.getCoachNumber(),
                coach.getType().name(),
                coach.getSeatCount()
        );
    }
}
