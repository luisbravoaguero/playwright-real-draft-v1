package com.mapfre.playwright.pageobjects.poliza.riesgosgenerales;

import com.mapfre.asserts.ElementAsserts;
import com.mapfre.playwright.pageobjects.BasePage;
import com.microsoft.playwright.Locator;
import com.microsoft.playwright.Page;
import com.microsoft.playwright.options.AriaRole;

public class MenuPrincipalRiesgosGeneralesPage extends BasePage {
    private Locator title;
    private Locator consultaDocumentoRiesgosGeneralesButton;

    public MenuPrincipalRiesgosGeneralesPage(Page page) {
        super(page);
        this.title = page.getByRole(AriaRole.HEADING, new Page.GetByRoleOptions().setName("¿Qué quieres hacer?"));
        this.consultaDocumentoRiesgosGeneralesButton =page.getByText("Consultar documentos de");;
    }
    public void assertLoaded() {
        ElementAsserts.assertVisible(title, "TITULO ¿Qué quieres hacer? DEBE SER VISIBLE");
    }
    public void clickConsultaDocumentoRiesgosGenealesButton() {
        clickAndSync(consultaDocumentoRiesgosGeneralesButton);
    }
}
