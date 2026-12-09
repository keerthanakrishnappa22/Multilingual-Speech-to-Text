package com.example.speech_to_text.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import com.example.speech_to_text.entity.Transcription;

public interface TranscriptionRepository
        extends JpaRepository<Transcription, Long> {

}