package com.slraillink.booking.repository;

import com.slraillink.booking.domain.Coach;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface CoachRepository extends JpaRepository<Coach, Long> {

    List<Coach> findAllByOrderByCoachNumberAsc();
}
