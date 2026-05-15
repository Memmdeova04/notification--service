package org.example.notificationservice.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.example.notificationservice.dto.NotificationEvent;
import org.example.notificationservice.entity.NotificationLog;
import org.example.notificationservice.repository.NotificationLogRepository;
import org.example.notificationservice.util.NotificationStatus;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.HashMap;
import java.util.Map;

@Slf4j
@Service
@RequiredArgsConstructor
public class NotificationService {

    private final EmailService emailService;
    private final NotificationLogRepository logRepository;

    public void processEvent(NotificationEvent event) {
        log.info("Kafkadan yeni mesaj: Email: {}, Tip: {}", event.getEmail(), event.getType());

        String subject = buildSubject(event.getType(), event.getData());
        String body    = buildBody(event.getType(), event.getData());

        NotificationLog notifLog = new NotificationLog();
        notifLog.setRecipientEmail(event.getEmail());
        notifLog.setType(event.getType());
        notifLog.setSubject(subject);
        notifLog.setBody(body);

        try {
            emailService.sendEmail(event.getEmail(), subject, body);
            notifLog.setStatus(NotificationStatus.SENT);
            log.info("Bildiriş göndərildi - tip: {}, email: {}", event.getType(), event.getEmail());
        } catch (Exception e) {
            notifLog.setStatus(NotificationStatus.FAILED);
            notifLog.setErrorMessage(e.getMessage());
            log.error("Bildiriş göndərilə bilmədi - tip: {}, email: {}, səbəb: {}",
                    event.getType(), event.getEmail(), e.getMessage());
        }

        logRepository.save(notifLog);
    }

    private String buildSubject(String type, Map<String, String> data) {
        return switch (type) {
            case "WELCOME_NEW_USER"       -> "Xoş gəldiniz - Hesabınız yaradıldı";
            case "PASSWORD_RESET"         -> "Şifrə Bərpası";
            case "APPEAL_REPLY"           -> "Apellyasiyanıza cavab gəldi";
            case "NEW_MATERIAL"           -> "Yeni dərs materialı: " +
                    data.getOrDefault("subjectName", "");
            case "EXAM_VERIFICATION_CODE" -> "İmtahan Giriş Kodu";
            case "RESEND_OTP"             -> "Yeni OTP Kodu";
            case "EXAM_CREATED" -> "Yeni İmtahan Cədvəli";
            case "EXAM_CANCELLED" -> "İmtahan Ləğv Edildi";
            default                       -> "Bildiriş";
        };
    }

    private String buildBody(String type, Map<String, String> data) {
        return switch (type) {

            case "WELCOME_NEW_USER" -> """
        Hörmətli istifadəçi,

        Hesabınız uğurla yaradıldı.
        Hesabınızı aktivləşdirmək üçün aşağıdakı linkə daxil olun:

        http://localhost:3000/verify-otp

        Aktivləşdirmə kodunuz (OTP): %s

        Diqqət: Bu kod yalnız 5 dəqiqə ərzində etibarlıdır.
        Linki açıb e-poçt ünvanınızı və OTP kodunu daxil edərək yeni şifrənizi təyin edin.

        Hörmətlə,
        University Management System
        """.formatted(data.getOrDefault("otp", ""));

            case "RESEND_OTP" -> """
                    Hörmətli istifadəçi,

                    Yeni OTP kodunuz aşağıdadır:

                    OTP: %s

                    Diqqət: Bu kod yalnız 5 dəqiqə ərzində etibarlıdır.

                    Hörmətlə,
                    University Management System
                    """.formatted(data.getOrDefault("otp", ""));

            case "PASSWORD_RESET" -> """
                    Hörmətli istifadəçi,

                    Şifrə bərpası sorğusu alındı.
                    Aşağıdakı token vasitəsilə şifrənizi sıfırlaya bilərsiniz:

                    Token: %s

                    Bu token 1 saat ərzində etibarlıdır.
                    Əgər bu sorğu sizin tərəfinizdən edilməyibsə, bu emaili nəzərə almayın.

                    Hörmətlə,
                    University Management System
                    """.formatted(data.getOrDefault("token", ""));

            case "APPEAL_REPLY" -> """
                    Hörmətli tələbə,

                    Apellyasiya müraciətinizə cavab gəldi.
                    Apellyasiya ID: %s
                    Cavab: %s

                    Ətraflı məlumat üçün sistemə daxil olun.

                    Hörmətlə,
                    University Management System
                    """.formatted(
                    data.getOrDefault("appealId", ""),
                    data.getOrDefault("reply", ""));
            case "EXAM_CANCELLED" -> """
        Hörmətli tələbə,

        Aşağıdakı imtahan ləğv edildi:

        Tarix və vaxt: %s

        Ətraflı məlumat üçün sistemə daxil olun:
        http://localhost:3000/student/exams

        Hörmətlə,
        University Management System
        """.formatted(data.getOrDefault("startTime", ""));
            case "EXAM_CREATED" -> """
        Hörmətli tələbə,

        Yeni imtahan cədvəliniz əlavə edildi.

        Tarix və vaxt: %s
        Müddət: %s dəqiqə

        Ətraflı məlumat üçün sistemə daxil olun:
        http://localhost:3000/student/exams

        Hörmətlə,
        University Management System
        """.formatted(
                    data.getOrDefault("startTime", ""),
                    data.getOrDefault("durationMinutes", "120"));

            case "EXAM_VERIFICATION_CODE" -> """
                    Hörmətli tələbə,

                    İmtahana daxil olmaq üçün aşağıdakı kodu daxil edin:

                    Kod: %s

                    Bu kod yalnız sizin üçündür, heç kimlə paylaşmayın.

                    Hörmətlə,
                    University Management System
                    """.formatted(data.getOrDefault("code", ""));

            case "NEW_MATERIAL" -> buildMaterialBody(data);

            default -> "Yeni bildiriş var. Sistemə daxil olun.";
        };
    }

    private String buildMaterialBody(Map<String, String> data) {
        String subjectName  = data.getOrDefault("subjectName", "");
        String materialName = data.getOrDefault("materialName", "");
        String downloadUrl  = data.getOrDefault("downloadUrl", "");
        String materialType = data.getOrDefault("materialType", "");

        String linkSection;
        if ("LINK".equals(materialType)) {
            linkSection = """
                    Material linki:
                    %s
                    """.formatted(downloadUrl);
        } else {
            linkSection = """
                    Materialı yükləmək və ya baxmaq üçün aşağıdakı linkə klikləyin:
                    %s

                    Qeyd: Bu link 24 saat ərzində etibarlıdır.
                    """.formatted(downloadUrl);
        }

        return """
                Hörmətli tələbə,

                "%s" fənni üçün yeni dərs materialı əlavə edildi.
                Material adı: %s

                %s
                Sistemə daxil olaraq digər materialları da görə bilərsiniz.

                Hörmətlə,
                University Management System
                """.formatted(subjectName, materialName, linkSection);
    }
    public Map<String, Long> getStats() {
        Map<String, Long> stats = new HashMap<>();
        stats.put("sent",
                (long) logRepository.findByStatus(NotificationStatus.SENT).size());
        stats.put("failed",
                (long) logRepository.findByStatus(NotificationStatus.FAILED).size());
        stats.put("pending",
                (long) logRepository.findByStatus(NotificationStatus.PENDING).size());
        return stats;
    }

    public List<NotificationLog> getAllLogs(String type, String status) {
        if (type != null)
            return logRepository.findByType(type);
        if (status != null)
            return logRepository.findByStatus(
                    NotificationStatus.valueOf(status));
        return logRepository.findAll();
    }

    public List<NotificationLog> getLogsByEmail(String email) {
        return logRepository.findByRecipientEmail(email);
    }

    public List<NotificationLog> getFailedLogs() {
        return logRepository.findByStatus(NotificationStatus.FAILED);
    }
}