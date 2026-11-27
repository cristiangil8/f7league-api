package com.f7league.f7league_api.service;

import com.f7league.f7league_api.model.Team;
import com.f7league.f7league_api.repository.MatchRepository;
import com.f7league.f7league_api.repository.TeamRepository;
import java.util.List;
import org.springframework.stereotype.Service;

@Service
public class TeamService {

    private final TeamRepository teamRepository;
    private final MatchRepository matchRepository;

    public TeamService(TeamRepository teamRepository, MatchRepository matchRepository) {
        this.teamRepository = teamRepository;
        this.matchRepository = matchRepository;
    }

    private boolean isRegistrationClosed() {
        return matchRepository.count() > 0;
    }

    public String addTeam(String name) {
        if (isRegistrationClosed()) {
            return "Las inscripciones están cerradas: ya no se pueden inscribir, editar ni eliminar equipos.";
        }
        if (name == null || name.trim().equals("")) {
            return "Escribe el nombre del equipo.";
        }
        name = name.trim();
        if (name.length() > 50) {
            return "El nombre no puede tener más de 50 caracteres.";
        }
        if (teamRepository.count() >= 16) {
            return "La liga ya tiene el máximo de 16 equipos.";
        }
        if (teamRepository.existsByName(name)) {
            return "Ese nombre ya está inscrito.";
        }
        Team team = new Team();
        team.setName(name);
        teamRepository.save(team);
        return "OK";
    }

    public List<Team> getAllTeams() {
        return teamRepository.findAll();
    }

    public Team getTeamById(Integer id) {
        return teamRepository.findById(id).orElse(null);
    }

    public String updateTeam(Integer id, String name) {
        if (isRegistrationClosed()) {
            return "Las inscripciones están cerradas: ya no se pueden inscribir, editar ni eliminar equipos.";
        }
        Team team = teamRepository.findById(id).orElse(null);
        if (team == null) {
            return "No existe un equipo con ese id.";
        }
        if (name == null || name.trim().equals("")) {
            return "El nombre no puede estar vacío.";
        }
        name = name.trim();
        if (name.length() > 50) {
            return "El nombre no puede tener más de 50 caracteres.";
        }
        if (teamRepository.existsByNameAndIdNot(name, id)) {
            return "Ese nombre ya lo tiene otro equipo.";
        }
        team.setName(name);
        teamRepository.save(team);
        return "OK";
    }

    public String deleteTeam(Integer id) {
        if (isRegistrationClosed()) {
            return "Las inscripciones están cerradas: ya no se pueden inscribir, editar ni eliminar equipos.";
        }
        if (!teamRepository.existsById(id)) {
            return "No existe un equipo con ese id.";
        }
        teamRepository.deleteById(id);
        return "OK";
    }
}