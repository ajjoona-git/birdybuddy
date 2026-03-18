package com.birdybuddy.domain.airport.repository;

import com.birdybuddy.domain.airport.entity.Airport;
import org.springframework.data.jpa.repository.JpaRepository;

public interface AirportRepository extends JpaRepository<Airport, Integer> {
}
