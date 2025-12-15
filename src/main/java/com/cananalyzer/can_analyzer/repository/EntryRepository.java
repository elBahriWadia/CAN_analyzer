package com.cananalyzer.can_analyzer.repository;

import com.cananalyzer.can_analyzer.model.Entry;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface EntryRepository extends JpaRepository<Entry, Long> {

    @Query("SELECT e.ticketType, COUNT(e) FROM Entry e GROUP BY e.ticketType")
    List<Object[]> countByTicketTypeGrouped();

    @Query("SELECT e.gate, COUNT(e) FROM Entry e GROUP BY e.gate")
    List<Object[]> countByGateGrouped();

    @Query("SELECT e.tribune, e.bloc, COUNT(e) FROM Entry e GROUP BY e.tribune, e.bloc")
    List<Object[]> countByTribuneAndBlocGrouped();

    @Query("SELECT e.matchId, COUNT(e) FROM Entry e GROUP BY e.matchId ORDER BY e.matchId")
    List<Object[]> countByMatchGrouped();

    boolean existsByTicketNumber(String ticketNumber);
}
