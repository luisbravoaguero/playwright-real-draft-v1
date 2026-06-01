package com.mapfre.api;

import com.google.gson.JsonElement;
import com.google.gson.JsonParser;
import com.mapfre.exceptions.AssertExceptions;
import com.microsoft.playwright.APIResponse;

public final class ApiResponseAssertions {
    private ApiResponseAssertions() {}

    public static void assertStatus(APIResponse response, int expectedStatus) {
        if (response == null) {
            throw new AssertExceptions("No existe una respuesta API almacenada en el escenario");
        }
        int actualStatus = response.status();
        if (actualStatus != expectedStatus) {
            throw new AssertExceptions("Status API esperado " + expectedStatus + " pero fue " + actualStatus
                    + ". Body: " + response.text());
        }
    }

    public static void assertJsonValue(APIResponse response, String jsonPath, String expectedValue) {
        String actualValue = getJsonValue(response, jsonPath);
        if (!expectedValue.equals(actualValue)) {
            throw new AssertExceptions("Valor JSON esperado para '" + jsonPath + "': '" + expectedValue
                    + "' pero fue: '" + actualValue + "'");
        }
    }

    public static String getJsonValue(APIResponse response, String jsonPath) {
        if (response == null) {
            throw new AssertExceptions("No existe una respuesta API almacenada en el escenario");
        }
        JsonElement current = JsonParser.parseString(response.text());
        for (String token : jsonPath.split("\\.")) {
            if (current == null || current.isJsonNull()) {
                throw new AssertExceptions("La ruta JSON no existe: " + jsonPath);
            }

            if (token.matches(".+\\[\\d+]")) {
                String field = token.substring(0, token.indexOf('['));
                int index = Integer.parseInt(token.substring(token.indexOf('[') + 1, token.indexOf(']')));
                current = current.getAsJsonObject().get(field).getAsJsonArray().get(index);
            } else if (token.matches("\\[\\d+]")) {
                int index = Integer.parseInt(token.substring(1, token.length() - 1));
                current = current.getAsJsonArray().get(index);
            } else {
                current = current.getAsJsonObject().get(token);
            }
        }

        if (current == null || current.isJsonNull()) {
            throw new AssertExceptions("La ruta JSON no existe: " + jsonPath);
        }
        return current.isJsonPrimitive() ? current.getAsString() : current.toString();
    }
}
