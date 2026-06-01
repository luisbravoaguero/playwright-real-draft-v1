package com.mapfre.test.stepdefinitions.api;

import com.mapfre.api.ApiClient;
import com.mapfre.api.ApiRequestManager;
import com.mapfre.api.ApiResponseAssertions;
import com.mapfre.test.hooks.ScenarioContext;
import com.microsoft.playwright.APIResponse;
import io.cucumber.datatable.DataTable;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;

import java.util.LinkedHashMap;
import java.util.Map;

public class ApiSteps {
    private static final String LAST_API_RESPONSE = "lastApiResponse";

    private final ApiClient apiClient;
    private final ScenarioContext scenarioContext;

    public ApiSteps(ScenarioContext scenarioContext) {
        this.scenarioContext = scenarioContext;
        this.apiClient = new ApiClient();
    }

    @Given("el servicio API base esta configurado")
    public void elServicioApiBaseEstaConfigurado() {
        ApiRequestManager.init();
    }

    @Given("el servicio API base es {string}")
    public void elServicioApiBaseEs(String baseUrl) {
        ApiRequestManager.init(scenarioContext.resolvePlaceholders(baseUrl));
    }

    @Given("agrego el header API {string} con valor {string}")
    public void agregoElHeaderApiConValor(String name, String value) {
        ApiRequestManager.setHeader(name, scenarioContext.resolvePlaceholders(value));
    }

    @Given("limpio los headers API del escenario")
    public void limpioLosHeadersApiDelEscenario() {
        ApiRequestManager.clearHeaders();
    }

    @Given("genero datos con el flujo API:")
    public void generoDatosConElFlujoApi(DataTable dataTable) {
        for (Map<String, String> row : dataTable.asMaps()) {
            String alias = value(row, "alias");
            String method = required(row, "method");
            String endpoint = scenarioContext.resolvePlaceholders(required(row, "endpoint"));
            String body = optionalResolved(row, "body");
            Map<String, String> headers = parseHeaders(optionalResolved(row, "headers"));

            APIResponse response = apiClient.send(method, endpoint, body, headers);
            scenarioContext.put(LAST_API_RESPONSE, response);
            if (!alias.isBlank()) {
                scenarioContext.put(alias + ".response", response);
                scenarioContext.put(alias + ".body", response.text());
            }

            String expectedStatus = value(row, "status");
            if (!expectedStatus.isBlank()) {
                ApiResponseAssertions.assertStatus(response, Integer.parseInt(expectedStatus));
            }

            saveJsonValues(response, value(row, "save"));
        }
    }

    @When("envio una solicitud API {word} a {string}")
    public void envioUnaSolicitudApiA(String method, String endpoint) {
        APIResponse response = apiClient.send(method, scenarioContext.resolvePlaceholders(endpoint));
        scenarioContext.put(LAST_API_RESPONSE, response);
    }

    @When("envio una solicitud API {word} a {string} con body:")
    public void envioUnaSolicitudApiAConBody(String method, String endpoint, String body) {
        APIResponse response = apiClient.send(
                method,
                scenarioContext.resolvePlaceholders(endpoint),
                scenarioContext.resolvePlaceholders(body)
        );
        scenarioContext.put(LAST_API_RESPONSE, response);
    }

    @Then("la respuesta API debe tener codigo {int}")
    public void laRespuestaApiDebeTenerCodigo(int expectedStatus) {
        ApiResponseAssertions.assertStatus(lastResponse(), expectedStatus);
    }

    @Then("el campo JSON {string} de la respuesta API debe ser {string}")
    public void elCampoJsonDeLaRespuestaApiDebeSer(String jsonPath, String expectedValue) {
        ApiResponseAssertions.assertJsonValue(
                lastResponse(),
                jsonPath,
                scenarioContext.resolvePlaceholders(expectedValue)
        );
    }

    @Then("guardo el campo JSON {string} de la respuesta API como {string}")
    public void guardoElCampoJsonDeLaRespuestaApiComo(String jsonPath, String contextKey) {
        scenarioContext.put(contextKey, ApiResponseAssertions.getJsonValue(lastResponse(), jsonPath));
    }

    private APIResponse lastResponse() {
        return scenarioContext.get(LAST_API_RESPONSE, APIResponse.class);
    }

    private void saveJsonValues(APIResponse response, String saveExpression) {
        if (saveExpression.isBlank()) {
            return;
        }
        for (String assignment : saveExpression.split(";")) {
            if (assignment.isBlank()) {
                continue;
            }
            String[] parts = assignment.split("=", 2);
            if (parts.length != 2 || parts[0].isBlank() || parts[1].isBlank()) {
                throw new IllegalArgumentException("Formato invalido en columna save. Use clave=json.path: " + assignment);
            }
            scenarioContext.put(parts[0].trim(), ApiResponseAssertions.getJsonValue(response, parts[1].trim()));
        }
    }

    private Map<String, String> parseHeaders(String headersExpression) {
        Map<String, String> headers = new LinkedHashMap<>();
        if (headersExpression.isBlank()) {
            return headers;
        }
        for (String assignment : headersExpression.split(";")) {
            if (assignment.isBlank()) {
                continue;
            }
            String[] parts = assignment.split("=", 2);
            if (parts.length != 2 || parts[0].isBlank()) {
                throw new IllegalArgumentException("Formato invalido en columna headers. Use Header=valor: " + assignment);
            }
            headers.put(parts[0].trim(), parts[1].trim());
        }
        return headers;
    }

    private String optionalResolved(Map<String, String> row, String key) {
        return scenarioContext.resolvePlaceholders(value(row, key));
    }

    private String required(Map<String, String> row, String key) {
        String value = value(row, key);
        if (value.isBlank()) {
            throw new IllegalArgumentException("La columna '" + key + "' es obligatoria para el flujo API");
        }
        return value;
    }

    private String value(Map<String, String> row, String key) {
        String value = row.get(key);
        return value == null ? "" : value.trim();
    }
}
