package com.mapfre.api;

import com.mapfre.config.ConfigManager;
import com.mapfre.exceptions.FrameworkException;
import com.mapfre.playwright.driver.DriverManager;
import com.microsoft.playwright.APIRequest;
import com.microsoft.playwright.APIRequestContext;
import com.microsoft.playwright.Playwright;

import java.util.Collections;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.Map;

public final class ApiRequestManager {
    private static final ThreadLocal<APIRequestContext> TL_REQUEST_CONTEXT = new ThreadLocal<>();
    private static final ThreadLocal<Playwright> TL_API_PLAYWRIGHT = new ThreadLocal<>();
    private static final ThreadLocal<String> TL_BASE_URL = new ThreadLocal<>();
    private static final ThreadLocal<Map<String, String>> TL_HEADERS = ThreadLocal.withInitial(LinkedHashMap::new);

    private ApiRequestManager() {}

    public static void init() {
        init(ApiConfig.getBaseUrl());
    }

    public static void init(String baseUrl) {
        disposeRequestContext();

        Playwright playwright = DriverManager.playwright();
        boolean ownsPlaywright = false;
        if (playwright == null) {
            playwright = Playwright.create();
            ownsPlaywright = true;
        }

        APIRequest.NewContextOptions options = new APIRequest.NewContextOptions()
                .setBaseURL(baseUrl)
                .setTimeout(ApiConfig.getTimeoutMs());

        Map<String, String> headers = ApiConfig.getDefaultHeaders();
        if (!headers.isEmpty()) {
            options.setExtraHTTPHeaders(headers);
        }

        TL_REQUEST_CONTEXT.set(playwright.request().newContext(options));
        TL_BASE_URL.set(baseUrl);
        if (ownsPlaywright) {
            TL_API_PLAYWRIGHT.set(playwright);
        }
    }

    public static APIRequestContext request() {
        APIRequestContext requestContext = TL_REQUEST_CONTEXT.get();
        if (requestContext == null) {
            init();
            requestContext = TL_REQUEST_CONTEXT.get();
        }
        return requestContext;
    }

    public static String baseUrl() {
        String baseUrl = TL_BASE_URL.get();
        return baseUrl == null ? ApiConfig.getBaseUrl() : baseUrl;
    }

    public static void setHeader(String name, String value) {
        TL_HEADERS.get().put(name, value);
    }

    public static Map<String, String> headers() {
        return Collections.unmodifiableMap(TL_HEADERS.get());
    }

    public static void clearHeaders() {
        TL_HEADERS.get().clear();
    }

    public static void cleanup() {
        disposeRequestContext();
        TL_HEADERS.remove();
    }

    private static void disposeRequestContext() {
        APIRequestContext requestContext = TL_REQUEST_CONTEXT.get();
        if (requestContext != null) {
            requestContext.dispose();
        }

        Playwright playwright = TL_API_PLAYWRIGHT.get();
        if (playwright != null) {
            playwright.close();
        }

        TL_REQUEST_CONTEXT.remove();
        TL_API_PLAYWRIGHT.remove();
        TL_BASE_URL.remove();
    }

    public static final class ApiConfig {
        private ApiConfig() {}

        public static String getBaseUrl() {
            String env = ConfigManager.getEnv();
            String key = "api.base.url." + env;
            String baseUrl = ConfigManager.getGlobal(key);
            if (baseUrl == null || baseUrl.isBlank()) {
                throw new FrameworkException("Falta la URL base del API para el entorno. Se esperaba el key: " + key);
            }
            return baseUrl;
        }

        public static double getTimeoutMs() {
            String rawTimeout = ConfigManager.getGlobal("api.timeout.ms");
            if (rawTimeout == null || rawTimeout.isBlank()) {
                return 30000;
            }
            try {
                return Double.parseDouble(rawTimeout);
            } catch (NumberFormatException e) {
                throw new FrameworkException("api.timeout.ms debe ser numerico: " + rawTimeout, e);
            }
        }

        public static int getMaxRetries() {
            String rawRetries = ConfigManager.getGlobal("api.max.retries");
            if (rawRetries == null || rawRetries.isBlank()) {
                return 1;
            }
            try {
                return Integer.parseInt(rawRetries);
            } catch (NumberFormatException e) {
                throw new FrameworkException("api.max.retries debe ser numerico: " + rawRetries, e);
            }
        }

        public static Map<String, String> getDefaultHeaders() {
            Map<String, String> headers = new HashMap<>();
            headers.put("Accept", ConfigManager.getGlobal("api.header.accept") == null
                    ? "application/json"
                    : ConfigManager.getGlobal("api.header.accept"));
            headers.put("Content-Type", ConfigManager.getGlobal("api.header.content-type") == null
                    ? "application/json"
                    : ConfigManager.getGlobal("api.header.content-type"));
            return headers;
        }
    }
}
