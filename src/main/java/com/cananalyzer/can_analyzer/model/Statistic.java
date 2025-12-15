package com.cananalyzer.can_analyzer.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDateTime;

@Entity
@Table(name = "statistics",
        uniqueConstraints = {
                @UniqueConstraint(name = "unique_stat", columnNames = {"stat_type", "stat_key"})
        },
        indexes = {
                @Index(name = "idx_stat_type", columnList = "stat_type")
        })
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Statistic {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "stat_type", nullable = false, length = 50)
    private String statType;

    @Column(name = "stat_key", nullable = false, length = 100)
    private String statKey;

    @Column(name = "stat_value", nullable = false)
    private Integer statValue;

    @CreationTimestamp
    @Column(name = "calculated_at")
    private LocalDateTime calculatedAt;

    public Statistic(String statType, String statKey, Integer statValue) {
        this.statType = statType;
        this.statKey = statKey;
        this.statValue = statValue;
    }
}

