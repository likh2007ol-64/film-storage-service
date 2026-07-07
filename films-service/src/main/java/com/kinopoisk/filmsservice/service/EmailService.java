package com.kinopoisk.filmsservice.service;

import jakarta.annotation.PostConstruct;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Service;

import jakarta.mail.internet.MimeMessage;

/**
 * Сервис отправки отчётов по фильмам на электронную почту.
 * Работает только если SMTP настроен (MAIL_USERNAME и MAIL_PASSWORD заданы),
 * иначе приложение всё равно стартует, а вызов sendReport бросает IllegalStateException.
 */
@Slf4j
@Service
public class EmailService {

    private final JavaMailSender mailSender;
    private final ReportService reportService;

    @Value("${spring.mail.username:}")
    private String mailUsername;

    @Value("${spring.mail.password:}")
    private String mailPassword;

    private boolean emailConfigured;

    public EmailService(JavaMailSender mailSender, ReportService reportService) {
        this.mailSender = mailSender;
        this.reportService = reportService;
    }

    @PostConstruct
    public void init() {
        emailConfigured = mailUsername != null && !mailUsername.isBlank()
                && mailPassword != null && !mailPassword.isBlank();

        if (!emailConfigured) {
            log.warn("SMTP не настроен: переменные окружения MAIL_USERNAME и/или MAIL_PASSWORD не заданы. "
                    + "Отправка отчётов по email будет недоступна, пока они не будут указаны.");
        } else {
            log.info("SMTP настроен, отправка отчётов по email доступна");
        }
    }

    /**
     * Генерирует отчёт в указанном формате и отправляет его на почту получателя.
     *
     * @param recipientEmail адрес получателя
     * @param format         формат отчёта: csv или xml
     * @throws IllegalStateException    если SMTP не настроен
     * @throws IllegalArgumentException если формат не csv/xml
     */
    public void sendReport(String recipientEmail, String format) {
        if (!emailConfigured) {
            log.warn("Попытка отправить отчёт при ненастроенном SMTP (получатель: {})", recipientEmail);
            throw new IllegalStateException("SMTP not configured. Please set MAIL_USERNAME and MAIL_PASSWORD environment variables.");
        }

        if (!"csv".equalsIgnoreCase(format) && !"xml".equalsIgnoreCase(format)) {
            throw new IllegalArgumentException("Недопустимый формат отчёта: " + format + ". Допустимые значения: csv, xml");
        }

        log.info("Начало отправки отчёта формата {} на адрес {}", format, recipientEmail);

        try {
            byte[] reportBytes = "csv".equalsIgnoreCase(format)
                    ? reportService.generateCsvReport()
                    : reportService.generateXmlReport();

            String filename = "films." + format.toLowerCase();

            MimeMessage message = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(message, true, "UTF-8");
            helper.setFrom(mailUsername);
            helper.setTo(recipientEmail);
            helper.setSubject("Film Report");
            helper.setText("Please find attached the film report in " + format + " format.");
            helper.addAttachment(filename, new ByteArrayResource(reportBytes));

            mailSender.send(message);

            log.info("Отчёт формата {} успешно отправлен на адрес {}", format, recipientEmail);
        } catch (IllegalStateException | IllegalArgumentException ex) {
            throw ex;
        } catch (Exception ex) {
            log.error("Ошибка при отправке отчёта на адрес {}", recipientEmail, ex);
            throw new RuntimeException("Не удалось отправить отчёт: " + ex.getMessage(), ex);
        }
    }
}
