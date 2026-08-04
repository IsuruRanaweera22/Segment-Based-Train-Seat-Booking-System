package com.slraillink.booking.repository;

import com.slraillink.booking.domain.Station;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface StationRepository extends JpaRepository<Station, Long> {

    List<Station> findAllByOrderBySequenceOrderAsc();

    Optional<Station> findByCode(String code);
}
