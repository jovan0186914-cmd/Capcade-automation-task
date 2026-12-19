package com.qaautomation.api;

import java.net.URI;

public final class ApiConfiguration {

    private static final String BASE_URL_PROPERTY = "api.base.url";
    private static final String DEFAULT_BASE_URL = "https://demoqa.com";

    private ApiConfiguration() {
    }

    public static String baseUrl() {
        String baseUrl = System.getProperty(BASE_URL_PROPERTY, DEFAULT_BASE_URL);
        URI uri;
        try {
            uri = URI.create(baseUrl);
        } catch (IllegalArgumentException exception) {
            throw new IllegalArgumentException(
                    "System property '" + BASE_URL_PROPERTY + "' must be a valid HTTP(S) URL.", exception);
        }

        String scheme = uri.getScheme();
        if (uri.getHost() == null
                || scheme == null
                || (!scheme.equalsIgnoreCase("http") && !scheme.equalsIgnoreCase("https"))) {
            throw new IllegalArgumentException(
                    "System property '" + BASE_URL_PROPERTY + "' must be a valid HTTP(S) URL.");
        }

        return baseUrl;
    }
}
