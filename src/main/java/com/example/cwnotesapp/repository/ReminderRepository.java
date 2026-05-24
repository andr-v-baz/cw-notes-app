package com.example.cwnotesapp.repository;

import com.example.cwnotesapp.model.Reminder;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

public interface ReminderRepository extends JpaRepository<Reminder, UUID> {

    List<Reminder> findBySentFalseAndRemindAtBefore(LocalDateTime time);
    void deleteByNote_Id(UUID noteId);
}
