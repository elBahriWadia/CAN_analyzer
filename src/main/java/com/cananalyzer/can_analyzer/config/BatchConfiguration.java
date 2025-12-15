package com.cananalyzer.can_analyzer.config;

import com.cananalyzer.can_analyzer.batch.processor.SpectatorProcessor;
import com.cananalyzer.can_analyzer.batch.writer.SpectatorWriter;
import com.cananalyzer.can_analyzer.dto.SpectatorDTO;
import com.cananalyzer.can_analyzer.model.Entry;
import com.cananalyzer.can_analyzer.batch.tasklet.StatisticsTasklet;
import org.springframework.batch.core.Job;
import org.springframework.batch.core.Step;
import org.springframework.batch.core.job.builder.JobBuilder;
import org.springframework.batch.core.repository.JobRepository;
import org.springframework.batch.core.step.builder.StepBuilder;
import org.springframework.batch.item.json.JsonItemReader;
import org.springframework.batch.item.xml.StaxEventItemReader;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.transaction.PlatformTransactionManager;

@Configuration
public class BatchConfiguration {

    @Autowired
    private JobRepository jobRepository;

    @Autowired
    private PlatformTransactionManager transactionManager;

    /**
     * Step 1: Process JSON files
     */
    @Bean
    public Step jsonProcessingStep(
            JsonItemReader<SpectatorDTO> jsonSpectatorReader,
            SpectatorProcessor spectatorProcessor,
            SpectatorWriter spectatorWriter) {

        return new StepBuilder("jsonProcessingStep", jobRepository)
                .<SpectatorDTO, Entry>chunk(100, transactionManager)
                .reader(jsonSpectatorReader)
                .processor(spectatorProcessor)
                .writer(spectatorWriter)
                .build();
    }

    /**
     * Step 2: Process XML files
     */
    @Bean
    public Step xmlProcessingStep(
            StaxEventItemReader<SpectatorDTO> xmlSpectatorReader,
            SpectatorProcessor spectatorProcessor,
            SpectatorWriter spectatorWriter) {

        return new StepBuilder("xmlProcessingStep", jobRepository)
                .<SpectatorDTO, Entry>chunk(100, transactionManager)
                .reader(xmlSpectatorReader)
                .processor(spectatorProcessor)
                .writer(spectatorWriter)
                .build();
    }

    /**
     * Step 3: Calculate statistics
     */
    @Bean
    public Step statisticsCalculationStep(StatisticsTasklet statisticsTasklet) {
        return new StepBuilder("statisticsCalculationStep", jobRepository)
                .tasklet(statisticsTasklet, transactionManager)
                .build();
    }

    /**
     * Main Job: Spectator Analysis
     */
    @Bean
    public Job spectatorAnalysisJob(
            Step jsonProcessingStep,
            Step xmlProcessingStep,
            Step statisticsCalculationStep) {

        return new JobBuilder("spectatorAnalysisJob", jobRepository)
                .start(jsonProcessingStep)
                .next(xmlProcessingStep)
                .next(statisticsCalculationStep)
                .build();
    }
}
