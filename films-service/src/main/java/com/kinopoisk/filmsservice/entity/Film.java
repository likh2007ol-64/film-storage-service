package com.kinopoisk.filmsservice.entity;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

/**
 * JPA-сущность, отображающая таблицу films.
 */
@Entity
@Table(name = "films")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Film {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private Long filmId;

    private String filmName;

    private Integer year;

    // BigDecimal, чтобы точно соответствовать колонке DECIMAL(3,1) в БД
    // (Hibernate маппит Double на float8, что не совпадает с numeric при schema-validate).
    private BigDecimal rating;

    private String description;
}
