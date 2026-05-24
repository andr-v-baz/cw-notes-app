package com.example.cwnotesapp.service;

import com.example.cwnotesapp.model.MediaFile;
import com.example.cwnotesapp.model.Note;
import com.example.cwnotesapp.repository.MediaRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class MediaService {

    private final MediaRepository mediaRepository;

    private final String UPLOAD_DIR = "src/main/resources/static/uploads/";

    public void saveFiles(Note note, MultipartFile[] files) {
        if (files == null || files.length == 0) return;

        for (MultipartFile file : files) {
            if (file.isEmpty()) continue;

            try {
                String extension = file.getOriginalFilename()
                        .substring(file.getOriginalFilename().lastIndexOf("."));

                String newName = UUID.randomUUID() + extension;
                Path path = Paths.get(UPLOAD_DIR + newName);

                Files.write(path, file.getBytes());

                String type = file.getContentType().startsWith("video") ? "video" : "image";

                MediaFile mf = MediaFile.builder()
                        .fileName(newName)
                        .filePath("/uploads/" + newName)
                        .fileType(type)
                        .note(note)
                        .build();

                mediaRepository.save(mf);

            } catch (Exception e) {
                throw new RuntimeException("Cannot upload file: " + e.getMessage());
            }
        }
    }
}
