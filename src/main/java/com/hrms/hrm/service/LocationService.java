package com.hrms.hrm.service;


import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import com.hrms.hrm.entity.Location;
import com.hrms.hrm.exception.ResourceNotFoundException;
import com.hrms.hrm.repository.LocationRepository;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class LocationService {

    private final LocationRepository locationRepository;

    public List<Location> getAllLocations() {
        return locationRepository.findAll();
    }

    public Location getLocationById(Long id) {
        return locationRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Location not found"));
    }

    public List<Location> getLocationsByEmployee(Long employeeId) {
        return locationRepository.findByEmployeeId(employeeId);
    }

    public List<Location> getLocationsByEmployeeAndTimeRange(
            Long employeeId, LocalDateTime startTime, LocalDateTime endTime) {
        return locationRepository.findByEmployeeIdAndTimestampBetween(employeeId, startTime, endTime);
    }

    public Location trackLocation(Location location) {
        if (location.getTimestamp() == null) {
            location.setTimestamp(LocalDateTime.now());
        }
        return locationRepository.save(location);
    }

    public void deleteLocation(Long id) {
        locationRepository.deleteById(id);
    }
}