package com.mapfre.reporting;

import com.aventstack.extentreports.ExtentReports;
import com.aventstack.extentreports.ExtentTest;
import com.aventstack.extentreports.reporter.ExtentSparkReporter;
import com.aventstack.extentreports.reporter.configuration.Theme;
import com.mapfre.config.ConfigManager;

import java.nio.file.Files;
import java.nio.file.Path;

public final class ExtentReportManager {
    private static ExtentReports extent;

    // Scenario/Test for the current thread
    private static final ThreadLocal<ExtentTest> TL_TEST = new ThreadLocal<>();

    // Step node for the current thread (so checkpoints go inside step)
    private static final ThreadLocal<ExtentTest> TL_STEP = new ThreadLocal<>();

    private ExtentReportManager() {}

    public static synchronized void init() {
        if (extent != null) return;

        try {
            Path dir = Path.of("target", "extent-reports");
            Files.createDirectories(dir);

            ExtentSparkReporter spark = new ExtentSparkReporter(dir.resolve("index.html").toString());

            // Visual config
            spark.config().setTheme(Theme.STANDARD);
            spark.config().setDocumentTitle("Reporte de Automatización - MAPFRE");
            spark.config().setReportName("Pruebas Funcionales OIM");
            spark.config().setTimeStampFormat("MMM dd, yyyy HH:mm:ss");

            extent = new ExtentReports();
            extent.attachReporter(spark);

            // Useful metadata
            extent.setSystemInfo("Ambiente", ConfigManager.getEnv());
            extent.setSystemInfo("Navegador", ConfigManager.getBrowser());
            extent.setSystemInfo("Usuario", System.getProperty("user.name"));

        } catch (Exception e) {
            throw new RuntimeException("Error al inicializar ExtentReports", e);
        }
    }

    public static void createTest(String name) {
        init();
        TL_TEST.set(extent.createTest(name));
    }

    /** Returns the scenario/test for this thread. */
    public static ExtentTest test() {
        ExtentTest currentTest = TL_TEST.get();
        if (currentTest == null) {
            throw new IllegalStateException("El test no ha sido iniciado en el ThreadLocal. Revisa tus Hooks/Plugin.");
        }
        return currentTest;
    }

    /** Set the current step node so any log/screenshot goes inside the step. */
    public static void setStepNode(ExtentTest node) {
        TL_STEP.set(node);
    }

    /** Clear current step node at end of step. */
    public static void clearStepNode() {
        TL_STEP.remove();
    }

    /**
     * If we are inside a step, returns step node; otherwise returns scenario/test.
     * This is the key to put checkpoints INSIDE the step.
     */
    public static ExtentTest current() {
        ExtentTest step = TL_STEP.get();
        return (step != null) ? step : test();
    }

    public static synchronized void flush() {
        if (extent != null) {
            extent.flush();
        }
    }

    /** Cleanup ThreadLocals (parallel-safe). */
    public static void clearTest() {
        TL_STEP.remove();
        TL_TEST.remove();
    }
}