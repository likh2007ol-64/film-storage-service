package com.kinopoisk.filmsservice.controller;

import com.kinopoisk.filmsservice.service.EmailService;
import jakarta.validation.ConstraintViolationException;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

/**
 * Контроллер для отправки отчётов по фильмам на электронную почту.
 */
@Slf4j
@RestController
@Validated
public class EmailController {

    private final EmailService emailService;

    public EmailController(EmailService emailService) {
        this.emailService = emailService;
    }

    /**
     * Генерирует отчёт по фильмам и отправляет его на указанный email.
     *
     * @param email  адрес получателя (валидируется)
     * @param format формат отчёта: csv или xml
     */
    @PostMapping("/api/reports/send")
    public ResponseEntity<?> sendReport(
            @RequestParam @NotBlank @Email String email,
            @RequestParam String format) {
        log.info("POST /api/reports/send email={}, format={}", email, format);

        try {
            emailService.sendReport(email, format);
            return ResponseEntity.ok(Map.of("message", "Report sent to " + email));
        } catch (IllegalStateException ex) {
            log.warn("SMTP не настроен: {}", ex.getMessage());
            return ResponseEntity.status(HttpStatus.SERVICE_UNAVAILABLE)
                    .body(Map.of("message", ex.getMessage()));
        } catch (IllegalArgumentException ex) {
            log.warn("Некорректный запрос на отправку отчёта: {}", ex.getMessage());
            return ResponseEntity.badRequest()
                    .body(Map.of("message", ex.getMessage()));
        } catch (Exception ex) {
            log.error("Ошибка при отправке отчёта на адрес {}", email, ex);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("message", "Не удалось отправить отчёт: " + ex.getMessage()));
        }
    }

    /**
     * Обрабатывает ошибки валидации @RequestParam (например, некорректный email).
     */
    @ExceptionHandler(ConstraintViolationException.class)
    public ResponseEntity<?> handleConstraintViolation(ConstraintViolationException ex) {
        log.warn("Ошибка валидации параметров запроса: {}", ex.getMessage());
        return ResponseEntity.badRequest().body(Map.of("message", ex.getMessage()));
    }

    /**
     * Обрабатывает ошибки валидации @RequestBody (на случай использования @Valid с телом запроса).
     */
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<?> handleMethodArgumentNotValid(MethodArgumentNotValidException ex) {
        log.warn("Ошибка валидации тела запроса: {}", ex.getMessage());
        return ResponseEntity.badRequest().body(Map.of("message", "Некорректные данные запроса: " + ex.getMessage()));
    }
}
