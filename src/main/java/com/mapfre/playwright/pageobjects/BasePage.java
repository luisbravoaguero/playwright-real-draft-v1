package com.mapfre.playwright.pageobjects;

import com.mapfre.asserts.ElementAsserts;
import com.mapfre.config.EnvironmentConfig;
import com.mapfre.exceptions.AssertExceptions;
import com.microsoft.playwright.Locator;
import com.microsoft.playwright.Page;
import com.mapfre.utils.UiSync;
import com.microsoft.playwright.TimeoutError;
import com.microsoft.playwright.options.LoadState;
import com.microsoft.playwright.options.SelectOption;
import com.microsoft.playwright.options.WaitForSelectorState;
import com.microsoft.playwright.options.AriaRole;

import java.util.regex.Pattern;

public abstract class BasePage {
    protected final Page page;

    protected BasePage(Page page) {
        this.page = page;
    }

    protected void waitAppReady() {
        page.waitForLoadState(LoadState.DOMCONTENTLOADED);
        UiSync.waitForAppIdle(this.page);
    }

    public void navigate() {
        page.navigate(EnvironmentConfig.getAppUrl());
        waitAppReady();
    }

    // Use these helpers when an action triggers loading/spinners
    protected void clickAndSync(Locator locator) {
        locator.click();
        UiSync.waitForAppIdle(page);
    }
    protected void fillAndSync(Locator locator, String value) {
        locator.fill(value);
        UiSync.waitForAppIdle(page);
    }
    protected void fillAndBlurSync(Locator locator, String value) {
        locator.fill(value);
        locator.blur();
        UiSync.waitForAppIdle(page);
    }

    protected void fillForceTextAndBlurSync(Locator locator, String value) {
        locator.fill(value);
        locator.blur();
        //page.waitForTimeout(5000);
        //locator.press("Tab");
        UiSync.waitForAppIdle(page);
    }

    protected void pressSequentiallyAndBlurSync(Locator locator, String value) {
        locator.pressSequentially(value);
        locator.blur();
        UiSync.waitForAppIdle(page);
    }
    protected void pressSequentiallyDelayAndSync(Locator locator, String value) {
        locator.pressSequentially(value, new Locator.PressSequentiallyOptions().setDelay(100));
        //locator.blur();
        UiSync.waitForAppIdle(page);
    }

    protected void fillInputIfEmptyAndSync(Locator locator, String inputValue) {
        if (isInputEmpty(locator)) {
            locator.fill(inputValue);
            UiSync.waitForAppIdle(page);
        }
    }

    public void clearAndFill(Locator locator, String inputValue){
        locator.fill("");
        locator.fill(inputValue);
         UiSync.waitForAppIdle(page);
    }

    protected void selectOptionIfEnabledAndSync(Locator locator, String option) {
        if (!isInputDisabled(locator)) {
            locator.selectOption(option);
            UiSync.waitForAppIdle(page);
        }
    }

    protected void fillInputIfEnabledAndSync(Locator locator, String inputValue) {
        if (!isInputDisabled(locator)) {
            locator.fill(inputValue);
            UiSync.waitForAppIdle(page);
        }
    }

    protected void fillReadonlyDate(Locator locator, String date) {
        UiSync.waitForAppIdle(page);
        locator.waitFor(new Locator.WaitForOptions().setState(WaitForSelectorState.VISIBLE));
        locator.evaluate(" (el, dateValue) => {" +
                "  el.value = dateValue;" +
                "  el.dispatchEvent(new Event('input', { bubbles: true }));" +
                "  el.dispatchEvent(new Event('change', { bubbles: true }));" +
                "  el.blur();" +
                "}", date);
    }

    protected void fillDynamicId(Locator idLocator, String idValue, Locator nameLocator) {
        idLocator.fill(idValue);
        idLocator.blur();
        UiSync.waitForAppIdle(this.page);
        if (ElementAsserts.isElementDisabled(nameLocator, 3000)) {
            if (nameLocator.inputValue().isEmpty()) {
                throw new AssertExceptions("ERROR: El campo se deshabilitó pero la base de datos no devolvió ningún nombre.");
            }
            System.out.println("ID existente: Usando datos de sistema para: " + nameLocator.inputValue());
        } else {
            nameLocator.fill("John Doe");
        }
    }
    public void setValueWithJsAndCommit(Locator input, String value) {
        UiSync.waitForAppIdle(page);
        input.evaluate(
                "(el, v) => {" +
                        "const setter = Object.getOwnPropertyDescriptor(HTMLInputElement.prototype, 'value').set;" +
                        "setter.call(el, v);" +
                        "el.dispatchEvent(new Event('input', { bubbles: true }));" +
                        "el.dispatchEvent(new Event('change', { bubbles: true }));" +
                        "el.dispatchEvent(new FocusEvent('blur', { bubbles: true }));" +
                        "}", value
        );
        input.blur();
    }
    public void validateOptionExists(Locator selectorLocator, String value) {
        java.util.regex.Pattern pattern = java.util.regex.Pattern.compile(
                "^\\s*" + java.util.regex.Pattern.quote(value.trim()) + "\\s*$",
                java.util.regex.Pattern.CASE_INSENSITIVE
        );
        Locator targetOption = selectorLocator.locator("option").filter(
                new Locator.FilterOptions().setHasText(pattern)
        );
        ElementAsserts.assertVisible(targetOption, "La validación falló: La opción '" + value + "' no fue encontrada.");
    }

    protected void selectAndSync(Locator locator, String value) {
        //validateOptionExists(locator,value);
        locator.selectOption(value);
        UiSync.waitForAppIdle(page);
    }

    protected void selectIndexOptionAndSync(Locator locator, int index) {
        //validateOptionExists(locator,value);
        locator.selectOption(new SelectOption().setIndex(index));
        UiSync.waitForAppIdle(page);
    }

    protected void scrollIntoView(Locator locator) {
        locator.scrollIntoViewIfNeeded();
    }

    protected void scrollPageBy(int deltaX, int deltaY) {
        page.mouse().wheel(deltaX, deltaY);
    }

    protected void scrollToTop() {
        page.evaluate("() => window.scrollTo(0, 0)");
    }

    protected void scrollToBottom() {
        page.evaluate("() => window.scrollTo(0, document.body.scrollHeight)");
    }

    // Use after navigation or page transition
    public void sync() {
        UiSync.waitForAppIdle(page);
    }


    protected boolean isInputEmpty(Locator locator) {
        locator.waitFor(new Locator.WaitForOptions().setState(WaitForSelectorState.VISIBLE));
        UiSync.waitForAppIdle(page);
        String value = locator.inputValue();
        return value == null || value.trim().isEmpty();
    }

    protected boolean isInputDisabled(Locator locator) {
        // Esperar a que el locator sea visible antes de consultar su estado
        locator.waitFor(new Locator.WaitForOptions().setState(WaitForSelectorState.VISIBLE));
        UiSync.waitForAppIdle(page);

        /*
         * Semántica de los helpers de Playwright:
         * - isEnabled(): devuelve true si el elemento está habilitado (no tiene el atributo disabled
         *   y, en general, acepta interacciones). No cubre el caso de elementos 'readonly'.
         * - isDisabled(): devuelve true si el elemento está deshabilitado (atributo disabled presente
         *   o equivalente en la implementación del navegador/UI).
         * - isEditable(): devuelve true si el elemento puede ser editado por el usuario (no readonly,
         *   y suele implicar que está visible y habilitado). Es el mejor indicador para inputs que
         *   aceptan texto.
         *
         * Nuestro contrato para `isInputDisabled` es sencillo: devolver true cuando el input no sea
         * editable para el usuario (es decir, está deshabilitado o no es editable). Para ello:
         * 1) Si isDisabled() == true -> consideramos el input deshabilitado (true).
         * 2) Si isEnabled() == false -> también lo consideramos deshabilitado (true).
         * 3) Si isEditable() == false -> lo consideramos deshabilitado (true) (por ejemplo readonly).
         * 4) En cualquier otro caso devolvemos false (el input es editable/habilitado).
         *
         * Notas de robustez: cada llamada a Playwright puede lanzar si el locator queda inválido;
         * por eso cada llamada se encierra en try/catch independientes para no abortar la comprobación
         * completa si una llamada falla. Si la comprobación general falla por excepciones (por ejemplo
         * el locator desaparece mientras se evalúa), devolvemos false para no asumir que está
         * deshabilitado silenciosamente; esto evita falsos positivos que podrían bloquear flujos.
         */
        try {
            // Preferimos la comprobación explícita de `isDisabled`
            try {
                if (locator.isDisabled()) return true;
            } catch (Exception ignored) {}

            // Si no está marcado como "disabled", pero no está habilitado, lo tratamos como deshabilitado
            try {
                if (!locator.isEnabled()) return true;
            } catch (Exception ignored) {}

            // Finalmente, si no es editable (por ejemplo readonly), consideramos que está deshabilitado
            try {
                if (!locator.isEditable()) return true;
            } catch (Exception ignored) {}

            return false;
        } catch (Exception e) {
            // Si algo falla al evaluar el locator (p. ej. vida del DOM), no asumimos que está deshabilitado.
            return false;
        }
    }

    public void closeIfPresent(Locator modal, Locator closeButton, int appearTimeoutMs) {
          try{
            ElementAsserts.becomesVisible(modal,appearTimeoutMs);
            closeButton.click();
            ElementAsserts.becomesHidden(modal,appearTimeoutMs);
            UiSync.waitForAppIdle(page);

        } catch (AssertionError ignored) {
            // Modal didn't appear within the small window — continue
        } catch (RuntimeException ignored) {
            // Covers page/frame/locator lifecycle changes — continue non-failing
        }
    }

    public void closeIfPresentButton(Locator closeButton, int appearTimeoutMs) {
        try{

            closeButton.click();
            ElementAsserts.becomesHidden(closeButton,appearTimeoutMs);
            UiSync.waitForAppIdle(page);

        } catch (AssertionError ignored) {
            // Modal didn't appear within the small window — continue
        } catch (RuntimeException ignored) {
            // Covers page/frame/locator lifecycle changes — continue non-failing
        }
    }

    public void forceTypeTextOnce(Locator input) {
        UiSync.waitForAppIdle(page);
        input.waitFor(new Locator.WaitForOptions().setState(WaitForSelectorState.ATTACHED));
        input.evaluate("el => el.setAttribute('type','text')");
    }

    protected boolean closeSwalIfVisible(double timeoutMs) {
        Locator modal = page.locator("div.swal2-popup.swal2-modal[role='dialog']");

        try {
            modal.waitFor(new Locator.WaitForOptions()
                    .setState(WaitForSelectorState.VISIBLE)
                    .setTimeout(timeoutMs));
        } catch (TimeoutError e) {
            return false; // not visible within timeout => nothing to close
        }

        // If it's visible, grab useful text for logs
        String title = safeInnerText(modal.locator("#swal2-title"));
        String msg   = safeInnerText(modal.locator("#swal2-html-container"));

        System.out.println("⚠️ Swal modal detected and will be closed: " + title + " | " + msg);

        // Click OK / Aceptar if present
        Locator okButton = modal.getByRole(AriaRole.BUTTON,
                new Locator.GetByRoleOptions().setName(Pattern.compile("^(OK|Ok|Aceptar|ACEPTAR)$")));

        if (okButton.count() > 0) {
            okButton.first().click();
        } else {
            // Fallback to CSS
            Locator cssOk = modal.locator("button.swal2-confirm");
            if (cssOk.count() > 0) cssOk.first().click();
        }

        // Wait for modal to disappear so it doesn't block next actions
        try {
            modal.waitFor(new Locator.WaitForOptions()
                    .setState(WaitForSelectorState.HIDDEN)
                    .setTimeout(5000));
        } catch (TimeoutError ignored) {
            // Don't fail; at worst the next action will reveal it’s still blocking
        }

        return true;
    }

    private String safeInnerText(Locator loc) {
        try {
            String t = loc.innerText();
            return t == null ? "" : t.replaceAll("\\s+", " ").trim();
        } catch (Exception e) {
            return "";
        }
    }

}
