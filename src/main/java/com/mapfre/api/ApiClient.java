package com.mapfre.api;

import com.mapfre.exceptions.FrameworkException;
import com.microsoft.playwright.APIRequestContext;
import com.microsoft.playwright.APIResponse;
import com.microsoft.playwright.options.RequestOptions;

import java.util.Locale;
import java.util.Map;

public class ApiClient {
    public APIResponse send(String method, String endpoint) {
        return send(method, endpoint, null, null);
    }

    public APIResponse send(String method, String endpoint, String body) {
        return send(method, endpoint, body, null);
    }

    public APIResponse send(String method, String endpoint, String body, Map<String, String> headers) {
        RequestOptions options = RequestOptions.create()
                .setTimeout(ApiRequestManager.ApiConfig.getTimeoutMs())
                .setMaxRetries(ApiRequestManager.ApiConfig.getMaxRetries());
        if (body != null && !body.isBlank()) {
            options.setData(body);
        }
        ApiRequestManager.headers().forEach(options::setHeader);
        if (headers != null && !headers.isEmpty()) {
            headers.forEach(options::setHeader);
        }

        APIRequestContext request = ApiRequestManager.request();
        return switch (method.toUpperCase(Locale.ROOT)) {
            case "GET" -> request.get(endpoint, options);
            case "POST" -> request.post(endpoint, options);
            case "PUT" -> request.put(endpoint, options);
            case "PATCH" -> request.patch(endpoint, options);
            case "DELETE" -> request.delete(endpoint, options);
            case "HEAD" -> request.head(endpoint, options);
            default -> throw new FrameworkException("Metodo HTTP no soportado: " + method);
        };
    }
}
