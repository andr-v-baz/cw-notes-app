package com.example.cwnotesapp.repository;

import com.example.cwnotesapp.model.MediaFile;
import com.example.cwnotesapp.model.Note;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface MediaRepository extends JpaRepository<MediaFile, UUID> {
    List<MediaFile> findByNote(Note note);
}
