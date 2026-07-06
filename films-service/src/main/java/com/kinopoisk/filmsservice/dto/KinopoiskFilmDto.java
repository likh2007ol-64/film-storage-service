package com.kinopoisk.filmsservice.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * DTO одного фильма из ответа Kinopoisk API (GET /api/v2.2/films).
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@JsonIgnoreProperties(ignoreUnknown = true)
public class KinopoiskFilmDto {

    @JsonProperty("filmId")
    private Long filmId;

    @JsonProperty("nameRu")
    private String nameRu;

    @JsonProperty("year")
    private Integer year;

    @JsonProperty("rating")
    private Double rating;

    @JsonProperty("description")
    private String description;
}
