package com.pharmatrack.automation.listeners;

import com.pharmatrack.automation.config.ConfigReader;
import com.pharmatrack.automation.driver.DriverFactory;
import org.openqa.selenium.OutputType;
import org.openqa.selenium.TakesScreenshot;
import org.openqa.selenium.WebDriver;
import org.testng.*;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class TestExecutionListener implements ITestListener, ISuiteListener {

    private static final DateTimeFormatter TS_FMT = DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss");
    private static final List<TestRecord> RECORDS = Collections.synchronizedList(new ArrayList<>());

    @Override
    public void onStart(ISuite suite) {
        RECORDS.clear();
        AppServerManager.ensureRunning();
    }

    @Override
    public void onFinish(ISuite suite) {
        writeSummaryReport(suite.getName());
        AppServerManager.stopIfStarted();
    }

    @Override
    public void onTestSuccess(ITestResult result) {
        RECORDS.add(new TestRecord(result, "PASSED", null));
    }

    @Override
    public void onTestFailure(ITestResult result) {
        String screenshotPath = captureScreenshot(result.getMethod().getMethodName());
        WebDriver driver = DriverFactory.getDriver();
        if (driver != null) {
            try {
                driver.manage().logs().get(org.openqa.selenium.logging.LogType.BROWSER).getAll()
                        .forEach(entry -> System.err.println("[BROWSER " + entry.getLevel() + "] " + entry.getMessage()));
            } catch (Exception ignored) {
            }
        }
        RECORDS.add(new TestRecord(result, "FAILED", screenshotPath));
    }

    @Override
    public void onTestSkipped(ITestResult result) {
        RECORDS.add(new TestRecord(result, "SKIPPED", null));
    }

    public static String captureScreenshot(String testName) {
        WebDriver driver = DriverFactory.getDriver();
        if (driver == null) {
            return null;
        }
        try {
            Path dir = Paths.get(ConfigReader.screenshotDir());
            Files.createDirectories(dir);
            String fileName = testName + "_" + LocalDateTime.now().format(TS_FMT) + ".png";
            Path target = dir.resolve(fileName);
            byte[] png = ((TakesScreenshot) driver).getScreenshotAs(OutputType.BYTES);
            Files.write(target, png);
            return target.toString();
        } catch (Exception e) {
            return null;
        }
    }

    private void writeSummaryReport(String suiteName) {
        List<TestRecord> snapshot;
        synchronized (RECORDS) {
            snapshot = new ArrayList<>(RECORDS);
        }
        long passed = snapshot.stream().filter(r -> "PASSED".equals(r.status)).count();
        long failed = snapshot.stream().filter(r -> "FAILED".equals(r.status)).count();
        long skipped = snapshot.stream().filter(r -> "SKIPPED".equals(r.status)).count();

        StringBuilder html = new StringBuilder();
        html.append("<!DOCTYPE html><html><head><meta charset='UTF-8'>")
                .append("<title>PharmaTrack Automation Report</title>")
                .append("<style>body{font-family:Segoe UI,Arial,sans-serif;margin:2rem;background:#f8fafc;color:#1e293b;}")
                .append(".summary{display:flex;gap:1rem;margin-bottom:1.5rem;}")
                .append(".card{background:#fff;border:1px solid #e2e8f0;border-radius:8px;padding:1rem 1.25rem;min-width:130px;}")
                .append("table{width:100%;border-collapse:collapse;background:#fff;border:1px solid #e2e8f0;}")
                .append("th,td{padding:.65rem .8rem;border-bottom:1px solid #e2e8f0;text-align:left;font-size:.9rem;}")
                .append("th{background:#f1f5f9;}")
                .append(".PASSED{color:#166534;font-weight:600;}.FAILED{color:#991b1b;font-weight:600;}.SKIPPED{color:#92400e;font-weight:600;}")
                .append("</style></head><body>")
                .append("<h2>Automation Execution Summary - ").append(escape(suiteName)).append("</h2>")
                .append("<div class='summary'>")
                .append("<div class='card'><div>Total</div><strong>").append(snapshot.size()).append("</strong></div>")
                .append("<div class='card'><div>Passed</div><strong class='PASSED'>").append(passed).append("</strong></div>")
                .append("<div class='card'><div>Failed</div><strong class='FAILED'>").append(failed).append("</strong></div>")
                .append("<div class='card'><div>Skipped</div><strong class='SKIPPED'>").append(skipped).append("</strong></div>")
                .append("</div><table><thead><tr><th>Test</th><th>Class</th><th>Status</th><th>Duration (ms)</th><th>Details / Screenshot</th></tr></thead><tbody>");

        for (TestRecord r : snapshot) {
            html.append("<tr><td>").append(escape(r.name)).append("</td>")
                    .append("<td>").append(escape(r.className)).append("</td>")
                    .append("<td class='").append(r.status).append("'>").append(r.status).append("</td>")
                    .append("<td>").append(r.durationMs).append("</td>")
                    .append("<td>").append(escape(r.screenshotPath != null ? r.screenshotPath : r.errorMessage)).append("</td></tr>");
        }
        html.append("</tbody></table></body></html>");

        try {
            Path dir = Paths.get(ConfigReader.reportDir());
            Files.createDirectories(dir);
            Files.writeString(dir.resolve("automation-summary.html"), html.toString(), StandardCharsets.UTF_8);
        } catch (IOException ignored) {
        }
    }

    private String escape(String text) {
        if (text == null) return "";
        return text.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;");
    }

    private static class TestRecord {
        final String name;
        final String className;
        final String status;
        final long durationMs;
        final String screenshotPath;
        final String errorMessage;

        TestRecord(ITestResult result, String status, String screenshotPath) {
            this.name = result.getMethod().getMethodName();
            this.className = result.getTestClass().getRealClass().getSimpleName();
            this.status = status;
            this.durationMs = Math.max(0, result.getEndMillis() - result.getStartMillis());
            this.screenshotPath = screenshotPath;
            this.errorMessage = result.getThrowable() != null ? result.getThrowable().getMessage() : "";
        }
    }
}
