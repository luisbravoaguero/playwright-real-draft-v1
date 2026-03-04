package com.mapfre.playwright.pageobjects.poliza.sctr;

import com.mapfre.asserts.ElementAsserts;
import com.mapfre.playwright.pageobjects.BasePage;
import com.microsoft.playwright.Locator;
import com.microsoft.playwright.Page;
import com.microsoft.playwright.options.AriaRole;

public class PolizaSctrPage extends BasePage {
    private final Locator title;
    private final Locator verDocumentosSctrButton;
    private final Locator emitirSctrPeriodoRegularButton;

    public PolizaSctrPage(Page page) {
        super(page);
        this.title = page.getByRole(AriaRole.HEADING, new Page.GetByRoleOptions().setName("¿Qué quieres hacer?"));
        this.verDocumentosSctrButton = page.getByText("Ver documentos SCTR / EMISIÓN");
        this.emitirSctrPeriodoRegularButton = page.getByText("Emitir SCTR periodo regular");
    }

    public void assertLoaded() {
        ElementAsserts.assertVisible(title, "TITULO ¿Qué quieres hacer? DEBE SER VISIBLE");
    }

    public void clickVerDocumentosSctrButton(){
        clickAndSync(verDocumentosSctrButton);
    }
    public void clickEmitirSctrPeriodoRegularButton(){
        clickAndSync(emitirSctrPeriodoRegularButton);
    }
}
