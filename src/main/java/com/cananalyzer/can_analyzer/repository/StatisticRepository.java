package com.cananalyzer.can_analyzer.repository;

import com.cananalyzer.can_analyzer.model.Statistic;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface StatisticRepository extends JpaRepository<Statistic, Long> {

    List<Statistic> findByStatType(String statType);

    Optional<Statistic> findByStatTypeAndStatKey(String statType, String statKey);

    void deleteByStatType(String statType);
}
