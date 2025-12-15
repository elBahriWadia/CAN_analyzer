package com.cananalyzer.can_analyzer.batch.tasklet;

import com.cananalyzer.can_analyzer.model.Statistic;
import com.cananalyzer.can_analyzer.repository.EntryRepository;
import com.cananalyzer.can_analyzer.repository.SpectatorRepository;
import com.cananalyzer.can_analyzer.repository.StatisticRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.batch.core.StepContribution;
import org.springframework.batch.core.scope.context.ChunkContext;
import org.springframework.batch.core.step.tasklet.Tasklet;
import org.springframework.batch.repeat.RepeatStatus;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Component
@Slf4j
public class StatisticsTasklet implements Tasklet {
    @Autowired
    private SpectatorRepository spectatorRepository;

    @Autowired
    private EntryRepository entryRepository;

    @Autowired
    private StatisticRepository statisticRepository;

    @Override
    @Transactional
    public RepeatStatus execute(StepContribution contribution, ChunkContext chunkContext) throws Exception {

        log.info("Starting statistics calculation...");

        // Clear old statistics
        statisticRepository.deleteAll();

        // 1. Calculate nationality distribution
        calculateNationalityStats();

        // 2. Calculate ticket type distribution
        calculateTicketTypeStats();

        // 3. Calculate gate occupancy rate
        calculateGateOccupancyStats();

        // 4. Calculate behavior category distribution
        calculateBehaviorCategoryStats();

        // 5. Calculate tribune/bloc attendance
        calculateTribuneStats();

        // 6. Calculate match attendance evolution
        calculateMatchAttendanceStats();

        log.info("Statistics calculation completed!");

        return RepeatStatus.FINISHED;
    }

    /**
     * Distribution by nationality
     */
    private void calculateNationalityStats() {
        List<Object[]> results = spectatorRepository.countByNationalityGrouped();

        for (Object[] result : results) {
            String nationality = (String) result[0];
            Long count = (Long) result[1];

            Statistic stat = new Statistic("nationality", nationality, count.intValue());
            statisticRepository.save(stat);
        }

        log.info("Calculated nationality statistics: {} nationalities", results.size());
    }

    /**
     * Distribution by ticket type
     */
    private void calculateTicketTypeStats() {
        List<Object[]> results = entryRepository.countByTicketTypeGrouped();

        for (Object[] result : results) {
            String ticketType = (String) result[0];
            Long count = (Long) result[1];

            Statistic stat = new Statistic("ticket_type", ticketType, count.intValue());
            statisticRepository.save(stat);
        }

        log.info("Calculated ticket type statistics: {} types", results.size());
    }

    /**
     * Gate occupancy rate
     */
    private void calculateGateOccupancyStats() {
        List<Object[]> results = entryRepository.countByGateGrouped();

        for (Object[] result : results) {
            String gate = (String) result[0];
            Long count = (Long) result[1];

            Statistic stat = new Statistic("gate_occupancy", gate, count.intValue());
            statisticRepository.save(stat);
        }

        log.info("Calculated gate occupancy statistics: {} gates", results.size());
    }

    /**
     * Behavior category distribution
     */
    private void calculateBehaviorCategoryStats() {
        List<Object[]> results = spectatorRepository.countByBehaviorCategoryGrouped();

        for (Object[] result : results) {
            String category = (String) result[0];
            Long count = (Long) result[1];

            Statistic stat = new Statistic("behavior_category", category, count.intValue());
            statisticRepository.save(stat);
        }

        log.info("Calculated behavior category statistics: {} categories", results.size());
    }

    /**
     * Tribune and bloc attendance
     */
    private void calculateTribuneStats() {
        List<Object[]> results = entryRepository.countByTribuneAndBlocGrouped();

        for (Object[] result : results) {
            String tribune = (String) result[0];
            String bloc = (String) result[1];
            Long count = (Long) result[2];

            String key = tribune + "-" + bloc;
            Statistic stat = new Statistic("tribune_bloc", key, count.intValue());
            statisticRepository.save(stat);
        }

        log.info("Calculated tribune/bloc statistics: {} locations", results.size());
    }

    /**
     * Match attendance evolution
     */
    private void calculateMatchAttendanceStats() {
        List<Object[]> results = entryRepository.countByMatchGrouped();

        for (Object[] result : results) {
            String matchId = (String) result[0];
            Long count = (Long) result[1];

            Statistic stat = new Statistic("match_attendance", matchId, count.intValue());
            statisticRepository.save(stat);
        }

        log.info("Calculated match attendance statistics: {} matches", results.size());
    }
}
