package br.com.mgs.ai.browser.engine;

import java.net.URI;
import java.util.Locale;
import java.util.Set;
import java.util.stream.Collectors;

public final class NavigationPolicy {

    private final Set<Origin> allowedOrigins;

    public NavigationPolicy(Set<URI> allowedOrigins) {
        if (allowedOrigins == null || allowedOrigins.isEmpty()) {
            throw new IllegalArgumentException("A política exige ao menos uma origem permitida.");
        }
        this.allowedOrigins = allowedOrigins.stream()
                .map(Origin::from)
                .collect(Collectors.toUnmodifiableSet());
    }

    public boolean allows(URI destination) {
        if (destination == null || destination.getUserInfo() != null) {
            return false;
        }
        try {
            return allowedOrigins.contains(Origin.from(destination));
        } catch (IllegalArgumentException exception) {
            return false;
        }
    }

    public String describe(URI destination) {
        return allows(destination)
                ? "Destino permitido pela política local."
                : "Destino negado pela política local (negação por padrão).";
    }

    private record Origin(String scheme, String host, int port) {

        private static Origin from(URI uri) {
            String scheme = uri.getScheme();
            String host = uri.getHost();
            if (scheme == null || host == null || uri.getUserInfo() != null) {
                throw new IllegalArgumentException("Destino sem esquema ou host válido.");
            }

            String normalizedScheme = scheme.toLowerCase(Locale.ROOT);
            int effectivePort = uri.getPort();
            if (effectivePort == -1) {
                effectivePort = switch (normalizedScheme) {
                    case "http" -> 80;
                    case "https" -> 443;
                    default -> throw new IllegalArgumentException("Esquema não permitido.");
                };
            }
            if (!normalizedScheme.equals("http") && !normalizedScheme.equals("https")) {
                throw new IllegalArgumentException("Esquema não permitido.");
            }
            if (effectivePort < 1 || effectivePort > 65535) {
                throw new IllegalArgumentException("Porta inválida.");
            }
            return new Origin(normalizedScheme, host.toLowerCase(Locale.ROOT), effectivePort);
        }
    }
}
