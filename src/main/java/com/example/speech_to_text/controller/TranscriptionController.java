package com.example.speech_to_text.controller;

import java.util.List;

import org.springframework.web.bind.annotation.*;

import com.example.speech_to_text.entity.Transcription;
import com.example.speech_to_text.service.TranscriptionService;

@RestController
@RequestMapping("/api/transcriptions")
@CrossOrigin(origins = "*")
public class TranscriptionController {

    private final TranscriptionService service;

    public TranscriptionController(TranscriptionService service) {
        this.service = service;
    }

    // Create transcription
    @PostMapping
    public Transcription createTranscription(
            @RequestBody Transcription transcription) {
        return service.saveTranscription(transcription);
    }

    // Get all transcriptions
    @GetMapping
    public List<Transcription> getAllTranscriptions() {
        return service.getAllTranscriptions();
    }

    // Get transcription by ID
    @GetMapping("/{id}")
    public Transcription getTranscriptionById(@PathVariable Long id) {
        return service.getTranscriptionById(id);
    }

    // Delete transcription
    @DeleteMapping("/{id}")
    public void deleteTranscription(@PathVariable Long id) {
        service.deleteTranscription(id);
    }
    @PutMapping("/{id}")
    public Transcription updateTranscription(
            @PathVariable Long id,
            @RequestBody Transcription transcription) {

        return service.updateTranscription(id, transcription);
    }
}