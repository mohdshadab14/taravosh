package com.cod_cp.service;

import com.cod_cp.model.CoachingIncident;
import com.cod_cp.repository.CoachingIncidentRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class CoachingIncidentService {

    private final CoachingIncidentRepository repository;

    public CoachingIncidentService(CoachingIncidentRepository repository) {
        this.repository = repository;
    }

    public List<CoachingIncident> findByCoachingManager(String coachingManager) {
        if (coachingManager == null || coachingManager.isBlank()) {
            throw new IllegalArgumentException("coachingManager is required");
        }
        return repository.findByCoachingManager(coachingManager.trim());
    }
}
