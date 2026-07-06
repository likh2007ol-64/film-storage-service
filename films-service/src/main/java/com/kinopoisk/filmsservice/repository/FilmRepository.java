package com.kinopoisk.filmsservice.repository;

import com.kinopoisk.filmsservice.entity.Film;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

import java.util.Optional;

public interface FilmRepository extends JpaRepository<Film, Long>, JpaSpecificationExecutor<Film> {

    Optional<Film> findByFilmId(Long filmId);
}
