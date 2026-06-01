package com.mapfre.test.stepdefinitions.poliza.soat;

import com.mapfre.playwright.pageobjects.poliza.soat.DocumentoSoatPage;
import com.mapfre.playwright.pageobjects.poliza.soat.PolizaSoatPage;
import com.mapfre.test.hooks.PageProvider;
import com.mapfre.test.hooks.ScenarioContext;
import io.cucumber.java.en.And;
import io.cucumber.java.en.Then;

public class DescargaSoatSteps {
    private final PolizaSoatPage polizaSoatPage;
    private final DocumentoSoatPage documentoSoatPage;
    private final ScenarioContext scenarioContext;

    public DescargaSoatSteps(PageProvider pageProvider, ScenarioContext scenarioContext) {
        this.polizaSoatPage = new PolizaSoatPage(pageProvider.get());
        this.documentoSoatPage = new DocumentoSoatPage(pageProvider.get());
        this.scenarioContext = scenarioContext;
    }

    @And("en la pagina Soat selecciona la opcion Consulta documentos de Soat")
    public void enLaPaginaSoatSeleccionaLaOpcionConsultaDocumentosDeSoat() {
        polizaSoatPage.assertLoaded();
        polizaSoatPage.clickConsultaDocSoatButton();
    }

    @And("en la pagina Documentos SOAT ingresa el numero de poliza {string} con estado activo")
    public void enLaPaginaDocumentosSOATIngresaElNumeroDePolizaConEstadoActivo(String numero_poliza) {
        documentoSoatPage.assertLoaded();
        documentoSoatPage.filterActivePoliza(scenarioContext.resolvePlaceholders(numero_poliza));
        documentoSoatPage.processAndAssertSuccess(10_000,500);
    }

    @And("en la pagina Documentos SOAT seleccionamos la opcion descargar pdf de la poliza mostrada")
    public void enLaPaginaDocumentosSOATSeleccionamosLaOpcionDescargarPdfDeLaPolizaMostrada() {
        documentoSoatPage.clickAccionesButton();
    }

    @Then("visualiza la poliza descargada en pdf")
    public void visualizaLaPolizaDescargadaEnPdf() {
        documentoSoatPage.downloadPdfOrThrow();
    }

}
