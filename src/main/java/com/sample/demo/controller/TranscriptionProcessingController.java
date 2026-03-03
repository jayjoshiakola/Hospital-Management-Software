package com.sample.demo.controller;

import com.sample.demo.service.OpenAiTranscriptionProcessor;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;

import java.io.IOException;
import java.util.Map;

@RestController
@RequestMapping("/api/transcription")
public class TranscriptionProcessingController {

    private final OpenAiTranscriptionProcessor processor;

    public TranscriptionProcessingController(OpenAiTranscriptionProcessor processor) {
        this.processor = processor;
    }

    @PostMapping(value = "/process", produces = MediaType.APPLICATION_JSON_VALUE)
    public String process(@RequestBody Map<String, Object> body) throws IOException {
        Object transcriptObj = body.get("transcript");
        String transcript = transcriptObj != null ? String.valueOf(transcriptObj) : "";
        return processor.processTranscriptRaw(transcript);
    }
}
