package com.mapfre.playwright.pageobjects.poliza.accidentes;

import com.mapfre.asserts.ElementAsserts;
import com.mapfre.playwright.pageobjects.BasePage;
import com.microsoft.playwright.Locator;
import com.microsoft.playwright.Page;
import com.microsoft.playwright.options.AriaRole;

public class MenuPrincipalAccidentesPage extends BasePage {
    private final Locator title;
    private final Locator consultaDocumentoButton;
    public MenuPrincipalAccidentesPage(Page page) {
        super(page);
        this.title = page.getByRole(AriaRole.HEADING, new Page.GetByRoleOptions().setName("¿Qué quieres hacer?"));
        this.consultaDocumentoButton = page.getByText("Consultar documentos de");
    }

    public void assertLoaded() {
        ElementAsserts.assertVisible(title, "TITULO ¿Qué quieres hacer? DEBE SER VISIBLE");
    }
    public void clickConsultaDocumentoButton() {
        clickAndSync(consultaDocumentoButton);
    }
}
