package com.mapfre.asserts;

import com.mapfre.exceptions.AssertExceptions;
import com.microsoft.playwright.Locator;
import com.microsoft.playwright.assertions.LocatorAssertions;
import com.microsoft.playwright.assertions.PlaywrightAssertions;
import java.util.regex.Pattern;
import static com.microsoft.playwright.assertions.PlaywrightAssertions.assertThat;

    /**
     *ElementAsserts no es una Excepción. ElementAsserts es una clase de utilidad (una caja de herramientas) que lanza (throws) excepciones.
     *ElementAsserts: Es una clase que contiene lógica para verificar elementos de la web. Su función es ejecutar la validación y, si falla, crear e iniciar una excepción.
     */

public final class ElementAsserts {
    // Configuración global para todas las aserciones de esta clase
    static {
        // 30 segundos es un estándar robusto
        PlaywrightAssertions.setDefaultAssertionTimeout(30000);
    }

    private ElementAsserts() {}

    public static void assertVisible(Locator locator, String message) {
        try {
            // Playwright hará re-try automático hasta que sea visible o expire el timeout
            assertThat(locator).isVisible();
        } catch (Exception | AssertionError e) {
            // Transformamos el error técnico en una excepción de negocio
            throw new AssertExceptions(message + " - El elemento no se hizo visible.");
        }
    }

        public static void assertContainsText(Locator locator, String text, String message) {
            try {
                assertThat(locator).containsText(text);
            } catch (Exception | AssertionError e) {
                throw new AssertExceptions(message + " - El elemento no contiene el texto: '"+text+"'");
            }
        }

    public static boolean assertVisible(Locator locator, int timeoutMs) {
        try {
            // Usamos assertThat para aprovechar los re-intentos automáticos de Playwright
            // .setVisible(true) asegura que la aserción espere la visibilidad
            assertThat(locator).isVisible(new LocatorAssertions.IsVisibleOptions().setTimeout(timeoutMs));
            return true;
        } catch (AssertionError | Exception e) {
                // Si falla la aserción o hay un timeout, retornamos false en lugar de lanzar excepción
                return false;
            }
        }

        public static boolean becomesVisible(Locator locator, int timeoutMs) {
            try {
                assertThat(locator).isVisible(new LocatorAssertions.IsVisibleOptions().setTimeout(timeoutMs));
                return true;
            } catch (AssertionError | RuntimeException ignored) {
                return false;
            }
        }


    public static boolean becomesHidden(Locator locator, int timeoutMs) {
        try {
            assertThat(locator).isHidden(new LocatorAssertions.IsHiddenOptions().setTimeout(timeoutMs));
            return true;
        } catch (AssertionError | RuntimeException ignored) {
            return false;
        }
    }



        public static void assertHidden(Locator locator, String message) {
        try {
            assertThat(locator).isHidden();
        } catch (Exception | AssertionError e) {
            throw new AssertExceptions(message + " - El elemento debería estar oculto pero permanece visible.");
        }
    }

    public static void assertEnabled(Locator locator, String message) {
        try {
            assertThat(locator).isEnabled();
        } catch (Exception | AssertionError e) {
            throw new AssertExceptions(message + " - El elemento está deshabilitado (Disabled).");
        }
    }

        public static void assertFilled(Locator locator, String message) {
            try {
                assertThat(locator).not().isEmpty();
            } catch (Exception | AssertionError e) {
                throw new AssertExceptions(message + " - El elemento está vacío.");
            }
        }

    public static boolean isElementDisabled(Locator locator, int timeoutMs) {
        try {
           assertThat(locator).isDisabled(new LocatorAssertions.IsDisabledOptions().setTimeout(timeoutMs));
           return true;
        } catch (Exception | AssertionError e) {
           return false;
        }
    }

    public static void assertTextContains(Locator locator, String expectedPart, String message) {
        try {
            assertThat(locator).containsText(expectedPart);
        } catch (Exception | AssertionError e) {
            throw new AssertExceptions(message + " | No se encontró el texto esperado: " + expectedPart);
        }
    }
    public static void fail(String message) {
        throw new AssertExceptions("Error de Negocio: " + message);
    }

    public static void assertVisibileUIMessage(Locator locator, String message) {
        String uiError = locator.innerText().trim();
        throw new AssertExceptions(message + ": " + uiError);
    }
    public static void assertUIMessage(String message) {
        throw new AssertExceptions(message);
    }

        public static void assertTextMatches(
                Locator locator,
                Pattern pattern,
                String message
        ) {
            try {
                assertThat(locator).hasText(pattern);
            } catch (Exception | AssertionError e) {
                throw new AssertExceptions(
                        message + " - El texto de la UI no cumple el patrón esperado: " + pattern.pattern()
                );
            }
        }

    }
