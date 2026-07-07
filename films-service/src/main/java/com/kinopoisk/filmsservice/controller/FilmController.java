package com.kinopoisk.filmsservice.controller;

import com.kinopoisk.filmsservice.dto.KinopoiskFilmDto;
import com.kinopoisk.filmsservice.entity.Film;
import com.kinopoisk.filmsservice.repository.FilmRepository;
import com.kinopoisk.filmsservice.service.FilmService;
import com.kinopoisk.filmsservice.service.KinopoiskService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

/**
 * Контроллер для синхронизации фильмов с Kinopoisk API и поиска фильмов в БД.
 */
@Slf4j
@RestController
public class FilmController {

    private final KinopoiskService kinopoiskService;
    private final FilmRepository filmRepository;
    private final FilmService filmService;

    public FilmController(KinopoiskService kinopoiskService, FilmRepository filmRepository, FilmService filmService) {
        this.kinopoiskService = kinopoiskService;
        this.filmRepository = filmRepository;
        this.filmService = filmService;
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

                String filmName = dto.getEffectiveName();
                if (filmName == null) {
                    log.warn("Пропущен фильм filmId={} — отсутствует название (nameRu/nameEn/nameOriginal)", dto.getFilmId());
                    continue;
                }

                boolean exists = filmRepository.findByFilmId(dto.getFilmId()).isPresent();
                if (exists) {
                    log.info("Фильм с filmId={} уже существует, пропускаем", dto.getFilmId());
                    continue;
                }

                Film film = Film.builder()
                        .filmId(dto.getFilmId())
                        .filmName(filmName)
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

    /**
     * Поиск фильмов в БД с динамической фильтрацией, пагинацией и сортировкой.
     *
     * @param filmName  частичное совпадение по названию (опционально)
     * @param year      точное совпадение по году (опционально)
     * @param ratingFrom рейтинг от (опционально)
     * @param ratingTo   рейтинг до (опционально)
     * @param page      номер страницы, начиная с 0
     * @param size      размер страницы
     * @param sortBy    поле сортировки (id, filmId, filmName, year, rating)
     * @param sortDir   направление сортировки (asc/desc)
     */
    @GetMapping("/api/films")
    public ResponseEntity<?> searchFilms(@RequestParam(required = false) String filmName,
                                          @RequestParam(required = false) Integer year,
                                          @RequestParam(required = false) Double ratingFrom,
                                          @RequestParam(required = false) Double ratingTo,
                                          @RequestParam(defaultValue = "0") int page,
                                          @RequestParam(defaultValue = "10") int size,
                                          @RequestParam(defaultValue = "id") String sortBy,
                                          @RequestParam(defaultValue = "asc") String sortDir) {
        log.info("GET /api/films filmName={}, year={}, ratingFrom={}, ratingTo={}, page={}, size={}, sortBy={}, sortDir={}",
                filmName, year, ratingFrom, ratingTo, page, size, sortBy, sortDir);

        if (!filmService.isValidSortField(sortBy)) {
            log.warn("Недопустимое поле сортировки: {}", sortBy);
            return ResponseEntity.badRequest()
                    .body("Недопустимое поле сортировки: " + sortBy + ". Допустимые значения: id, filmId, filmName, year, rating");
        }

        if (!"asc".equalsIgnoreCase(sortDir) && !"desc".equalsIgnoreCase(sortDir)) {
            log.warn("Недопустимое направление сортировки: {}", sortDir);
            return ResponseEntity.badRequest()
                    .body("Недопустимое направление сортировки: " + sortDir + ". Допустимые значения: asc, desc");
        }

        if (ratingFrom != null && ratingTo != null && ratingFrom > ratingTo) {
            log.warn("ratingFrom ({}) больше ratingTo ({})", ratingFrom, ratingTo);
            return ResponseEntity.badRequest()
                    .body("ratingFrom не может быть больше ratingTo");
        }

        try {
            Page<Film> result = filmService.searchFilms(filmName, year, ratingFrom, ratingTo, page, size, sortBy, sortDir);
            return ResponseEntity.ok(result);
        } catch (Exception ex) {
            log.error("Ошибка при поиске фильмов", ex);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("Не удалось выполнить поиск фильмов: " + ex.getMessage());
        }
    }
}
