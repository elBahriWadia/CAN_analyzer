package com.cananalyzer.can_analyzer.config;

import com.cananalyzer.can_analyzer.dto.SpectatorDTO;
import org.springframework.batch.core.configuration.annotation.StepScope;
import org.springframework.batch.item.json.JacksonJsonObjectReader;
import org.springframework.batch.item.json.JsonItemReader;
import org.springframework.batch.item.json.builder.JsonItemReaderBuilder;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.io.FileSystemResource;

@Configuration
public class JsonReaderConfig {

    @Bean
    @StepScope
    public JsonItemReader<SpectatorDTO> jsonSpectatorReader(
            @Value("#{jobParameters['inputJsonFile']}") String inputFile) {

        return new JsonItemReaderBuilder<SpectatorDTO>()
                .name("jsonSpectatorReader")
                .resource(new FileSystemResource(inputFile))
                .jsonObjectReader(new JacksonJsonObjectReader<>(SpectatorDTO.class))
                .build();
    }
}
