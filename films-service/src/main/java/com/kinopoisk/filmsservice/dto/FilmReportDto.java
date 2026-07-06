package com.kinopoisk.filmsservice.dto;

import com.fasterxml.jackson.dataformat.xml.annotation.JacksonXmlProperty;
import com.fasterxml.jackson.dataformat.xml.annotation.JacksonXmlRootElement;
import com.opencsv.bean.CsvBindByName;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

/**
 * DTO для генерации отчётов (CSV/XML) по фильмам.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@JacksonXmlRootElement(localName = "film")
public class FilmReportDto {

    @CsvBindByName(column = "id")
    @JacksonXmlProperty(localName = "id")
    private Long id;

    @CsvBindByName(column = "filmId")
    @JacksonXmlProperty(localName = "filmId")
    private Long filmId;

    @CsvBindByName(column = "filmName")
    @JacksonXmlProperty(localName = "filmName")
    private String filmName;

    @CsvBindByName(column = "year")
    @JacksonXmlProperty(localName = "year")
    private Integer year;

    @CsvBindByName(column = "rating")
    @JacksonXmlProperty(localName = "rating")
    private BigDecimal rating;

    @CsvBindByName(column = "description")
    @JacksonXmlProperty(localName = "description")
    private String description;
}
