package com.jwi.groupwaremanager.repository;

import com.jwi.groupwaremanager.entity.HolidayHistory;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDateTime;
import java.util.List;

public interface HolidayHistoryRepository extends JpaRepository<HolidayHistory, Long> {
}
