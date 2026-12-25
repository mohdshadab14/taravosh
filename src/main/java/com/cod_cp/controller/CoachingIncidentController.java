package com.cod_cp.controller;

import com.cod_cp.model.CoachingIncident;
import com.cod_cp.service.CoachingIncidentService;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@RestController
public class CoachingIncidentController {

    private final CoachingIncidentService service;

    public CoachingIncidentController(CoachingIncidentService service) {
        this.service = service;
    }

    @GetMapping("/api/coaching-incidents")
    public List<CoachingIncident> getByCoachingManager(@RequestParam String coachingManager) {
        try {
            return service.findByCoachingManager(coachingManager);
        } catch (IllegalArgumentException ex) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, ex.getMessage(), ex);
        }
    }
}
