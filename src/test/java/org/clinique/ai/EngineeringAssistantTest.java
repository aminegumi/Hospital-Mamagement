package org.clinique.ai;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class EngineeringAssistantTest {
    @Test void offlineScenariosAreExplicit() {
        var assistant = new EngineeringAssistant(null);
        for (var scenario : EngineeringAssistant.Scenario.values()) {
            var result = assistant.explain(scenario);
            assertEquals(EngineeringAssistant.Source.OFFLINE_DEMO,result.source());
            assertFalse(result.explanation().isBlank());
        }
    }
    @Test void parsesProviderResponseAndUsesFixedPrompt() {
        var assistant = new EngineeringAssistant(prompt -> {
            assertTrue(prompt.contains("fictional books"));
            return "{\"choices\":[{\"message\":{\"content\":\"Synthetic response\"}}]}";
        });
        var result = assistant.explain(EngineeringAssistant.Scenario.DATA_INTEGRITY);
        assertEquals(EngineeringAssistant.Source.PROVIDER,result.source());
        assertEquals("Synthetic response",result.explanation());
    }
    @Test void malformedAndOversizedResponsesFallBack() {
        for (String invalid : java.util.List.of("not json","{}","{\"choices\":[{\"message\":{\"content\":42}}]}","x".repeat(33000))) {
            var assistant = new EngineeringAssistant(prompt -> invalid);
            assertEquals(EngineeringAssistant.Source.OFFLINE_FALLBACK,
                assistant.explain(EngineeringAssistant.Scenario.API_RELIABILITY).source());
        }
    }
    @Test void transportFailureDoesNotExposeDetails() {
        var assistant = new EngineeringAssistant(prompt -> { throw new IllegalStateException("synthetic private detail"); });
        var result = assistant.explain(EngineeringAssistant.Scenario.API_RELIABILITY);
        assertEquals(EngineeringAssistant.Source.OFFLINE_FALLBACK,result.source());
        assertFalse(result.explanation().contains("private detail"));
    }
}
