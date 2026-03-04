package com.mapfre.test.stepdefinitions.poliza;

import com.mapfre.playwright.pageobjects.HomePage;
import com.mapfre.playwright.pageobjects.poliza.PolizaPage;
import com.mapfre.test.hooks.PageProvider;
import io.cucumber.java.en.And;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;

public class PolizaSteps {
    private final PolizaPage polizaPage;
    private final HomePage homePage;
    public PolizaSteps(PageProvider pageProvider) {
        this.polizaPage = new PolizaPage(pageProvider.get());
        this.homePage = new HomePage(pageProvider.get());
    }
    @Then("I should see the poliza page")
    public void iShouldSeeThePolizaPage() {
        polizaPage.assertLoaded();
    }

    @When("I enter to the SCTR sub module")
    public void iEnterToTheSCTRSubModule() {
        polizaPage.clickSctrLink();
    }

    @When("desde la pagina Home selecciona el modulo Polizas")
    public void desdeLaPaginaHomeSeleccionaElModuloPolizas() {
        homePage.assertLoaded();
        homePage.clickPolizaLink();
    }
}
