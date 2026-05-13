package com.mapfre.playwright.pageobjects.constanciasSctrVidaLey.sctr.declaracionSctrGeneral;

import com.mapfre.asserts.ElementAsserts;
import com.mapfre.playwright.pageobjects.BasePage;
import com.mapfre.utils.waits.FirstAppearanceRace;
import com.microsoft.playwright.Locator;
import com.microsoft.playwright.Page;
import com.microsoft.playwright.options.AriaRole;
import com.microsoft.playwright.options.WaitForSelectorState;
import java.util.regex.Pattern;

public class PerfilClientePage extends BasePage {
    private final Locator title;
    private final Locator filasAplicaciones;
    private final Locator saludNoDeclarada;
    private final Locator panelHeaderAplicacionesButton;
    private final Locator panelFooterAplicacionesButton;
    private final Locator declararButton;
    //private final Locator modalRecibosPendientes;
    private final Locator aceptarModalButton;
    private final Locator headerDeclaracion;
    private final Locator resultadoModalMensajeError;
    private final Locator checkBoxConstanciaManual;
    private final Locator constanciaManualButton;
    private final Locator generarNuevaConstanciaModal;
    public PerfilClientePage(Page page) {
        super(page);
        this.title = page.getByRole(AriaRole.HEADING, new Page.GetByRoleOptions().setName("Perfil Cliente"));
        this.filasAplicaciones = page.locator("div.col-md-12.g-list-sm");
        this.saludNoDeclarada = page.locator("ul:has-text('SALUD'):has-text('NO DECLARADA')").locator("li:has-text('SALUD')").locator("input[type='checkbox']").first();
        this.panelHeaderAplicacionesButton = page.getByRole(AriaRole.BUTTON, new Page.GetByRoleOptions().setName(Pattern.compile("Colectivo Asegurado")));
        this.panelFooterAplicacionesButton = page.locator("div.gnSecResultsFixed.gBgcGray5.show");
        this.declararButton = page.getByRole(AriaRole.LINK, new Page.GetByRoleOptions().setName("Declarar"));
        //this.modalRecibosPendientes = page.locator("div.mat-mdc-dialog-surface");
        this.aceptarModalButton = page.getByRole(AriaRole.BUTTON, new Page.GetByRoleOptions().setName("Aceptar"));
        this.headerDeclaracion = page.getByRole(AriaRole.HEADING, new Page.GetByRoleOptions().setName("Declaración"));
        this.resultadoModalMensajeError = page.locator("div.swal2-popup.swal2-icon-error[role='dialog']");
        this.checkBoxConstanciaManual = page.getByRole(AriaRole.BUTTON, new Page.GetByRoleOptions().setName(Pattern.compile("Colectivo Asegurado:"))).getByLabel("");
        this.constanciaManualButton = page.getByRole(AriaRole.LINK, new Page.GetByRoleOptions().setName("Constancia manual"));
        this.generarNuevaConstanciaModal = page.locator("mat-dialog-container:has-text('Generar Nueva Constancia Manual')");
        //this.generarNuevaConstanciaModal = page.locator("mat-dialog-container:has(h2 >> text='Generar Nueva Constancia Manual')");

    }

    public void assertLoaded() {
        ElementAsserts.assertVisible(title, "TITULO Perfil Cliente DEBE SER VISIBLE");
    }
    public void seleccionarAplicacionConEstadoNoDeclaradaCheckBox() {
        panelHeaderAplicacionesButton.click();
        filasAplicaciones.first().waitFor(new Locator.WaitForOptions().setState(WaitForSelectorState.VISIBLE));
        if(saludNoDeclarada.isChecked()){
            System.out.println("El checkbox de salud con estado NO DECLARADA ya está seleccionado");
        }else{
            clickAndSync(saludNoDeclarada);
        }
        log.info("[DECLARACION][PERFIL_CLIENTE] Aplicación con estado NO DECLARADA seleccionado");

    }

    public void seleccionarDeclararAplicacionButton() {
        clickAndSync(panelFooterAplicacionesButton);
        clickAndSync(declararButton);
        log.info("[DECLARACION - INCLUSION - CONSTANCIA MANUAL][APLICACIONES] Botón declarar seleccionado");
    }

    public void processAndAssertSuccessRecibosPendientes(long timeoutMs, long quietMs) {
        var result = FirstAppearanceRace.waitForFirst(
                page,
                null,               // action (coloca null si la accion click fue realizada)
                resultadoModalMensajeError,
                aceptarModalButton,
                null,       // coloca null si el mensaje del error esta en resultadoNoEncontradoMensaje
                timeoutMs,
                quietMs,                 // quietMs (stability)
                150                      // pollMs
        );

        if (result.outcome() == FirstAppearanceRace.Outcome.ERROR) {
            ElementAsserts.assertUIMessage("Proceso falló. UI error: " + resultadoModalMensajeError.innerText()+ result.errorMessage()
                    + " (después de " + result.elapsedMs() + " ms)");
        }

        if (result.outcome() == FirstAppearanceRace.Outcome.TIMEOUT) {
            ElementAsserts.assertUIMessage("Error de timeout ni SUCCESS or ERROR encontrado, Apareció dentro de " + timeoutMs
                    + " ms (después de" + result.elapsedMs() + " ms).");
        }
        log.info("[DECLARACION - INCLUSION - CONSTANCIA MANUAL][MODAL_RECIBOS] Modal de recibos procesado exitosamente");
    }

    public void clickAceptarRecibosPendientesButton() {
        clickAndSync(aceptarModalButton);
        log.info("[DECLARACION - INCLUSION - CONSTANCIA MANUAL][MODAL_RECIBOS] Modal de recibos pendientes aceptado");
    }

    public void processAndAssertSuccessDeclaracionButton(long timeoutMs, long quietMs) {
        var result = FirstAppearanceRace.waitForFirst(
                page,
                null,               // action (coloca null si la accion click fue realizada)
                resultadoModalMensajeError,
                headerDeclaracion,
                null,       // coloca null si el mensaje del error esta en resultadoNoEncontradoMensaje
                timeoutMs,
                quietMs,                 // quietMs (stability)
                150                      // pollMs
        );

        if (result.outcome() == FirstAppearanceRace.Outcome.ERROR) {
            ElementAsserts.assertUIMessage("Proceso falló. UI error: " + resultadoModalMensajeError.innerText()+ result.errorMessage()
                    + " (después de " + result.elapsedMs() + " ms)");
        }

        if (result.outcome() == FirstAppearanceRace.Outcome.TIMEOUT) {
            ElementAsserts.assertUIMessage("Error de timeout ni SUCCESS or ERROR encontrado, Apareció dentro de " + timeoutMs
                    + " ms (después de" + result.elapsedMs() + " ms).");
        }
        log.info("[DECLARACION - INCLUSION - CONSTANCIA MANUAL][PERFIL CLIENTE] Pantalla de declaración cargada exitosamente");
    }

    public void activarCheckboxBarraConstaciaManual() {
        clickAndSync(checkBoxConstanciaManual);
        clickAndSync(panelFooterAplicacionesButton);
        log.info("[CONSTANCIA MANUAL][PERFIL CLIENTE] Checkbox para generar constancia manual activado");
    }

    public void processAndAssertSuccessConstanciaManualButton(long timeoutMs, long quietMs) {
        constanciaManualButton.waitFor(new Locator.WaitForOptions().setState(WaitForSelectorState.VISIBLE));
        var result = FirstAppearanceRace.waitForFirst(
                page,
                constanciaManualButton::click,               // action (coloca null si la accion click fue realizada)
                resultadoModalMensajeError,
                generarNuevaConstanciaModal,
                null,       // coloca null si el mensaje del error esta en resultadoNoEncontradoMensaje
                timeoutMs,
                quietMs,                 // quietMs (stability)
                150                      // pollMs
        );

        if (result.outcome() == FirstAppearanceRace.Outcome.ERROR) {
            ElementAsserts.assertUIMessage("Proceso falló. UI error: " + resultadoModalMensajeError.innerText()+ result.errorMessage()
                    + " (después de " + result.elapsedMs() + " ms)");
        }

        if (result.outcome() == FirstAppearanceRace.Outcome.TIMEOUT) {
            ElementAsserts.assertUIMessage("Error de timeout ni SUCCESS or ERROR encontrado, Apareció dentro de " + timeoutMs
                    + " ms (después de" + result.elapsedMs() + " ms).");
        }
        log.info("[CONSTANCIA MANUAL][MODAL_GENERAR_CONSTANCIA] Modal Nueva Constancia Manual visible con exito");
    }
}
