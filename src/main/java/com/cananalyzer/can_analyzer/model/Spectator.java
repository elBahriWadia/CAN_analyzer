package com.cananalyzer.can_analyzer.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "spectators",
        indexes = {
                @Index(name = "idx_nationality", columnList = "nationality"),
                @Index(name = "idx_behavior", columnList = "behavior_category")
        })
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Spectator {

    @Id
    @Column(name = "spectator_id", length = 50)
    private String spectatorId;

    @Column(nullable = false)
    private Integer age;

    @Column(nullable = false, length = 100)
    private String nationality;

    @Column(name = "total_matches")
    private Integer totalMatches = 0;

    @Column(name = "behavior_category", length = 50)
    private String behaviorCategory;

    @CreationTimestamp
    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    @OneToMany(mappedBy = "spectator", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<Entry> entries = new ArrayList<>();

    // Helper method to add entry and update total matches
    public void addEntry(Entry entry) {
        entries.add(entry);
        entry.setSpectator(this);
        this.totalMatches = entries.size();
    }
}