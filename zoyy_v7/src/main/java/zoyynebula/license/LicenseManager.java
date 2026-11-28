package zoyynebula.license;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import net.fabricmc.loader.api.FabricLoader;
import zoyynebula.ZoyyNebulaClient;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.security.MessageDigest;
import java.time.Duration;
import java.time.Instant;
import java.util.HexFormat;
import java.util.Properties;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.atomic.AtomicBoolean;

/** Online, one-installation license client. The server is the source of truth for expiry/revocation. */
public final class LicenseManager {
    private static final HttpClient HTTP = HttpClient.newBuilder()
            .connectTimeout(Duration.ofSeconds(8)).followRedirects(HttpClient.Redirect.NEVER).build();
    private static final Path CONFIG_DIR = FabricLoader.getInstance().getConfigDir();
    private static final Path SETTINGS_FILE = CONFIG_DIR.resolve("zoyynebula-license.properties");
    private static final Path STATE_FILE = CONFIG_DIR.resolve("zoyynebula-license.json");
    private static final AtomicBoolean BUSY = new AtomicBoolean(false);

    private static volatile String apiBase = "";
    private static volatile String deviceId = "";
    private static volatile String licenseId = "";
    private static volatile String status = "NOT_ACTIVATED";
    private static volatile String message = "Enter a license key to activate Premium.";
    private static volatile long expiresAt = 0L;
    private static volatile long lastValidatedAt = 0L;

    private LicenseManager() {}

    public static void initialize() {
        loadSettings();
        loadState();
        if (!licenseId.isBlank()) validate(false);
    }

    private static void loadSettings() {
        try {
            Files.createDirectories(CONFIG_DIR);
            Properties p = new Properties();
            if (Files.exists(SETTINGS_FILE)) try (var in = Files.newInputStream(SETTINGS_FILE)) { p.load(in); }
            apiBase = p.getProperty("apiBase", "").trim().replaceAll("/+$", "");
            if (apiBase.startsWith("http://")) {
                ZoyyNebulaClient.LOGGER.warn("License API must use HTTPS; ignoring insecure endpoint");
                apiBase = "";
            }
            if (apiBase.isBlank()) {
                p.setProperty("apiBase", "https://YOUR-LICENSE-SERVER.example.com");
                try (var out = Files.newOutputStream(SETTINGS_FILE)) {
                    p.store(out, "ZOYY NEBULA license server. Replace apiBase with your HTTPS API URL.");
                }
            }
        } catch (IOException e) {
            ZoyyNebulaClient.LOGGER.error("Could not load license settings", e);
        }
    }

    private static synchronized void loadState() {
        try {
            Files.createDirectories(CONFIG_DIR);
            if (Files.exists(STATE_FILE)) {
                JsonObject j = JsonParser.parseString(Files.readString(STATE_FILE)).getAsJsonObject();
                deviceId = j.has("deviceId") ? j.get("deviceId").getAsString() : "";
                licenseId = j.has("licenseId") ? j.get("licenseId").getAsString() : "";
                expiresAt = j.has("expiresAt") ? j.get("expiresAt").getAsLong() : 0L;
                status = j.has("status") ? j.get("status").getAsString() : "NOT_ACTIVATED";
            }
        } catch (Exception e) {
            ZoyyNebulaClient.LOGGER.warn("License state unreadable; creating a new local installation ID", e);
        }
        if (deviceId.isBlank()) deviceId = UUID.randomUUID().toString();
        saveState();
    }

    private static synchronized void saveState() {
        try {
            JsonObject j = new JsonObject();
            j.addProperty("deviceId", deviceId);
            j.addProperty("licenseId", licenseId);
            j.addProperty("expiresAt", expiresAt);
            j.addProperty("status", status);
            Path tmp = STATE_FILE.resolveSibling(STATE_FILE.getFileName() + ".tmp");
            Files.writeString(tmp, j.toString(), StandardCharsets.UTF_8);
            try { Files.move(tmp, STATE_FILE, StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE); }
            catch (IOException ignored) { Files.move(tmp, STATE_FILE, StandardCopyOption.REPLACE_EXISTING); }
        } catch (IOException e) {
            ZoyyNebulaClient.LOGGER.error("Could not save license state", e);
        }
    }

    public static void activate(String key) {
        if (!BUSY.compareAndSet(false, true)) return;
        if (apiBase.isBlank() || apiBase.contains("YOUR-LICENSE-SERVER")) {
            message = "License server belum dikonfigurasi.";
            BUSY.set(false);
            return;
        }
        JsonObject body = new JsonObject();
        body.addProperty("key", key.trim().toUpperCase());
        body.addProperty("deviceId", deviceId);
        post("/api/activate", body).whenComplete((j, error) -> {
            try {
                if (error != null) { status = "OFFLINE"; message = "Tidak dapat menghubungi server lisensi."; return; }
                if (!j.has("ok") || !j.get("ok").getAsBoolean()) {
                    status = "NOT_ACTIVATED";
                    message = j.has("error") ? j.get("error").getAsString() : "Aktivasi ditolak.";
                    return;
                }
                licenseId = j.get("licenseId").getAsString();
                expiresAt = j.get("expiresAt").getAsLong();
                status = "ACTIVE";
                message = "Premium aktif sampai " + Instant.ofEpochMilli(expiresAt);
                lastValidatedAt = System.currentTimeMillis();
                saveState();
            } finally { BUSY.set(false); }
        });
    }

    public static void validate(boolean force) {
        if (licenseId.isBlank() || apiBase.isBlank() || apiBase.contains("YOUR-LICENSE-SERVER")) return;
        long now = System.currentTimeMillis();
        if (!force && now - lastValidatedAt < Duration.ofHours(6).toMillis()) return;
        if (!BUSY.compareAndSet(false, true)) return;
        JsonObject body = new JsonObject();
        body.addProperty("licenseId", licenseId);
        body.addProperty("deviceId", deviceId);
        post("/api/validate", body).whenComplete((j, error) -> {
            try {
                if (error != null) { status = "OFFLINE"; message = "Server tidak dapat dijangkau; Premium belum dapat diverifikasi."; return; }
                lastValidatedAt = System.currentTimeMillis();
                if (j.has("ok") && j.get("ok").getAsBoolean()) {
                    status = "ACTIVE";
                    expiresAt = j.get("expiresAt").getAsLong();
                    message = "Premium aktif sampai " + Instant.ofEpochMilli(expiresAt);
                } else {
                    status = j.has("status") ? j.get("status").getAsString() : "INVALID";
                    message = j.has("error") ? j.get("error").getAsString() : "Lisensi tidak valid.";
                    expiresAt = 0L;
                }
                saveState();
            } finally { BUSY.set(false); }
        });
    }

    private static CompletableFuture<JsonObject> post(String path, JsonObject body) {
        try {
            HttpRequest req = HttpRequest.newBuilder(URI.create(apiBase + path))
                    .timeout(Duration.ofSeconds(12)).header("Content-Type", "application/json")
                    .POST(HttpRequest.BodyPublishers.ofString(body.toString())).build();
            return HTTP.sendAsync(req, HttpResponse.BodyHandlers.ofString())
                    .thenApply(r -> JsonParser.parseString(r.body()).getAsJsonObject());
        } catch (Exception e) {
            return CompletableFuture.failedFuture(e);
        }
    }

    public static boolean isPremium() {
        return "ACTIVE".equals(status) && expiresAt > System.currentTimeMillis();
    }
    public static boolean isBusy() { return BUSY.get(); }
    public static String status() { return status; }
    public static String message() { return message; }
    public static long expiresAt() { return expiresAt; }
    public static String expiryText() { return expiresAt <= 0 ? "-" : Instant.ofEpochMilli(expiresAt).toString(); }
    public static String deviceFingerprint() { return sha256(deviceId).substring(0, 12).toUpperCase(); }
    private static String sha256(String value) {
        try { return HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(value.getBytes(StandardCharsets.UTF_8))); }
        catch (Exception e) { return "unknown"; }
    }
}
