package com.f7league.f7league_api.repository;

import com.f7league.f7league_api.model.Match;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface MatchRepository extends JpaRepository<Match, Integer> {

    List<Match> findAllByOrderByRoundAscMatchTimeAsc();
}
