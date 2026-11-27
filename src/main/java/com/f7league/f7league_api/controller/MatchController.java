package com.f7league.f7league_api.controller;

import com.f7league.f7league_api.model.CloseRegistrationRequest;
import com.f7league.f7league_api.model.Match;
import com.f7league.f7league_api.service.MatchService;
import jakarta.servlet.http.HttpSession;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/matches")
public class MatchController {

    private final MatchService matchService;

    public MatchController(MatchService matchService) {
        this.matchService = matchService;
    }

    @PostMapping("/close-registration")
    public ResponseEntity<String> closeRegistration(@RequestBody CloseRegistrationRequest request, HttpSession session) {
        if (session.getAttribute("admin") == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("Solo el administrador puede hacer esto.");
        }
        String result = matchService.closeRegistration(request.getDate());
        if (result.equals("OK")) {
            String message = "Inscripciones cerradas. Se generaron " + matchService.countMatches() + " partidos.";
            return ResponseEntity.status(HttpStatus.CREATED).body(message);
        }
        return ResponseEntity.badRequest().body(result);
    }

    @GetMapping
    public List<Match> getSchedule() {
        return matchService.getSchedule();
    }
}