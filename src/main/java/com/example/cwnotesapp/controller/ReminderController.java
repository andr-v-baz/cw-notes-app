package com.example.cwnotesapp.controller;

import com.example.cwnotesapp.model.Note;
import com.example.cwnotesapp.model.User;
import com.example.cwnotesapp.repository.NoteRepository;
import com.example.cwnotesapp.repository.UserRepository;
import com.example.cwnotesapp.service.ReminderService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.UUID;

@Controller
@RequiredArgsConstructor
@RequestMapping("/reminders")
public class ReminderController {

    private final ReminderService reminderService;
    private final NoteRepository noteRepository;
    private final UserRepository userRepository;

    @GetMapping("/add/{noteId}")
    public String addForm(@PathVariable UUID noteId, Model model) {
        model.addAttribute("noteId", noteId);
        return "add-reminder";
    }

    @PostMapping("/add/{noteId}")
    public String add(@PathVariable UUID noteId,
                      @RequestParam("datetime") String dateTimeStr,
                      @AuthenticationPrincipal UserDetails userDetails) {

        LocalDateTime remindAt = LocalDateTime.parse(dateTimeStr);
        User user = userRepository.findByEmail(userDetails.getUsername()).orElseThrow();
        Note note = noteRepository.findById(noteId).orElseThrow();

        reminderService.createReminder(user, note, remindAt);

        return "redirect:/notes";
    }
}
