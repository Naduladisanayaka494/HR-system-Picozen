package com.hrms.hrm.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.hrms.hrm.entity.Location;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface LocationRepository extends JpaRepository<Location, Long> {
    List<Location> findByEmployeeId(Long employeeId);

    List<Location> findByEmployeeIdAndTimestampBetween(Long employeeId, LocalDateTime startTime, LocalDateTime endTime);

    List<Location> findByTimestampBetween(LocalDateTime startTime, LocalDateTime endTime);
}
