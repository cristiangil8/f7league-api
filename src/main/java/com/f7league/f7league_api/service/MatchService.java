package com.f7league.f7league_api.service;

import com.f7league.f7league_api.model.Match;
import com.f7league.f7league_api.model.Team;
import com.f7league.f7league_api.repository.MatchRepository;
import com.f7league.f7league_api.repository.TeamRepository;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;
import org.springframework.stereotype.Service;

@Service
public class MatchService {

    private final MatchRepository matchRepository;
    private final TeamRepository teamRepository;

    public MatchService(MatchRepository matchRepository, TeamRepository teamRepository) {
        this.matchRepository = matchRepository;
        this.teamRepository = teamRepository;
    }

    public String closeRegistration(LocalDate firstSunday) {
        if (matchRepository.count() > 0) {
            return "Las inscripciones ya están cerradas: el calendario ya fue generado.";
        }
        long total = teamRepository.count();
        if (total < 10) {
            return "Faltan equipos: hay " + total + " y el mínimo es 10.";
        }
        if (total > 16) {
            return "Hay " + total + " equipos y el máximo es 16.";
        }
        if (firstSunday == null) {
            return "Escribe la fecha del primer domingo.";
        }
        if (firstSunday.getDayOfWeek() != DayOfWeek.SUNDAY) {
            return "La fecha elegida no es domingo.";
        }
        if (firstSunday.isBefore(LocalDate.now())) {
            return "Esa fecha ya pasó. Elige un domingo próximo.";
        }
        List<Team> teams = teamRepository.findAll();
        List<Match> matches = generateSchedule(teams, firstSunday);
        matchRepository.saveAll(matches);
        return "OK";
    }

    public long countMatches() {
        return matchRepository.count();
    }

    public List<Match> getSchedule() {
        return matchRepository.findAllByOrderByRoundAscMatchTimeAsc();
    }

    private List<Match> generateSchedule(List<Team> teams, LocalDate firstSunday) {
        List<Team> list = new ArrayList<>(teams);
        if (list.size() % 2 == 1) {
            list.add(null);
        }
        int n = list.size();
        List<Match> matches = new ArrayList<>();

        for (int round = 1; round <= n - 1; round++) {
            LocalDate date = firstSunday.plusWeeks(round - 1);
            int slot = 0;

            for (int i = 0; i < n / 2; i++) {
                Team team1 = list.get(i);
                Team team2 = list.get(n - 1 - i);

                if (team1 != null && team2 != null) {
                    LocalTime time = LocalTime.of(8 + slot, 0);
                    matches.add(new Match(round, date, time, team1, team2));
                    slot++;
                }
            }

            Team last = list.remove(n - 1);
            list.add(1, last);
        }
        return matches;
    }
}
