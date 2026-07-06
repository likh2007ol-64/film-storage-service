package com.kinopoisk.filmsservice.controller;

import com.kinopoisk.filmsservice.dto.KinopoiskFilmDto;
import com.kinopoisk.filmsservice.entity.Film;
import com.kinopoisk.filmsservice.repository.FilmRepository;
import com.kinopoisk.filmsservice.service.KinopoiskService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

/**
 * Контроллер для синхронизации фильмов с Kinopoisk API.
 */
@Slf4j
@RestController
public class FilmController {

    private final KinopoiskService kinopoiskService;
    private final FilmRepository filmRepository;

    public FilmController(KinopoiskService kinopoiskService, FilmRepository filmRepository) {
        this.kinopoiskService = kinopoiskService;
        this.filmRepository = filmRepository;
    }

    /**
     * Забирает фильмы из Kinopoisk API и сохраняет новые (по filmId) в БД.
     *
     * @param page  номер страницы (по умолчанию 1)
     * @param limit количество фильмов на странице (по умолчанию 10)
     * @return список сохранённых (вновь добавленных) фильмов
     */
    @PostMapping("/api/v2/films")
    public ResponseEntity<?> syncFilms(@RequestParam(defaultValue = "1") int page,
                                        @RequestParam(defaultValue = "10") int limit) {
        try {
            List<KinopoiskFilmDto> fetchedFilms = kinopoiskService.fetchFilms(page, limit);

            if (fetchedFilms.isEmpty()) {
                log.warn("Kinopoisk API не вернул фильмов для page={}, limit={}", page, limit);
            }

            List<Film> savedFilms = new ArrayList<>();
            for (KinopoiskFilmDto dto : fetchedFilms) {
                if (dto.getFilmId() == null) {
                    log.warn("Пропущен фильм без filmId: {}", dto);
                    continue;
                }

                boolean exists = filmRepository.findByFilmId(dto.getFilmId()).isPresent();
                if (exists) {
                    log.info("Фильм с filmId={} уже существует, пропускаем", dto.getFilmId());
                    continue;
                }

                Film film = Film.builder()
                        .filmId(dto.getFilmId())
                        .filmName(dto.getNameRu())
                        .year(dto.getYear())
                        .rating(dto.getRating() != null ? BigDecimal.valueOf(dto.getRating()) : null)
                        .description(dto.getDescription())
                        .build();

                savedFilms.add(filmRepository.save(film));
            }

            log.info("Сохранено новых фильмов: {}", savedFilms.size());
            return ResponseEntity.ok(savedFilms);
        } catch (Exception ex) {
            log.error("Ошибка при синхронизации фильмов с Kinopoisk API", ex);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("Не удалось синхронизировать фильмы: " + ex.getMessage());
        }
    }
}
