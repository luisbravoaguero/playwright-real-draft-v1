package com.mapfre.playwright.pageobjects.constanciasSctrVidaLey.sctr.declaracionSctrGeneral;

import com.mapfre.playwright.pageobjects.BasePage;
import com.mapfre.asserts.ElementAsserts;
import com.mapfre.utils.waits.FirstAppearanceRace;
import com.microsoft.playwright.Locator;
import com.microsoft.playwright.Page;
import com.microsoft.playwright.options.AriaRole;
import com.microsoft.playwright.options.WaitForSelectorState;

import java.util.regex.Pattern;

public class DeclaracionReporteConstacia extends BasePage {
    private final Locator titleReporteConstancia;
    private final Locator numeroConstanciaLabel;
    public DeclaracionReporteConstacia(Page page) {
        super(page);
        this.titleReporteConstancia = page.getByRole(AriaRole.HEADING, new Page.GetByRoleOptions().setName("REPORTE CONSTANCIA").setLevel(2));
        this.numeroConstanciaLabel = page.locator("b").filter(new Locator.FilterOptions().setHasText(Pattern.compile("^Nro\\. MP/")));
    }
    public void assertLoaded() {
        ElementAsserts.assertVisible(titleReporteConstancia, "TITULO Reporte de Constancia DEBE SER VISIBLE");
        ElementAsserts.assertVisible(numeroConstanciaLabel, "El Numero de Constancia DEBE SER VISIBLE");
        log.info("[DECLARACION][NUMERO DE CONSTANCIA]: {}", numeroConstanciaLabel.innerText());
    }

}
