package org.clinique.ai;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import okhttp3.*;
import java.util.List;
import java.util.Map;
import java.util.concurrent.TimeUnit;

/** Only predefined engineering exercises; no arbitrary user or patient text. */
public final class EngineeringAssistant {
    public enum Scenario { DATA_INTEGRITY, API_RELIABILITY }
    public enum Source { OFFLINE_DEMO, PROVIDER, OFFLINE_FALLBACK }
    public record Result(Source source, String explanation) {}
    @FunctionalInterface public interface Transport { String complete(String prompt) throws Exception; }
    private final Transport transport;
    private final ObjectMapper json = new ObjectMapper();

    public EngineeringAssistant(Transport transport) { this.transport = transport; }

    public static EngineeringAssistant fromEnvironment() {
        String key = System.getenv("OPENAI_API_KEY");
        String model = System.getenv("CLINIC_DEMO_MODEL");
        if (!"true".equalsIgnoreCase(System.getenv("CLINIC_DEMO_LLM_ENABLED"))
                || key == null || key.isBlank() || model == null || model.isBlank()) {
            return new EngineeringAssistant(null);
        }
        OkHttpClient client = new OkHttpClient.Builder().callTimeout(10, TimeUnit.SECONDS)
                .followRedirects(false).followSslRedirects(false).build();
        ObjectMapper mapper = new ObjectMapper();
        return new EngineeringAssistant(prompt -> {
            String body = mapper.writeValueAsString(Map.of("model",model,"max_tokens",250,
                "messages",List.of(Map.of("role","system","content","Explain software engineering only. No clinical advice. Keep the answer concise."),
                                   Map.of("role","user","content",prompt))));
            Request request = new Request.Builder().url("https://api.openai.com/v1/chat/completions")
                .header("Authorization","Bearer "+key)
                .post(RequestBody.create(body,MediaType.parse("application/json"))).build();
            try (Response response = client.newCall(request).execute()) {
                if (!response.isSuccessful() || response.body() == null) throw new IllegalStateException("Provider unavailable");
                return response.peekBody(32769).string();
            }
        });
    }

    public Result explain(Scenario scenario) {
        String prompt = switch (scenario) {
            case DATA_INTEGRITY -> "Explain primary keys, foreign keys and transactions using an invented inventory of fictional books.";
            case API_RELIABILITY -> "Explain timeouts, failure handling and offline fallback for an artificial software service.";
        };
        String fallback = switch (scenario) {
            case DATA_INTEGRITY -> "A primary key uniquely identifies a row. A foreign key prevents orphan references. A transaction makes related changes atomic.";
            case API_RELIABILITY -> "A timeout bounds waiting time. A fallback provides a clearly labeled local response when a provider fails.";
        };
        if (transport == null) return new Result(Source.OFFLINE_DEMO,fallback);
        try {
            String raw = transport.complete(prompt);
            if (raw == null || raw.length() > 32768) throw new IllegalArgumentException("Invalid envelope");
            JsonNode content = json.readTree(raw).path("choices").path(0).path("message").path("content");
            if (!content.isTextual() || content.asText().isBlank() || content.asText().length() > 2000)
                throw new IllegalArgumentException("Invalid response");
            return new Result(Source.PROVIDER,content.asText());
        } catch (Exception ex) {
            return new Result(Source.OFFLINE_FALLBACK,fallback);
        }
    }
}
