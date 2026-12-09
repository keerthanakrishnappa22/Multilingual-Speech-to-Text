package com.example.speech_to_text.service;

import java.util.List;

import org.springframework.stereotype.Service;

import com.example.speech_to_text.entity.Transcription;
import com.example.speech_to_text.repository.TranscriptionRepository;

@Service
public class TranscriptionService {

    private final TranscriptionRepository repository;

    public TranscriptionService(TranscriptionRepository repository) {
        this.repository = repository;
    }

    // Save transcription
    public Transcription saveTranscription(Transcription transcription) {
        return repository.save(transcription);
    }

    // Get all transcriptions
    public List<Transcription> getAllTranscriptions() {
        return repository.findAll();
    }

    // Get transcription by ID
    public Transcription getTranscriptionById(Long id) {
        return repository.findById(id).orElse(null);
    }

    // Delete transcription
    public void deleteTranscription(Long id) {
        repository.deleteById(id);
    }
    public Transcription updateTranscription(Long id, Transcription updatedData) {

        Transcription existing = repository.findById(id).orElse(null);

        if (existing != null) {
            existing.setLanguage(updatedData.getLanguage());
            existing.setTranscribedText(updatedData.getTranscribedText());

            return repository.save(existing);
        }

        return null;
    }
}