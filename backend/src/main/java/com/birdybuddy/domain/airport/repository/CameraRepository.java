package com.birdybuddy.domain.airport.repository;

import com.birdybuddy.domain.airport.entity.Camera;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface CameraRepository extends JpaRepository<Camera, Integer> {
    List<Camera> findByAirportId(Integer airportId);
}
