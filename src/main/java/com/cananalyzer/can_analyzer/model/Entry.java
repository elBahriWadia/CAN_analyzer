package com.cananalyzer.can_analyzer.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDateTime;

@Entity
@Table(name = "entries",
        indexes = {
                @Index(name = "idx_match", columnList = "match_id"),
                @Index(name = "idx_spectator", columnList = "spectator_id"),
                @Index(name = "idx_entry_time", columnList = "entry_time"),
                @Index(name = "idx_gate", columnList = "gate"),
                @Index(name = "idx_ticket_type", columnList = "ticket_type")
        })
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Entry {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "spectator_id", nullable = false)
    private Spectator spectator;

    @Column(name = "match_id", nullable = false, length = 50)
    private String matchId;

    @Column(name = "entry_time", nullable = false)
    private LocalDateTime entryTime;

    @Column(length = 50)
    private String gate;

    @Column(name = "ticket_number", unique = true, length = 100)
    private String ticketNumber;

    @Column(name = "ticket_type", length = 50)
    private String ticketType;

    // Seat location decomposition
    @Column(length = 50)
    private String tribune;

    @Column(length = 10)
    private String bloc;

    private Integer rang;

    private Integer siege;

    @CreationTimestamp
    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;
}
