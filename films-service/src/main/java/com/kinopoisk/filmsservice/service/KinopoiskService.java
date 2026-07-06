package com.kinopoisk.filmsservice.service;

import com.kinopoisk.filmsservice.dto.KinopoiskFilmDto;
import com.kinopoisk.filmsservice.dto.KinopoiskResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.util.UriComponentsBuilder;

import java.util.Collections;
import java.util.List;

/**
 * Сервис для получения списка фильмов из внешнего Kinopoisk API.
 */
@Slf4j
@Service
public class KinopoiskService {

    private final RestTemplate restTemplate;

    @Value("${kinopoisk.api.key}")
    private String apiKey;

    @Value("${kinopoisk.api.base-url}")
    private String baseUrl;

    public KinopoiskService(RestTemplate restTemplate) {
        this.restTemplate = restTemplate;
    }

    /**
     * Запрашивает страницу фильмов у Kinopoisk API.
     * Если ключ невалиден, API недоступен или произошла иная ошибка запроса,
     * метод не бросает исключение наружу — логирует проблему и возвращает пустой список.
     *
     * @param page  номер страницы
     * @param limit количество фильмов на странице
     * @return список фильмов, полученных от API (пустой список при любой ошибке)
     */
    public List<KinopoiskFilmDto> fetchFilms(int page, int limit) {
        String url = UriComponentsBuilder.fromHttpUrl(baseUrl)
                .queryParam("page", page)
                .queryParam("limit", limit)
                .toUriString();

        HttpHeaders headers = new HttpHeaders();
        headers.set("X-API-KEY", apiKey);
        HttpEntity<Void> requestEntity = new HttpEntity<>(headers);

        try {
            ResponseEntity<KinopoiskResponse> response = restTemplate.exchange(
                    url, HttpMethod.GET, requestEntity, KinopoiskResponse.class);

            KinopoiskResponse body = response.getBody();
            if (body == null || body.getItems() == null) {
                log.warn("Kinopoisk API вернул пустой ответ для page={}, limit={}", page, limit);
                return Collections.emptyList();
            }

            log.info("Получено {} фильмов от Kinopoisk API (page={}, limit={})", body.getItems().size(), page, limit);
            return body.getItems();
        } catch (RestClientException ex) {
            log.error("Ошибка при обращении к Kinopoisk API (page={}, limit={}): {}", page, limit, ex.getMessage());
            return Collections.emptyList();
        } catch (Exception ex) {
            log.error("Непредвиденная ошибка при получении фильмов из Kinopoisk API", ex);
            return Collections.emptyList();
        }
    }
}
