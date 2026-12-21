package br.com.mgs.ai.browser.engine;

public record NavigationResult(boolean allowed, String message) {

    public static NavigationResult allowed(String message) {
        return new NavigationResult(true, message);
    }

    public static NavigationResult denied(String message) {
        return new NavigationResult(false, message);
    }
}
