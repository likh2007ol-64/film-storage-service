package com.kinopoisk.filmsservice.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * DTO ответа Kinopoisk API: GET /api/v2.2/films?page={page}&limit={limit}
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@JsonIgnoreProperties(ignoreUnknown = true)
public class KinopoiskResponse {

    private List<KinopoiskFilmDto> items;
}
