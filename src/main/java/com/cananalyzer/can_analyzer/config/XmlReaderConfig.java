package com.cananalyzer.can_analyzer.config;

import com.cananalyzer.can_analyzer.dto.SeatLocationDTO;
import com.cananalyzer.can_analyzer.dto.SpectatorDTO;
import org.springframework.batch.core.configuration.annotation.StepScope;
import org.springframework.batch.item.xml.StaxEventItemReader;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.io.FileSystemResource;
import org.springframework.oxm.jaxb.Jaxb2Marshaller;

@Configuration
public class XmlReaderConfig {

    @Bean
    @StepScope
    public StaxEventItemReader<SpectatorDTO> xmlSpectatorReader(
            @Value("#{jobParameters['inputXmlFile']}") String inputFile) {

        StaxEventItemReader<SpectatorDTO> reader = new StaxEventItemReader<>();
        reader.setResource(new FileSystemResource(inputFile));
        reader.setFragmentRootElementName("spectatorEntry");
        reader.setUnmarshaller(jaxbMarshaller());

        return reader;
    }

    @Bean
    public Jaxb2Marshaller jaxbMarshaller() {
        Jaxb2Marshaller marshaller = new Jaxb2Marshaller();
        marshaller.setClassesToBeBound(SpectatorDTO.class, SeatLocationDTO.class);
        return marshaller;
    }
}
