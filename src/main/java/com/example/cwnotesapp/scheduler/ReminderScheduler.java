package com.example.cwnotesapp.scheduler;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import com.example.cwnotesapp.model.MediaFile;
import com.example.cwnotesapp.model.Reminder;
import com.example.cwnotesapp.repository.MediaRepository;
import com.example.cwnotesapp.repository.ReminderRepository;
import com.example.cwnotesapp.service.EmailService;
import lombok.RequiredArgsConstructor;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.io.File;
import java.time.LocalDateTime;
import java.util.List;

@Component
@RequiredArgsConstructor
public class ReminderScheduler {

    private final ReminderRepository reminderRepository;
    private final MediaRepository mediaRepository;
    private final EmailService emailService;

    @Scheduled(fixedRate = 60_000)
    @Transactional
    public void checkReminders() {
        List<Reminder> reminders =
                reminderRepository.findBySentFalseAndRemindAtBefore(LocalDateTime.now());

        for (Reminder r : reminders) {
            List<MediaFile> media = mediaRepository.findByNote(r.getNote());

            List<File> attachments = media.stream()
                    .map(m -> {
                        String fp = m.getFilePath();
                        if (fp == null || fp.isBlank()) return null;
                        fp = fp.startsWith("/") ? fp.substring(1) : fp;
                        Path p = Paths.get(fp);
                        if (!p.isAbsolute()) {
                            Path p1 = Paths.get("target/classes/static").resolve(fp).normalize();
                            if (Files.exists(p1)) return p1.toFile();
                            Path p2 = Paths.get("src/main/resources/static").resolve(fp).normalize();
                            if (Files.exists(p2)) return p2.toFile();
                            if (m.getFileName() != null) {
                                Path p3 = Paths.get("target/classes/static/uploads").resolve(m.getFileName()).normalize();
                                if (Files.exists(p3)) return p3.toFile();
                            }
                        }

                        return p.toFile();
                    })
                    .filter(f -> f != null && f.exists() && f.isFile())
                    .toList();

            System.out.println("media rows=" + media.size() + ", attachments found=" + attachments.size());

            emailService.sendWithAttachments(
                    r.getUser().getEmail(),
                    "Notification: " + r.getNote().getTitle(),
                    r.getNote().getContent(),
                    attachments
            );

            r.setSent(true);
            reminderRepository.save(r);
        }
}
}
