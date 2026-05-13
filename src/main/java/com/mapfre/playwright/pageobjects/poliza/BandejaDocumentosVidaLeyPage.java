package com.mapfre.playwright.pageobjects.poliza;

import com.mapfre.playwright.pageobjects.BasePage;
import com.mapfre.utils.UiSync;
import com.microsoft.playwright.Locator;
import com.microsoft.playwright.Page;
import com.microsoft.playwright.options.AriaRole;

public class BandejaDocumentosVidaLeyPage extends BasePage {

    /* ================= VALIDACIÓN ================= */
    private final Locator tituloBandeja;

    /* ================= LISTADO BASE ================= */
    // Todas las tarjetas de solicitudes
    private final Locator tarjetasSolicitudes;

    public BandejaDocumentosVidaLeyPage(Page page) {
        super(page);

        // Título de la bandeja (ancla de pantalla)
        this.tituloBandeja =
                page.getByRole(
                        AriaRole.HEADING,
                        new Page.GetByRoleOptions().setName("Documentos de Vida Ley")
                );

        //Base de tarjetas (contenedores de cada solicitud)
        this.tarjetasSolicitudes = page.locator("div").filter(new Locator.FilterOptions().setHasText("Nro solicitud"));
    }
    /* ================= ASSERT ================= */
    public void assertEnBandejaDocumentos() {tituloBandeja.waitFor();UiSync.waitForAppIdle(page);}

    /* ================= ACCIÓN PRINCIPAL ================= */
    public void seleccionarSolicitudEnEvaluacionYVerCotizacion() {

        log.info("[VIDA_LEY][BANDEJA] Buscando solicitud con estado SOLICITUD EVALUACION TASA");

        UiSync.waitForAppIdle(page);

        //Tarjeta que contiene el estado requerido
        Locator tarjetaEnEvaluacion =tarjetasSolicitudes.filter(new Locator.FilterOptions().setHasText("SOLICITUD EVALUACION TASA")).first();

        tarjetaEnEvaluacion.waitFor();

        log.info("[VIDA_LEY][BANDEJA] Solicitud en evaluación encontrada");

        //Botón "Ver Cotización" DENTRO de esa tarjeta
        Locator btnVerCotizacion = tarjetaEnEvaluacion.getByText("Ver Cotización");

        btnVerCotizacion.waitFor();
        btnVerCotizacion.scrollIntoViewIfNeeded();
        btnVerCotizacion.click(new Locator.ClickOptions().setForce(true));

        UiSync.waitForAppIdle(page);

        log.info("[VIDA_LEY][BANDEJA] Click en 'Ver Cotización' realizado correctamente");
    }

    public void seleccionarSolicitudAtendidaVerCotizacion() {

        log.info("[VIDA_LEY][BANDEJA] Buscando solicitud con estado SOLICITUD ATENDIDA");

        UiSync.waitForAppIdle(page);

        //Tarjeta que contiene el estado requerido
        Locator tarjetaEnEvaluacion = tarjetasSolicitudes.filter(new Locator.FilterOptions().setHasText("SOLICITUD ATENDIDA")).first();

        tarjetaEnEvaluacion.waitFor();

        log.info("[VIDA_LEY][BANDEJA] SOLICITUD ATENDIDA encontrada");

        //Botón "Ver Cotización" DENTRO de esa tarjeta
        Locator btnVerCotizacion =
                tarjetaEnEvaluacion.getByText("Ver Cotización");

        btnVerCotizacion.waitFor();
        btnVerCotizacion.scrollIntoViewIfNeeded();

        btnVerCotizacion.click(new Locator.ClickOptions().setForce(true));

        UiSync.waitForAppIdle(page);

        log.info("[VIDA_LEY][BANDEJA] Click en 'Ver Cotización' realizado correctamente");
    }
}