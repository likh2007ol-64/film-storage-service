package com.kinopoisk.filmsservice.service;

import com.fasterxml.jackson.dataformat.xml.XmlMapper;
import com.fasterxml.jackson.dataformat.xml.annotation.JacksonXmlElementWrapper;
import com.fasterxml.jackson.dataformat.xml.annotation.JacksonXmlRootElement;
import com.kinopoisk.filmsservice.dto.FilmReportDto;
import com.kinopoisk.filmsservice.entity.Film;
import com.kinopoisk.filmsservice.repository.FilmRepository;
import com.opencsv.bean.HeaderColumnNameMappingStrategy;
import com.opencsv.bean.StatefulBeanToCsv;
import com.opencsv.bean.StatefulBeanToCsvBuilder;
import com.opencsv.exceptions.CsvDataTypeMismatchException;
import com.opencsv.exceptions.CsvRequiredFieldEmptyException;
import lombok.Data;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.OutputStreamWriter;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.List;

/**
 * Сервис генерации отчётов по фильмам в форматах CSV и XML.
 */
@Slf4j
@Service
public class ReportService {

    private static final List<String> CSV_COLUMN_ORDER = Arrays.asList(
            "ID", "FILMID", "FILMNAME", "YEAR", "RATING", "DESCRIPTION");

    private final FilmRepository filmRepository;
    private final XmlMapper xmlMapper;

    public ReportService(FilmRepository filmRepository) {
        this.filmRepository = filmRepository;
        this.xmlMapper = new XmlMapper();
        this.xmlMapper.enable(com.fasterxml.jackson.databind.SerializationFeature.INDENT_OUTPUT);
    }

    private List<FilmReportDto> loadFilmReportDtos() {
        List<Film> films = filmRepository.findAll();
        List<FilmReportDto> dtos = new ArrayList<>();
        for (Film film : films) {
            dtos.add(new FilmReportDto(
                    film.getId(),
                    film.getFilmId(),
                    film.getFilmName(),
                    film.getYear(),
                    film.getRating(),
                    film.getDescription()
            ));
        }
        return dtos;
    }

    /**
     * Генерирует CSV-отчёт по всем фильмам в БД.
     * Если данных нет, возвращает CSV только с заголовками.
     */
    public byte[] generateCsvReport() throws IOException, CsvRequiredFieldEmptyException, CsvDataTypeMismatchException {
        log.info("Начало генерации CSV-отчёта по фильмам");

        List<FilmReportDto> films = loadFilmReportDtos();

        try (ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
             OutputStreamWriter writer = new OutputStreamWriter(outputStream, StandardCharsets.UTF_8)) {

            HeaderColumnNameMappingStrategy<FilmReportDto> mappingStrategy = new HeaderColumnNameMappingStrategy<>();
            mappingStrategy.setType(FilmReportDto.class);
            mappingStrategy.setColumnOrderOnWrite(Comparator.comparingInt(CSV_COLUMN_ORDER::indexOf));

            StatefulBeanToCsv<FilmReportDto> beanToCsv = new StatefulBeanToCsvBuilder<FilmReportDto>(writer)
                    .withApplyQuotesToAll(false)
                    .withMappingStrategy(mappingStrategy)
                    .build();

            beanToCsv.write(films);
            writer.flush();

            byte[] result = outputStream.toByteArray();
            log.info("CSV-отчёт сгенерирован: {} фильмов, {} байт", films.size(), result.length);
            return result;
        }
    }

    /**
     * Генерирует XML-отчёт по всем фильмам в БД.
     * Если данных нет, возвращает пустой корневой элемент <films/>.
     */
    public byte[] generateXmlReport() throws IOException {
        log.info("Начало генерации XML-отчёта по фильмам");

        List<FilmReportDto> films = loadFilmReportDtos();
        FilmsWrapper wrapper = new FilmsWrapper(films);

        byte[] result = xmlMapper.writeValueAsBytes(wrapper);
        log.info("XML-отчёт сгенерирован: {} фильмов, {} байт", films.size(), result.length);
        return result;
    }

    /**
     * Вспомогательная обёртка для корневого элемента <films>...</films> в XML-отчёте.
     */
    @Data
    @JacksonXmlRootElement(localName = "films")
    private static class FilmsWrapper {
        @JacksonXmlElementWrapper(useWrapping = false)
        @com.fasterxml.jackson.dataformat.xml.annotation.JacksonXmlProperty(localName = "film")
        private List<FilmReportDto> film;

        FilmsWrapper(List<FilmReportDto> film) {
            this.film = film;
        }
    }
}
