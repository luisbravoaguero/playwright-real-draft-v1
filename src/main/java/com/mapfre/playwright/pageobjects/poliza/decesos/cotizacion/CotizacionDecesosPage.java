package com.mapfre.playwright.pageobjects.poliza.decesos.cotizacion;

import com.mapfre.asserts.ElementAsserts;
import com.mapfre.playwright.pageobjects.BasePage;
import com.microsoft.playwright.Locator;
import com.microsoft.playwright.Page;
import com.microsoft.playwright.options.AriaRole;

public class CotizacionDecesosPage extends BasePage {
    private final Locator productoSelect;
    private final Locator polizaGrupoSelect;
    private final Locator modalidadSelect;
    private final Locator medioPagoSelect;
    private final Locator tipoDocumentoSelect;
    private final Locator numeroDocumentoInput;
    private final Locator estadoCivilSelect;
    private final Locator profesionSelect;
    private final Locator telefonoCasaInput;
    private final Locator telefonoMovilInput;
    private final Locator correoElectronicoInput;
    private final Locator departamentoSelect;
    private final Locator provinciaSelect;
    private final Locator distritoSelect;
    private final Locator tipoViaSelect;
    private final Locator nombreViaInput;
    private final Locator tipoNumeroSelect;
    private final Locator enumeracionInput;
    private final Locator aseguradoEsContratanteCheckBox;
    private final Locator agregarAseguradoButton;
    private final Locator primerAseguradoAgregarButton;
    private final Locator agregarOtroAseguradoButton;
    private final Locator tipoDocumento2Select;
    private final Locator numeroDocumento2Input;
    private final Locator agregarSegundoAseguradoButton;
    private final Locator cotizarButton;
    public CotizacionDecesosPage(Page page) {
        super(page);
        this.productoSelect = page.locator("oim-select[name='nProducto'] select");
        this.polizaGrupoSelect = page.locator("oim-select[name='nPoliza'] select");
        this.modalidadSelect = page.locator("oim-select[name='nModalidad'] select");
        this.medioPagoSelect = page.locator("oim-select[name='nMedioPago'] select");
        this.tipoDocumentoSelect = page.locator("oim-select[name='documentType'] select");
        this.numeroDocumentoInput = page.getByRole(AriaRole.TEXTBOX, new Page.GetByRoleOptions().setName("Número de documento"));
        this.estadoCivilSelect= page.locator("oim-select[name='civilState'] select");
        this.profesionSelect = page.locator("oim-select[name='Profesion'] select");
        this.telefonoCasaInput = page.getByRole(AriaRole.TEXTBOX, new Page.GetByRoleOptions().setName("Teléfono Casa"));
        this.telefonoMovilInput = page.getByRole(AriaRole.TEXTBOX, new Page.GetByRoleOptions().setName("Teléfono móvil"));
        this.correoElectronicoInput = page.getByRole(AriaRole.TEXTBOX, new Page.GetByRoleOptions().setName("Correo electrónico"));
        this.departamentoSelect = page.locator("oim-select[label='Departamento'] select");
        this.provinciaSelect = page.locator("oim-select[label='Provincia'] select");
        this.distritoSelect = page.locator("oim-select[label='Distrito'] select");
        this.tipoViaSelect = page.locator("oim-select[name='Via'] select");
        this.nombreViaInput = page.getByRole(AriaRole.TEXTBOX, new Page.GetByRoleOptions().setName("Nombre vía"));
        this.tipoNumeroSelect = page.locator("oim-select[name='NumberType'] select");
        this.enumeracionInput = page.getByRole(AriaRole.TEXTBOX, new Page.GetByRoleOptions().setName("Enumeración").setExact(true));
        this.aseguradoEsContratanteCheckBox = page.locator(("oim-checkbox[name='mVal'] mat-checkbox"));
        this.agregarAseguradoButton = page.locator("div.g-section-inner a.g-button:has-text('Agregar asegurado')");
        this.primerAseguradoAgregarButton=page.locator("a.g-button:has-text('AGREGAR ASEGURADO')");
        this.agregarOtroAseguradoButton=page.locator("a.g-button.g-button--second-design:has-text('agregar asegurado')");
        this.tipoDocumento2Select=page.locator("oim-select[name='documentType'] select").last();
        this.numeroDocumento2Input=page.locator("input[name='documentNumber']").last();
        this.agregarSegundoAseguradoButton=page.locator("a.g-button.g-button--second-design:has-text('AGREGAR ASEGURADO')").last();
        this.cotizarButton=page.locator("a.g-button.g-button--second-design:has-text('cotizar')");
    }

    public void fillFormDatosPoliza(String producto, String polizagrupo, String modalidad, String mediopago) {
        // Implementar la lógica para llenar el formulario de Datos de la Poliza
        selectAndSync(productoSelect,producto);
        selectAndSync(polizaGrupoSelect,polizagrupo);
        selectAndSync(modalidadSelect,modalidad);
        selectAndSync(medioPagoSelect,mediopago);
    }
    public void fillFormDatosContratante(String tipoDocumento, String numeroDocumento, String estadoCivil, String profesion, String telefonoCasa, String telefonoMovil, String correo, String departamento, String provincia, String distrito, String tipoVia, String nombreVia, String numero, String enumeracion) {
        // Implementar la lógica para llenar el formulario de Datos del Contratante
        selectAndSync(tipoDocumentoSelect, tipoDocumento);
        fillAndBlurSync(numeroDocumentoInput, numeroDocumento);
        waitAppReady();
        if (ElementAsserts.isElementDisabled(estadoCivilSelect,3000)){
            String valor = estadoCivilSelect.inputValue();
            log.info("El campo estado Civil muestra lo siguiente {}", valor);
        } else {
            // Lógica para llenar el campo Estado Civil
            log.info("El campo estado civil está habilitado, se procede a llenarlo con el valor: {}", estadoCivil);
            selectAndSync(estadoCivilSelect,estadoCivil);

        }
        selectAndSync(profesionSelect,profesion);
        clearAndFill(telefonoCasaInput,telefonoCasa);
        clearAndFill(telefonoMovilInput,telefonoMovil);
        clearAndFill(correoElectronicoInput,correo);
        selectAndSync(departamentoSelect, departamento);
        selectAndSync(provinciaSelect, provincia);
        selectAndSync(distritoSelect, distrito);
        selectAndSync(tipoViaSelect, tipoVia);
        clearAndFill(nombreViaInput, nombreVia);
        selectAndSync(tipoNumeroSelect, numero);
        clearAndFill(enumeracionInput, enumeracion);
    }

    public void clickAgregarAsegurado() {
        // Implementar la lógica para hacer clic en el botón "Agregar Asegurado"
        agregarAseguradoButton.scrollIntoViewIfNeeded();
        clickAndSync(agregarAseguradoButton);

    }
    public void clickAseguradoEsContratante() {
        clickAndSync(aseguradoEsContratanteCheckBox);
    }

    public void clickAgregarPrimerAsegurado() {
        primerAseguradoAgregarButton.scrollIntoViewIfNeeded();
        clickAndSync(primerAseguradoAgregarButton);
    }
    public void clickAgregarOtroAsegurado() {
        agregarAseguradoButton.scrollIntoViewIfNeeded();
        clickAndSync(agregarOtroAseguradoButton);
    }
    public void fillFormSegundoAsegurado(String tipoDocumento2, String numeroDocumento2) {
        selectAndSync(tipoDocumento2Select, tipoDocumento2);
        fillAndBlurSync(numeroDocumento2Input, numeroDocumento2);
    }
    public void clickSegundoAseguradoAgregarButton() {
        agregarSegundoAseguradoButton.scrollIntoViewIfNeeded();
        clickAndSync(agregarSegundoAseguradoButton);
    }
    public void clickcotizarButton() {
        cotizarButton.scrollIntoViewIfNeeded();
        clickAndSync(cotizarButton);
    }
}
