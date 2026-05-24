package com.example.cwnotesapp.service;

import com.example.cwnotesapp.model.Note;
import com.example.cwnotesapp.model.Reminder;
import com.example.cwnotesapp.model.User;
import com.example.cwnotesapp.repository.ReminderRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class ReminderService {

    private final ReminderRepository reminderRepository;

    @Transactional
    public Reminder createReminder(User user, Note note, LocalDateTime remindAt) {
        Reminder reminder = Reminder.builder()
                .user(user)
                .note(note)
                .remindAt(remindAt)
                .sent(false)
                .build();

        return reminderRepository.save(reminder);
    }

    @Transactional
    public void deleteRemindersByNoteId(UUID noteId) {
        reminderRepository.deleteByNote_Id(noteId);
    }
}
