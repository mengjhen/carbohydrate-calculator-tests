package com.jennyli.veeva;

import org.junit.jupiter.api.extension.AfterAllCallback;
import org.junit.jupiter.api.extension.ExtensionContext;
import org.junit.jupiter.api.extension.TestWatcher;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

public class TestRunReport implements TestWatcher, AfterAllCallback {
    private static final DateTimeFormatter REPORT_TIMESTAMP =
            DateTimeFormatter.ofPattern("yyyyMMdd-HHmmss-SSS");

    private record TestResult(String name, String status, String screenshotFile) {
        String toHtmlRow() {
            boolean screenshotExists = !screenshotFile.isBlank()
                    && Files.isRegularFile(Path.of("target", "screenshots", screenshotFile));
            String screenshot = !screenshotExists
                    ? "<span class=\"unavailable\">Unavailable</span>"
                    : ("<a href=\"screenshots/%s\" target=\"_blank\">"
                    + "<img src=\"screenshots/%s\" alt=\"Screenshot for %s\" loading=\"lazy\">"
                    + "</a>").formatted(escapeHtml(screenshotFile), escapeHtml(screenshotFile), escapeHtml(name));
            return "<tr><td>%s</td><td class=\"status %s\">%s</td><td>%s</td></tr>\n"
                    .formatted(escapeHtml(name), status.toLowerCase(), escapeHtml(status), screenshot);
        }

        private static String escapeHtml(String value) {
            return value.replace("&", "&amp;")
                    .replace("<", "&lt;")
                    .replace(">", "&gt;")
                    .replace("\"", "&quot;")
                    .replace("'", "&#39;");
        }
    }

    private final List<TestResult> results = new ArrayList<>();

    @Override
    public void testSuccessful(ExtensionContext context) {
        addResult(context, "PASS");
    }

    @Override
    public void testFailed(ExtensionContext context, Throwable cause) {
        addResult(context, "FAIL");
    }

    @Override
    public void testAborted(ExtensionContext context, Throwable cause) {
        addResult(context, "ABORTED");
    }

    private synchronized void addResult(ExtensionContext context, String result) {
        String screenshotFile = context.getTestMethod()
                .map(method -> method.getName() + ".png")
                .orElse("");
        results.add(new TestResult(context.getDisplayName(), result, screenshotFile));
    }

    @Override
    public void afterAll(ExtensionContext context) throws IOException {
        String rows = results.stream()
                .sorted(Comparator.comparing(TestResult::name))
                .map(TestResult::toHtmlRow)
                .collect(Collectors.joining());
        Path target = Files.createDirectories(Path.of("target"));
        String timestamp = LocalDateTime.now().format(REPORT_TIMESTAMP);
        Path report = target.resolve("test-report-" + timestamp + ".html");
        Files.writeString(report, """
                <!doctype html>
                <html lang="en">
                <head>
                <meta charset="utf-8">
                <meta name="viewport" content="width=device-width, initial-scale=1">
                <title>Carbohydrate Calculator Test Report</title>
                <style>
                body { font-family: Arial, sans-serif; margin: 2rem; color: #222; }
                table { border-collapse: collapse; width: 100%%; max-width: 1100px; }
                th, td { border: 1px solid #ccc; padding: 0.75rem; text-align: left; vertical-align: middle; }
                th { background: #f3f4f6; }
                .status { font-weight: bold; }
                .pass { color: #087f23; }
                .fail { color: #b42318; }
                .aborted { color: #9a6700; }
                img { display: block; max-width: 360px; height: auto; border: 1px solid #ddd; }
                img:hover { border-color: #2563eb; }
                .unavailable { color: #666; font-style: italic; }
                </style>
                </head>
                <body>
                <h1>Carbohydrate Calculator Test Report</h1>
                <p>Completed: %s</p>
                <table>
                <thead><tr><th>Test Case Name</th><th>Result</th><th>Screenshot</th></tr></thead>
                <tbody>%s</tbody>
                </table>
                </body>
                </html>
                """.formatted(Instant.now(), rows));
        System.out.println("Test report: " + report.toAbsolutePath());
    }
}
