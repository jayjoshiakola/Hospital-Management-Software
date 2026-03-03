package com.sample.demo.websocket;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import okhttp3.*;
import okio.ByteString;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.socket.*;
import org.springframework.web.socket.handler.BinaryWebSocketHandler;

import java.io.IOException;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Queue;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentLinkedQueue;
import java.util.concurrent.ConcurrentMap;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicLong;

import jakarta.annotation.PreDestroy;

/**
 * Browser -> (binary PCM16 audio frames) -> Backend WS -> Deepgram realtime WS
 * Deepgram -> (JSON messages) -> Backend WS -> Browser
 */
@Component
public class DeepgramProxyWebSocketHandler extends BinaryWebSocketHandler {

    private static final int NORMAL_CLOSURE = 1000;
    private static final long IDLE_AUDIO_TIMEOUT_MS = 50_000L;
    private static final long IDLE_SCAN_PERIOD_MS = 12_000L;

    private static final Logger log = LoggerFactory.getLogger(DeepgramProxyWebSocketHandler.class);

    private final ObjectMapper objectMapper;
    private final OkHttpClient httpClient;

    private final ScheduledExecutorService scheduler = Executors.newSingleThreadScheduledExecutor(r -> {
        Thread t = new Thread(r, "deepgram-idle-audio-watchdog");
        t.setDaemon(true);
        return t;
    });

    private final ConcurrentMap<String, Bridge> bridges = new ConcurrentHashMap<>();

    public DeepgramProxyWebSocketHandler(ObjectMapper objectMapper) {
        this.objectMapper = Objects.requireNonNull(objectMapper, "objectMapper");
        this.httpClient = new OkHttpClient.Builder()
                .callTimeout(Duration.ZERO)
                .readTimeout(Duration.ZERO)
                .build();

        // One shared idle scanner (not one per session).
        scheduler.scheduleWithFixedDelay(this::scanAndCloseIdleSessions,
                IDLE_SCAN_PERIOD_MS, IDLE_SCAN_PERIOD_MS, TimeUnit.MILLISECONDS);
    }

    @PreDestroy
    public void shutdown() {
        log.info("Shutting down DeepgramProxyWebSocketHandler; closing active sessions={}", bridges.size());

        // Close active bridges first (best-effort).
        try {
            List<Bridge> snapshot = new ArrayList<>(bridges.values());
            for (Bridge b : snapshot) {
                if (b == null) continue;
                try {
                    closeBridge(b, CloseStatus.GOING_AWAY);
                } catch (Exception ignore) {
                }
            }
        } catch (Exception ignore) {
        }

        // Stop the shared scheduler so it doesn't keep the JVM alive.
        try {
            scheduler.shutdownNow();
        } catch (Exception ignore) {
        }
    }

    private void scanAndCloseIdleSessions() {
        try {
            long now = System.currentTimeMillis();
            for (Bridge bridge : bridges.values()) {
                if (bridge == null) continue;
                if (bridge.closed.get()) continue;
                long idleFor = now - bridge.lastAudioAtMs.get();
                if (idleFor > IDLE_AUDIO_TIMEOUT_MS) {
                    log.info("Idle audio timeout triggered for browser sessionId={} idleForMs={}", bridge.browserSessionId, idleFor);
                    try {
                        sendToBrowserBestEffort(bridge,
                                objectMapper.createObjectNode()
                                        .put("type", "timeout")
                                        .put("message", "No audio frames received for 50 seconds. Closing stream.")
                                        .toString());
                    } catch (Exception ignore) {
                    }
                    closeBridge(bridge, CloseStatus.NORMAL);
                }
            }
        } catch (Exception ex) {
            // Never let the scheduler die.
            log.warn("Idle session scanner failed", ex);
        }
    }

    @Override
    public void afterConnectionEstablished(WebSocketSession session) throws Exception {
        log.info("Browser WS connected sessionId={}", session.getId());
        String apiKey = resolveApiKey();
        if (apiKey == null || apiKey.isBlank()) {
            session.sendMessage(new TextMessage("{\"type\":\"error\",\"message\":\"Missing Deepgram API key. Set DEEPGRAM_API_KEY env var.\"}"));
            session.close(CloseStatus.SERVER_ERROR);
            return;
        }

        Bridge bridge = new Bridge(session);

        // Prevent duplicate sessions for the same browser session id.
        Bridge previous = bridges.put(session.getId(), bridge);
        if (previous != null && previous != bridge) {
            log.warn("Duplicate browser sessionId={} detected; closing previous bridge", session.getId());
            closeBridge(previous, CloseStatus.NORMAL);
        }

        Request request = new Request.Builder()
                .url(buildDeepgramUrl())
                .addHeader("Authorization", "Token " + apiKey)
                .build();

        WebSocket deepgramSocket = httpClient.newWebSocket(request, new DeepgramListener(bridge));
        bridge.deepgramSocket = deepgramSocket;
    }

    @Override
    protected void handleBinaryMessage(WebSocketSession session, BinaryMessage message) {
        Bridge bridge = bridges.get(session.getId());
        if (bridge == null || bridge.closed.get()) return;
        if (bridge.deepgramSocket == null) return;

        // Update last-audio timestamp on every received frame.
        bridge.lastAudioAtMs.set(System.currentTimeMillis());

        ByteString audio = ByteString.of(message.getPayload());
        if (!bridge.deepgramOpen.get()) {
            // Buffer a small amount until Deepgram websocket is open.
            if (bridge.pendingAudio.size() < 50) {
                bridge.pendingAudio.add(audio);
            }
            return;
        }

        bridge.deepgramSocket.send(audio);
    }

    @Override
    protected void handleTextMessage(WebSocketSession session, TextMessage message) {
        Bridge bridge = bridges.get(session.getId());
        if (bridge == null || bridge.closed.get()) return;

        // Client can send {"type":"stop"} to end the stream gracefully.
        try {
            JsonNode node = objectMapper.readTree(message.getPayload());
            if (node.has("type") && "stop".equalsIgnoreCase(node.get("type").asText())) {
                log.info("Browser requested stop sessionId={}", session.getId());
                closeBridge(bridge, CloseStatus.NORMAL);
            }
        } catch (Exception ignore) {
            // ignore malformed messages
        }
    }

    @Override
    public void afterConnectionClosed(WebSocketSession session, CloseStatus status) {
        log.info("Browser WS disconnected sessionId={} status={}", session.getId(), status);
        Bridge bridge = bridges.remove(session.getId());
        if (bridge == null) return;
        closeBridge(bridge, status);
    }

    @Override
    public void handleTransportError(WebSocketSession session, Throwable exception) {
        log.warn("Browser WS transport error sessionId={}", session.getId(), exception);
        Bridge bridge = bridges.remove(session.getId());
        if (bridge == null) return;
        closeBridge(bridge, CloseStatus.SERVER_ERROR);
    }

    private void closeBridge(Bridge bridge, CloseStatus status) {
        if (!bridge.closed.compareAndSet(false, true)) return;

        // Remove only if this exact bridge is still mapped (avoid races with replacement).
        try {
            bridges.remove(bridge.browserSessionId, bridge);
        } catch (Exception ignore) {}

        try {
            if (bridge.deepgramSocket != null) {
                bridge.deepgramSocket.close(NORMAL_CLOSURE, "client_closed");
            }
        } catch (Exception ignore) {
        }

        try {
            if (bridge.session.isOpen()) {
                bridge.session.close(status);
            }
        } catch (Exception ignore) {
        }
    }

    private void sendToBrowserBestEffort(Bridge bridge, String json) {
        if (bridge == null || json == null) return;
        try {
            synchronized (bridge.session) {
                if (!bridge.session.isOpen() || bridge.closed.get()) return;
                bridge.session.sendMessage(new TextMessage(json));
            }
        } catch (Exception ignore) {
        }
    }

    private String buildDeepgramUrl() {
        // Sending PCM16 little-endian @ 16k.
        // We request interim results but will only forward final transcripts to the browser.
        // Enable diarization so Deepgram labels speakers.
        String base = "wss://api.deepgram.com/v1/listen";
        String query = "model=" + url("nova-2")
                // Better defaults for Indian English accents and names.
                + "&language=" + url("en-IN")
                + "&punctuate=true"
                + "&smart_format=true"
                + "&interim_results=true"
            + "&diarize=true"
                + "&encoding=linear16"
                + "&sample_rate=16000";
        return base + "?" + query;
    }

    private static String url(String value) {
        return URLEncoder.encode(value, StandardCharsets.UTF_8);
    }

    private String resolveApiKey() {
        String env = System.getenv("DEEPGRAM_API_KEY");
        if (env != null && !env.isBlank()) return env;
        return null;
    }

    private final class DeepgramListener extends WebSocketListener {
        private final Bridge bridge;

        private DeepgramListener(Bridge bridge) {
            this.bridge = bridge;
        }

        @Override
        public void onOpen(WebSocket webSocket, Response response) {
            bridge.deepgramOpen.set(true);
            ByteString audio;
            while ((audio = bridge.pendingAudio.poll()) != null) {
                webSocket.send(audio);
            }
        }

        @Override
        public void onMessage(WebSocket webSocket, String text) {
            // Deepgram sends JSON. We forward only final transcripts.
            try {
                JsonNode root = objectMapper.readTree(text);

                JsonNode channel = root.get("channel");
                if (channel == null) return;
                JsonNode alternatives = channel.get("alternatives");
                if (alternatives == null || !alternatives.isArray() || alternatives.isEmpty()) return;

                String transcript = alternatives.get(0).path("transcript").asText("");
                boolean isFinal = root.path("is_final").asBoolean(false);

                if (transcript == null || transcript.isBlank()) return;

                if (!isFinal) return;

                // If diarization is available (word-level speaker labels), format as:
                // Speaker 1: ...
                // Speaker 2: ...
                String diarized = formatDiarizedTranscript(alternatives.get(0));
                String outboundTranscript = diarized != null ? diarized : transcript;

                String payload = objectMapper.createObjectNode()
                        .put("type", "transcript")
                        .put("isFinal", true)
                        .put("transcript", outboundTranscript)
                        .toString();

                sendToBrowser(payload);
            } catch (Exception ignore) {
                // ignore non-transcript messages
            }
        }

        @Override
        public void onMessage(WebSocket webSocket, ByteString bytes) {
            // not expected
        }

        @Override
        public void onClosing(WebSocket webSocket, int code, String reason) {
            log.info("Deepgram WS closing for browserSessionId={} code={} reason={}", bridge.browserSessionId, code, reason);
            webSocket.close(code, reason);
        }

        @Override
        public void onClosed(WebSocket webSocket, int code, String reason) {
            log.info("Deepgram WS closed for browserSessionId={} code={} reason={}", bridge.browserSessionId, code, reason);
            closeBridge(bridge, CloseStatus.SERVER_ERROR);
        }

        @Override
        public void onFailure(WebSocket webSocket, Throwable t, Response response) {
            String msg = t != null && t.getMessage() != null ? t.getMessage() : "Deepgram connection failed";
            log.warn("Deepgram WS failure for browserSessionId={}: {}", bridge.browserSessionId, msg);
            try {
                sendToBrowser(objectMapper.createObjectNode()
                        .put("type", "error")
                        .put("message", msg)
                        .toString());
            } catch (Exception ignore) {
            }
            closeBridge(bridge, CloseStatus.SERVER_ERROR);
        }

        private void sendToBrowser(String json) throws IOException {
            synchronized (bridge.session) {
                if (!bridge.session.isOpen() || bridge.closed.get()) return;
                bridge.session.sendMessage(new TextMessage(json));
            }
        }
    }

    private static final class Bridge {
        private final String browserSessionId;
        private final WebSocketSession session;
        private volatile WebSocket deepgramSocket;
        private final AtomicBoolean deepgramOpen = new AtomicBoolean(false);
        private final Queue<ByteString> pendingAudio = new ConcurrentLinkedQueue<>();
        private final AtomicBoolean closed = new AtomicBoolean(false);

        private final AtomicLong lastAudioAtMs = new AtomicLong(System.currentTimeMillis());

        private Bridge(WebSocketSession session) {
            this.browserSessionId = session.getId();
            this.session = session;
        }
    }

    /**
     * Returns a diarized, multi-line transcript if Deepgram provided speaker labels, else null.
     * Uses the word-level `speaker` field when present.
     */
    private static String formatDiarizedTranscript(JsonNode alternativeNode) {
        if (alternativeNode == null) return null;
        JsonNode words = alternativeNode.get("words");
        if (words == null || !words.isArray() || words.isEmpty()) return null;

        boolean hasSpeaker = false;
        for (JsonNode w : words) {
            if (w != null && w.has("speaker")) {
                hasSpeaker = true;
                break;
            }
        }
        if (!hasSpeaker) return null;

        List<String> lines = new ArrayList<>();
        Integer currentSpeaker = null;
        StringBuilder currentText = new StringBuilder();

        for (JsonNode w : words) {
            if (w == null) continue;
            String word = w.path("word").asText("").trim();
            if (word.isEmpty()) continue;

            Integer speaker = w.has("speaker") && !w.get("speaker").isNull() ? w.get("speaker").asInt() : null;

            if (currentSpeaker == null) {
                currentSpeaker = speaker;
            }

            if (speaker != null && currentSpeaker != null && !speaker.equals(currentSpeaker)) {
                flushSpeakerLine(lines, currentSpeaker, currentText);
                currentSpeaker = speaker;
            }

            if (currentText.length() > 0) currentText.append(' ');
            currentText.append(word);
        }

        flushSpeakerLine(lines, currentSpeaker, currentText);
        if (lines.isEmpty()) return null;
        return String.join("\n", lines);
    }

    private static void flushSpeakerLine(List<String> lines, Integer speaker, StringBuilder text) {
        if (text == null || text.length() == 0) return;
        int speakerNumber = speaker == null ? 0 : (speaker + 1); // Deepgram speakers are typically 0-based
        String label = speakerNumber <= 0 ? "Speaker" : ("Speaker " + speakerNumber);
        lines.add(label + ": " + text);
        text.setLength(0);
    }
}
