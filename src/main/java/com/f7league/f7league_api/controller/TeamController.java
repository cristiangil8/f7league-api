package com.f7league.f7league_api.controller;

import com.f7league.f7league_api.model.Team;
import com.f7league.f7league_api.service.TeamService;
import jakarta.servlet.http.HttpSession;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/teams")
public class TeamController {

    private final TeamService teamService;

    public TeamController(TeamService teamService) {
        this.teamService = teamService;
    }

    @PostMapping
    public ResponseEntity<String> addTeam(@RequestBody Team team) {
        String result = teamService.addTeam(team.getName());
        if (result.equals("OK")) {
            return ResponseEntity.status(HttpStatus.CREATED).body("Equipo inscrito correctamente.");
        }
        return ResponseEntity.badRequest().body(result);
    }

    @GetMapping
    public List<Team> getAllTeams() {
        return teamService.getAllTeams();
    }

    @GetMapping("/{id}")
    public ResponseEntity<?> getTeamById(@PathVariable Integer id) {
        Team team = teamService.getTeamById(id);
        if (team == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body("No existe un equipo con ese id.");
        }
        return ResponseEntity.ok(team);
    }

    @PutMapping("/{id}")
    public ResponseEntity<String> updateTeam(@PathVariable Integer id, @RequestBody Team team, HttpSession session) {
        if (session.getAttribute("admin") == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("Solo el administrador puede hacer esto.");
        }
        String result = teamService.updateTeam(id, team.getName());
        if (result.equals("OK")) {
            return ResponseEntity.ok("Nombre actualizado correctamente.");
        }
        return ResponseEntity.badRequest().body(result);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<String> deleteTeam(@PathVariable Integer id, HttpSession session) {
        if (session.getAttribute("admin") == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("Solo el administrador puede hacer esto.");
        }
        String result = teamService.deleteTeam(id);
        if (result.equals("OK")) {
            return ResponseEntity.ok("Equipo eliminado correctamente.");
        }
        return ResponseEntity.badRequest().body(result);
    }
}