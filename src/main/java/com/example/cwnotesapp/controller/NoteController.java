package com.example.cwnotesapp.controller;

import com.example.cwnotesapp.model.Note;
import com.example.cwnotesapp.model.User;
import com.example.cwnotesapp.repository.NoteRepository;
import com.example.cwnotesapp.repository.UserRepository;
import com.example.cwnotesapp.service.MediaService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import com.example.cwnotesapp.service.ReminderService;


import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Controller
@RequiredArgsConstructor
@RequestMapping("/notes")
public class NoteController {

    private final NoteRepository noteRepository;
    private final UserRepository userRepository;
    private final MediaService mediaService;
    private final ReminderService reminderService;
    @GetMapping
    public String notesPage(@AuthenticationPrincipal UserDetails userDetails, Model model) {
        User user = userRepository.findByEmail(userDetails.getUsername()).orElseThrow();
        List<Note> notes = noteRepository.findByUser(user);

        model.addAttribute("notes", notes);
        model.addAttribute("user", user);
        return "notes";
    }

    @GetMapping("/add")
    public String addForm(Model model) {
        model.addAttribute("note", new Note());
        return "add-note";
    }

    @PostMapping("/add")
    public String add(@ModelAttribute Note note,
                      @RequestParam("files") MultipartFile[] files,
                      @AuthenticationPrincipal UserDetails userDetails) {

        User user = userRepository.findByEmail(userDetails.getUsername()).orElseThrow();

        note.setUser(user);
        note.setCreatedAt(LocalDateTime.now());
        noteRepository.save(note);

        mediaService.saveFiles(note, files);

        return "redirect:/notes";
    }

    @GetMapping("/edit/{id}")
    public String editForm(@PathVariable UUID id,
                           Model model,
                           @AuthenticationPrincipal UserDetails userDetails) {

        Note note = noteRepository.findById(id).orElseThrow();

        if (!note.getUser().getEmail().equals(userDetails.getUsername())) {
            return "redirect:/notes";
        }

        model.addAttribute("note", note);
        return "edit-note";
    }

    @PostMapping("/edit/{id}")
    public String update(@PathVariable UUID id,
                         @ModelAttribute Note newNote,
                         @RequestParam("files") MultipartFile[] files,
                         @AuthenticationPrincipal UserDetails userDetails) {

        Note note = noteRepository.findById(id).orElseThrow();

        if (!note.getUser().getEmail().equals(userDetails.getUsername())) {
            return "redirect:/notes";
        }

        note.setTitle(newNote.getTitle());
        note.setContent(newNote.getContent());
        noteRepository.save(note);

        mediaService.saveFiles(note, files);

        return "redirect:/notes";
    }


    @GetMapping("/delete/{id}")
    public String delete(@PathVariable UUID id,
                         @AuthenticationPrincipal UserDetails userDetails) {

        Note note = noteRepository.findById(id).orElseThrow();

        if (note.getUser().getEmail().equals(userDetails.getUsername())) {
            reminderService.deleteRemindersByNoteId(id); // delete children first
            noteRepository.delete(note);                 // then delete parent
        }

        return "redirect:/notes";
    }


}
