package com.cananalyzer.can_analyzer.repository;

import com.cananalyzer.can_analyzer.model.Spectator;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface SpectatorRepository extends JpaRepository<Spectator, String> {

    @Query("SELECT s.nationality, COUNT(s) FROM Spectator s GROUP BY s.nationality")
    List<Object[]> countByNationalityGrouped();

    @Query("SELECT s FROM Spectator s ORDER BY s.totalMatches DESC LIMIT 10")
    List<Spectator> findTop10ByOrderByTotalMatchesDesc();

    @Query("SELECT s.behaviorCategory, COUNT(s) FROM Spectator s GROUP BY s.behaviorCategory")
    List<Object[]> countByBehaviorCategoryGrouped();
}
