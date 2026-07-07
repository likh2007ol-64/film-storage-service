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

    @JsonProperty("kinopoiskId")
    private Long filmId;

    @JsonProperty("nameRu")
    private String nameRu;

    @JsonProperty("nameEn")
    private String nameEn;

    @JsonProperty("nameOriginal")
    private String nameOriginal;

    @JsonProperty("year")
    private Integer year;

    @JsonProperty("ratingKinopoisk")
    private Double rating;

    @JsonProperty("description")
    private String description;

    public String getEffectiveName() {
        if (nameRu != null && !nameRu.isBlank()) return nameRu;
        if (nameEn != null && !nameEn.isBlank()) return nameEn;
        if (nameOriginal != null && !nameOriginal.isBlank()) return nameOriginal;
        return null;
    }
}
