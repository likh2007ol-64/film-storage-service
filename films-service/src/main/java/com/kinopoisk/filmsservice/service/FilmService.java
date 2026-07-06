package com.kinopoisk.filmsservice.service;

import com.kinopoisk.filmsservice.entity.Film;
import com.kinopoisk.filmsservice.repository.FilmRepository;
import com.kinopoisk.filmsservice.specification.FilmSpecification;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;

import java.util.Set;

/**
 * Сервис для поиска фильмов в БД с динамической фильтрацией, пагинацией и сортировкой.
 */
@Slf4j
@Service
public class FilmService {

    private static final Set<String> ALLOWED_SORT_FIELDS = Set.of("id", "filmId", "filmName", "year", "rating");

    private final FilmRepository filmRepository;

    public FilmService(FilmRepository filmRepository) {
        this.filmRepository = filmRepository;
    }

    /**
     * Проверяет, что поле сортировки допустимо для сущности Film.
     */
    public boolean isValidSortField(String sortBy) {
        return sortBy == null || sortBy.isBlank() || ALLOWED_SORT_FIELDS.contains(sortBy);
    }

    public Page<Film> searchFilms(String filmName, Integer year, Double ratingFrom, Double ratingTo,
                                   int page, int size, String sortBy, String sortDir) {
        Specification<Film> spec = FilmSpecification.buildSpecification(filmName, year, ratingFrom, ratingTo);

        String effectiveSortBy = (sortBy == null || sortBy.isBlank()) ? "id" : sortBy;
        Sort.Direction direction = "desc".equalsIgnoreCase(sortDir) ? Sort.Direction.DESC : Sort.Direction.ASC;

        Pageable pageable = PageRequest.of(page, size, Sort.by(direction, effectiveSortBy));

        log.info("Поиск фильмов: filmName={}, year={}, ratingFrom={}, ratingTo={}, page={}, size={}, sortBy={}, sortDir={}",
                filmName, year, ratingFrom, ratingTo, page, size, effectiveSortBy, direction);

        Page<Film> result = filmRepository.findAll(spec, pageable);

        log.info("Найдено фильмов: totalElements={}, totalPages={}", result.getTotalElements(), result.getTotalPages());

        return result;
    }
}
