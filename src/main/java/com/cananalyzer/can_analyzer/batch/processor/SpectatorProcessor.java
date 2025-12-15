package com.cananalyzer.can_analyzer.batch.processor;

import com.cananalyzer.can_analyzer.dto.SpectatorDTO;
import com.cananalyzer.can_analyzer.model.Entry;
import com.cananalyzer.can_analyzer.model.Spectator;
import com.cananalyzer.can_analyzer.repository.EntryRepository;
import com.cananalyzer.can_analyzer.repository.SpectatorRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.batch.item.ItemProcessor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

@Component
@Slf4j
public class SpectatorProcessor implements ItemProcessor<SpectatorDTO, Entry> {

    @Autowired
    private SpectatorRepository spectatorRepository;

    @Autowired
    private EntryRepository entryRepository;

    @Override
    public Entry process(SpectatorDTO dto) throws Exception {

        // 1. VALIDATION
        if (!isValid(dto)) {
            log.warn("Invalid entry data: {}", dto);
            return null; // Skip invalid entries
        }

        // Check for duplicate ticket number
        if (entryRepository.existsByTicketNumber(dto.getTicketNumber())) {
            log.warn("Duplicate ticket number: {}", dto.getTicketNumber());
            return null; // Skip duplicates
        }

        // 2. FIND OR CREATE SPECTATOR
        Spectator spectator = spectatorRepository
                .findById(dto.getSpectatorId())
                .orElseGet(() -> createNewSpectator(dto));

        // 3. CREATE ENTRY
        Entry entry = new Entry();
        entry.setSpectator(spectator);
        entry.setMatchId(dto.getMatchId());
        entry.setEntryTime(dto.getEntryTime());
        entry.setGate(dto.getGate());
        entry.setTicketNumber(dto.getTicketNumber());
        entry.setTicketType(dto.getTicketType());

        // 4. DECOMPOSE SEAT LOCATION
        if (dto.getSeatLocation() != null) {
            entry.setTribune(dto.getSeatLocation().getTribune());
            entry.setBloc(dto.getSeatLocation().getBloc());
            entry.setRang(dto.getSeatLocation().getRang());
            entry.setSiege(dto.getSeatLocation().getSiege());
        }

        // 5. UPDATE SPECTATOR MATCH COUNT
        spectator.setTotalMatches(spectator.getTotalMatches() + 1);

        // 6. BEHAVIORAL CLASSIFICATION
        spectator.setBehaviorCategory(classifyBehavior(spectator.getTotalMatches()));

        log.debug("Processed entry for spectator: {} - Total matches: {}",
                spectator.getSpectatorId(), spectator.getTotalMatches());

        return entry;
    }

    /**
     * Validates the DTO fields
     */
    private boolean isValid(SpectatorDTO dto) {
        // Check required fields
        if (dto.getSpectatorId() == null || dto.getSpectatorId().trim().isEmpty()) {
            log.error("Spectator ID is null or empty");
            return false;
        }

        if (dto.getMatchId() == null || dto.getMatchId().trim().isEmpty()) {
            log.error("Match ID is null or empty");
            return false;
        }

        if (dto.getTicketNumber() == null || dto.getTicketNumber().trim().isEmpty()) {
            log.error("Ticket number is null or empty");
            return false;
        }

        // Validate age
        if (dto.getAge() == null || dto.getAge() < 0 || dto.getAge() > 120) {
            log.error("Invalid age: {}", dto.getAge());
            return false;
        }

        // Validate entry time
        if (dto.getEntryTime() == null) {
            log.error("Entry time is null");
            return false;
        }

        // Validate nationality
        if (dto.getNationality() == null || dto.getNationality().trim().isEmpty()) {
            log.error("Nationality is null or empty");
            return false;
        }

        return true;
    }

    /**
     * Creates a new spectator from DTO
     */
    private Spectator createNewSpectator(SpectatorDTO dto) {
        Spectator spectator = new Spectator();
        spectator.setSpectatorId(dto.getSpectatorId());
        spectator.setAge(dto.getAge());
        spectator.setNationality(dto.getNationality());
        spectator.setTotalMatches(0);

        log.info("Creating new spectator: {}", dto.getSpectatorId());

        return spectator;
    }

    /**
     * Classifies spectator behavior based on match count
     *
     * Rules:
     * - 1 match: "First Visit"
     * - 2-3 matches: "Occasional Spectator"
     * - 4-6 matches: "Regular Spectator"
     * - >6 matches: "Super Fan"
     */
    private String classifyBehavior(int totalMatches) {
        if (totalMatches == 1) {
            return "First Visit";
        } else if (totalMatches >= 2 && totalMatches <= 3) {
            return "Occasional Spectator";
        } else if (totalMatches >= 4 && totalMatches <= 6) {
            return "Regular Spectator";
        } else {
            return "Super Fan";
        }
    }
}
