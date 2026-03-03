package com.sample.demo.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ArrayNode;
import com.fasterxml.jackson.databind.node.ObjectNode;
import okhttp3.*;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.time.Duration;

@Service
public class OpenAiTranscriptionProcessor {

    private static final MediaType JSON = MediaType.get("application/json; charset=utf-8");

    private final OkHttpClient httpClient;
    private final ObjectMapper objectMapper;

    private final String systemPrompt;
    private final String userPromptTemplate;

    public OpenAiTranscriptionProcessor(ObjectMapper objectMapper) throws IOException {
        this.objectMapper = objectMapper;
        this.httpClient = new OkHttpClient.Builder()
                .callTimeout(Duration.ofSeconds(90))
                .build();

        this.systemPrompt = readResourceToString("systemprompt.txt");
        this.userPromptTemplate = readResourceToString("userpromt");
    }

    /**
     * Calls OpenAI Chat Completions with GPT-4o-mini and returns the raw JSON response body.
     */
    public String processTranscriptRaw(String transcript) throws IOException {
        String apiKey = System.getenv("OPENAI_API_KEY");
        if (apiKey == null || apiKey.isBlank()) {
            throw new IOException("Missing OpenAI API key. Set OPENAI_API_KEY env var.");
        }

        String userPrompt = userPromptTemplate.replace("{{FULL_TRANSCRIPT_HERE}}", transcript == null ? "" : transcript);

        ObjectNode root = objectMapper.createObjectNode();
        root.put("model", "gpt-4o-mini");

        ArrayNode messages = root.putArray("messages");
        messages.add(objectMapper.createObjectNode()
                .put("role", "system")
                .put("content", systemPrompt));
        messages.add(objectMapper.createObjectNode()
                .put("role", "user")
                .put("content", userPrompt));

        // Ask for JSON output explicitly. The prompt already enforces strict JSON.
        // Not using response_format json_schema to keep the raw output flexible.
        root.put("temperature", 0);

        Request request = new Request.Builder()
                .url("https://api.openai.com/v1/chat/completions")
                .addHeader("Authorization", "Bearer " + apiKey)
                .addHeader("Content-Type", "application/json")
                .post(RequestBody.create(root.toString(), JSON))
                .build();

        try (Response response = httpClient.newCall(request).execute()) {
            String body = response.body() != null ? response.body().string() : "";
            if (!response.isSuccessful()) {
                throw new IOException("OpenAI API error (" + response.code() + "): " + body);
            }
            return body;
        }
    }

    private static String readResourceToString(String classpathPath) throws IOException {
        ClassPathResource resource = new ClassPathResource(classpathPath);
        byte[] bytes = resource.getInputStream().readAllBytes();
        return new String(bytes, StandardCharsets.UTF_8);
    }
}
