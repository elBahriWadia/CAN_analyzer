package com.cananalyzer.can_analyzer.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.xml.bind.annotation.XmlAccessType;
import jakarta.xml.bind.annotation.XmlAccessorType;
import jakarta.xml.bind.annotation.XmlElement;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@XmlAccessorType(XmlAccessType.FIELD)
public class SeatLocationDTO {

    @JsonProperty("tribune")
    @XmlElement(name = "tribune")
    private String tribune;

    @JsonProperty("bloc")
    @XmlElement(name = "bloc")
    private String bloc;

    @JsonProperty("rang")
    @XmlElement(name = "rang")
    private Integer rang;

    @JsonProperty("siege")
    @XmlElement(name = "siege")
    private Integer siege;
}
