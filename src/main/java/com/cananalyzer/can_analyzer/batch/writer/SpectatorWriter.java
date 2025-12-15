package com.cananalyzer.can_analyzer.batch.writer;

import com.cananalyzer.can_analyzer.model.Entry;
import com.cananalyzer.can_analyzer.model.Spectator;
import com.cananalyzer.can_analyzer.repository.EntryRepository;
import com.cananalyzer.can_analyzer.repository.SpectatorRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.batch.item.Chunk;
import org.springframework.batch.item.ItemWriter;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Component
@Slf4j
public class SpectatorWriter implements ItemWriter<Entry> {

    @Autowired
    private SpectatorRepository spectatorRepository;

    @Autowired
    private EntryRepository entryRepository;

    @Override
    public void write(Chunk<? extends Entry> chunk) throws Exception {
        List<? extends Entry> entries = chunk.getItems();

        log.info("Writing {} entries to database", entries.size());

        // 1. Extract unique spectators from entries
        Set<Spectator> spectators = entries.stream()
                .map(Entry::getSpectator)
                .collect(Collectors.toSet());

        // 2. Save spectators first (to maintain referential integrity)
        spectatorRepository.saveAll(spectators);
        log.debug("Saved {} spectators", spectators.size());

        // 3. Save entries
        entryRepository.saveAll(entries);
        log.debug("Saved {} entries", entries.size());
    }
}

