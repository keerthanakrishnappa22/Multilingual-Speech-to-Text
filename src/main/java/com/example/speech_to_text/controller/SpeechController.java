package com.example.speech_to_text.controller;

import com.example.speech_to_text.entity.Transcription;
import com.example.speech_to_text.service.TranscriptionService;
import com.example.speech_to_text.service.WhisperService;

import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.util.Map;

@RestController
@RequestMapping("/api/speech")
@CrossOrigin(origins = "*")
public class SpeechController {

    private final WhisperService whisperService;
    private final TranscriptionService transcriptionService;

    public SpeechController(WhisperService whisperService,
                            TranscriptionService transcriptionService) {
        this.whisperService = whisperService;
        this.transcriptionService = transcriptionService;
    }

    @PostMapping("/transcribe")
    public Transcription transcribe(@RequestParam("file") MultipartFile file)
            throws Exception {

        String originalName = file.getOriginalFilename();
        String suffix = ".wav";

        if (originalName != null && originalName.contains(".")) {
            suffix = originalName.substring(originalName.lastIndexOf("."));
        }

        File tempFile = File.createTempFile("speech-", suffix);

        try {
            file.transferTo(tempFile);

            Map result = whisperService.transcribeAudio(tempFile);

            String language = (String) result.get("language");
            String text = (String) result.get("transcribedText");

            if (text == null) {
                throw new RuntimeException("Whisper transcription failed: " + result);
            }

            Transcription transcription =
                    new Transcription(language, text);

            return transcriptionService.saveTranscription(transcription);

        } finally {
            tempFile.delete();
        }
    }
}