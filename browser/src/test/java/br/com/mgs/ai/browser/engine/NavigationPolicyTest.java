package br.com.mgs.ai.browser.engine;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.net.URI;
import java.util.Set;
import org.junit.jupiter.api.Test;

class NavigationPolicyTest {

    private final NavigationPolicy policy = new NavigationPolicy(
            Set.of(URI.create("http://127.0.0.1:18080/allowed")));

    @Test
    void allowsSameOriginAndDifferentPath() {
        assertTrue(policy.allows(URI.create("http://127.0.0.1:18080/another-path")));
    }

    @Test
    void deniesDifferentHostOrPort() {
        assertFalse(policy.allows(URI.create("http://localhost:18080/allowed")));
        assertFalse(policy.allows(URI.create("http://127.0.0.1:18081/allowed")));
    }

    @Test
    void deniesUnsupportedSchemesAndUserInfo() {
        assertFalse(policy.allows(URI.create("file:///tmp/page.html")));
        assertFalse(policy.allows(URI.create("data:text/html,probe")));
        assertFalse(policy.allows(URI.create("javascript:alert(1)")));
        assertFalse(policy.allows(URI.create("ia-gateway-probe://blocked")));
        assertFalse(policy.allows(URI.create("http://user@127.0.0.1:18080/allowed")));
    }

    @Test
    void appliesTheSameOriginRuleToMainFramesAndSubframes() {
        assertTrue(policy.allows(URI.create("http://127.0.0.1:18080/frame")));
        assertFalse(policy.allows(URI.create("http://127.0.0.1:18081/frame")));
        assertFalse(policy.allows(URI.create("https://127.0.0.1:18080/frame")));
    }

    @Test
    void permitsHttpsOnlyWhenItsOriginIsExplicitlyConfigured() {
        NavigationPolicy httpsPolicy = new NavigationPolicy(
                Set.of(URI.create("https://127.0.0.1:18443/")));
        assertTrue(httpsPolicy.allows(URI.create("https://127.0.0.1:18443/frame")));
        assertFalse(httpsPolicy.allows(URI.create("http://127.0.0.1:18443/frame")));
    }

    @Test
    void normalizesDefaultHttpPort() {
        NavigationPolicy defaultHttp = new NavigationPolicy(Set.of(URI.create("http://localhost/")));
        assertTrue(defaultHttp.allows(URI.create("http://LOCALHOST:80/page")));
    }
}
