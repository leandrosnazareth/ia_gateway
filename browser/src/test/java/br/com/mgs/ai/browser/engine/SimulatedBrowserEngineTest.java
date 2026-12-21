package br.com.mgs.ai.browser.engine;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.net.URI;
import java.util.Set;
import org.junit.jupiter.api.Test;

class SimulatedBrowserEngineTest {

    @Test
    void identifiesItselfAsSimulatedAndDoesNotClaimToLoadContent() {
        NavigationPolicy policy = new NavigationPolicy(
                Set.of(URI.create("http://127.0.0.1:18080/")));
        try (SimulatedBrowserEngine engine = new SimulatedBrowserEngine(policy)) {
            assertEquals(EngineKind.SIMULATED, engine.kind());
            NavigationResult result = engine.navigate(URI.create("http://127.0.0.1:18080/"));
            assertTrue(result.allowed());
            assertTrue(result.message().contains("nenhum conteúdo web foi carregado"));
            assertFalse(engine.component().getName() != null
                    && engine.component().getName().equals("JCEF"));
        }
    }
}
