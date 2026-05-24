package com.example.cwnotesapp.repository;

import com.example.cwnotesapp.model.Note;
import com.example.cwnotesapp.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.UUID;

public interface NoteRepository extends JpaRepository<Note, UUID> {
    List<Note> findByUser(User user);
}
