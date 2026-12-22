package com.pharmatrack.automation.listeners;

import com.pharmatrack.automation.config.ConfigReader;

import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.net.HttpURLConnection;
import java.net.ServerSocket;
import java.net.URI;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;

public final class AppServerManager {

    private static Process managedProcess;

    private AppServerManager() {
    }

    public static synchronized void ensureRunning() {
        String baseUrl = ConfigReader.baseUrl();
        if (isHealthy(baseUrl)) {
            return;
        }
        if (managedProcess != null && managedProcess.isAlive()) {
            waitForHealth(baseUrl, 30);
            return;
        }

        URI uri = URI.create(baseUrl);
        int requestedPort = uri.getPort() > 0 ? uri.getPort() : 8080;
        int port = isPortAvailable(requestedPort) ? requestedPort : findFreePort();
        String targetBaseUrl = "http://localhost:" + port;
        ConfigReader.setRuntimeBaseUrl(targetBaseUrl);

        Path moduleDir = Paths.get("").toAbsolutePath();
        Path rootDir = moduleDir.getFileName().toString().equals("pharmatrack-automation")
                ? moduleDir.getParent()
                : moduleDir;

        Path appJar = rootDir.resolve("pharmatrack-app").resolve("target").resolve("pharmatrack-app-1.0.0.jar");
        List<String> command = new ArrayList<>();

        if (Files.exists(appJar)) {
            command.add("java");
            command.add("-jar");
            command.add(appJar.toString());
            command.add("--server.port=" + port);
        } else {
            boolean isWindows = System.getProperty("os.name").toLowerCase().contains("win");
            Path wrapper = rootDir.resolve(isWindows ? "mvnw.cmd" : "mvnw");
            if (!Files.exists(wrapper)) {
                throw new IllegalStateException("Application is not running at " + baseUrl + " and wrapper was not found at " + wrapper);
            }
            if (isWindows) {
                command.add("cmd");
                command.add("/c");
                command.add(wrapper.toString());
            } else {
                command.add(wrapper.toString());
            }
            command.add("-pl");
            command.add("pharmatrack-app");
            command.add("spring-boot:run");
            command.add("-Dspring-boot.run.arguments=--server.port=" + port);
        }

        try {
            ProcessBuilder pb = new ProcessBuilder(command);
            pb.directory(rootDir.toFile());
            File logFile = moduleDir.resolve("target").resolve("pharmatrack-app-run.log").toFile();
            if (logFile.getParentFile() != null) {
                logFile.getParentFile().mkdirs();
            }
            pb.redirectOutput(logFile);
            pb.redirectErrorStream(true);
            managedProcess = pb.start();
        } catch (IOException e) {
            throw new IllegalStateException("Failed to start PharmaTrack application for automation suite", e);
        }

        if (!waitForHealth(targetBaseUrl, 60)) {
            stopIfStarted();
            throw new IllegalStateException("PharmaTrack application failed to become healthy at " + targetBaseUrl);
        }
    }

    public static synchronized void stopIfStarted() {
        if (managedProcess != null) {
            managedProcess.descendants().forEach(ProcessHandle::destroy);
            managedProcess.destroy();
            managedProcess = null;
        }
    }

    private static boolean isPortAvailable(int port) {
        try (ServerSocket socket = new ServerSocket(port)) {
            socket.setReuseAddress(true);
            return true;
        } catch (IOException e) {
            return false;
        }
    }

    private static int findFreePort() {
        try (ServerSocket socket = new ServerSocket(0)) {
            return socket.getLocalPort();
        } catch (IOException e) {
            throw new IllegalStateException("Unable to allocate a free local port", e);
        }
    }

    private static boolean waitForHealth(String baseUrl, int maxSeconds) {
        long deadline = System.currentTimeMillis() + (maxSeconds * 1000L);
        while (System.currentTimeMillis() < deadline) {
            if (isHealthy(baseUrl)) {
                return true;
            }
            try {
                Thread.sleep(1000);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                return false;
            }
        }
        return false;
    }

    private static boolean isHealthy(String baseUrl) {
        try {
            HttpURLConnection conn = (HttpURLConnection) URI.create(baseUrl + "/api/health").toURL().openConnection();
            conn.setConnectTimeout(1500);
            conn.setReadTimeout(1500);
            conn.setRequestMethod("GET");
            if (conn.getResponseCode() != 200) {
                return false;
            }
            try (InputStream in = conn.getInputStream()) {
                String body = new String(in.readAllBytes(), StandardCharsets.UTF_8);
                return body.contains("PharmaTrack");
            }
        } catch (IOException e) {
            return false;
        }
    }
}
