package com.kinopoisk.filmsservice.specification;

import com.kinopoisk.filmsservice.entity.Film;
import org.springframework.data.jpa.domain.Specification;

import java.math.BigDecimal;

/**
 * Построение динамических предикатов для поиска фильмов.
 */
public class FilmSpecification {

    private FilmSpecification() {
    }

    public static Specification<Film> hasFilmName(String filmName) {
        return (root, query, cb) -> cb.like(cb.lower(root.get("filmName")), "%" + filmName.toLowerCase() + "%");
    }

    public static Specification<Film> hasYear(Integer year) {
        return (root, query, cb) -> cb.equal(root.get("year"), year);
    }

    public static Specification<Film> hasRatingGreaterThanOrEqual(Double ratingFrom) {
        return (root, query, cb) -> cb.greaterThanOrEqualTo(root.get("rating"), BigDecimal.valueOf(ratingFrom));
    }

    public static Specification<Film> hasRatingLessThanOrEqual(Double ratingTo) {
        return (root, query, cb) -> cb.lessThanOrEqualTo(root.get("rating"), BigDecimal.valueOf(ratingTo));
    }

    /**
     * Комбинирует переданные (непустые) фильтры в единую спецификацию.
     */
    public static Specification<Film> buildSpecification(String filmName, Integer year,
                                                           Double ratingFrom, Double ratingTo) {
        Specification<Film> spec = Specification.where(null);

        if (filmName != null && !filmName.isBlank()) {
            spec = spec.and(hasFilmName(filmName));
        }
        if (year != null) {
            spec = spec.and(hasYear(year));
        }
        if (ratingFrom != null) {
            spec = spec.and(hasRatingGreaterThanOrEqual(ratingFrom));
        }
        if (ratingTo != null) {
            spec = spec.and(hasRatingLessThanOrEqual(ratingTo));
        }

        return spec;
    }
}
