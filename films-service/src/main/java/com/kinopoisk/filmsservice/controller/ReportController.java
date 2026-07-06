package com.kinopoisk.filmsservice.controller;

import com.kinopoisk.filmsservice.service.ReportService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * Контроллер для генерации и скачивания отчётов по фильмам (CSV/XML).
 */
@Slf4j
@RestController
public class ReportController {

    private final ReportService reportService;

    public ReportController(ReportService reportService) {
        this.reportService = reportService;
    }

    /**
     * Генерирует и возвращает отчёт по фильмам в указанном формате.
     *
     * @param format формат отчёта: csv или xml
     */
    @GetMapping("/api/reports")
    public ResponseEntity<?> getReport(@RequestParam String format) {
        log.info("GET /api/reports format={}", format);

        if (!"csv".equalsIgnoreCase(format) && !"xml".equalsIgnoreCase(format)) {
            log.warn("Недопустимый формат отчёта: {}", format);
            return ResponseEntity.badRequest()
                    .body("Недопустимый формат отчёта: " + format + ". Допустимые значения: csv, xml");
        }

        try {
            byte[] reportBytes;
            MediaType mediaType;
            String filename = "films." + format.toLowerCase();

            if ("csv".equalsIgnoreCase(format)) {
                reportBytes = reportService.generateCsvReport();
                mediaType = MediaType.parseMediaType("text/csv");
            } else {
                reportBytes = reportService.generateXmlReport();
                mediaType = MediaType.APPLICATION_XML;
            }

            ContentDisposition contentDisposition = ContentDisposition.attachment()
                    .filename(filename)
                    .build();

            log.info("Отчёт формата {} успешно сгенерирован, {} байт", format, reportBytes.length);

            return ResponseEntity.ok()
                    .header(HttpHeaders.CONTENT_DISPOSITION, contentDisposition.toString())
                    .contentType(mediaType)
                    .body(reportBytes);
        } catch (Exception ex) {
            log.error("Ошибка при генерации отчёта формата {}", format, ex);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("Не удалось сгенерировать отчёт: " + ex.getMessage());
        }
    }
}
