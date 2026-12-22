package net.kdt.pojavlaunch.modmanager;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;

/** Minimal HTTP helpers used by the mod manager. */
public final class Http {
    private Http() {}

    public static String MODRINTH = "https://api.modrinth.com/v2";
    public static String CURSEFORGE = "https://api.curseforge.com/v1";
    private static final String UA = "AmethystMC-ModManager/1.0 (github.com/GordonAlt/Amethyst-Android)";

    public static final class HttpException extends IOException {
        public final int code;
        HttpException(int code, String url) { super("HTTP " + code + " for " + url); this.code = code; }
    }

    public static String get(String url, String apiKey) throws IOException {
        return request("GET", url, null, apiKey);
    }

    public static String post(String url, String json) throws IOException {
        return request("POST", url, json, null);
    }

    private static HttpURLConnection open(String method, String url, String apiKey) throws IOException {
        HttpURLConnection c = (HttpURLConnection) new URL(url).openConnection();
        c.setRequestMethod(method);
        c.setConnectTimeout(15000);
        c.setReadTimeout(30000);
        c.setRequestProperty("User-Agent", UA);
        c.setRequestProperty("Accept", "application/json");
        if (apiKey != null && !apiKey.isEmpty()) c.setRequestProperty("x-api-key", apiKey);
        return c;
    }

    private static String request(String method, String url, String body, String apiKey) throws IOException {
        HttpURLConnection c = open(method, url, apiKey);
        try {
            if (body != null) {
                c.setDoOutput(true);
                c.setRequestProperty("Content-Type", "application/json");
                try (OutputStream os = c.getOutputStream()) { os.write(body.getBytes(StandardCharsets.UTF_8)); }
            }
            int code = c.getResponseCode();
            if (code >= 400) throw new HttpException(code, url);
            try (InputStream in = c.getInputStream()) {
                ByteArrayOutputStream out = new ByteArrayOutputStream();
                byte[] buf = new byte[8192];
                int n;
                while ((n = in.read(buf)) > 0) out.write(buf, 0, n);
                return out.toString("UTF-8");
            }
        } finally {
            c.disconnect();
        }
    }

    public static void download(String url, File dest) throws IOException {
        HttpURLConnection c = open("GET", url, null);
        c.setRequestProperty("Accept", "*/*");
        try {
            int code = c.getResponseCode();
            if (code >= 400) throw new HttpException(code, url);
            try (InputStream in = c.getInputStream(); OutputStream out = new FileOutputStream(dest)) {
                byte[] buf = new byte[65536];
                int n;
                while ((n = in.read(buf)) > 0) out.write(buf, 0, n);
            }
        } finally {
            c.disconnect();
        }
    }

    public static String sha1(File f) throws IOException {
        try (InputStream in = new FileInputStream(f)) {
            MessageDigest md = MessageDigest.getInstance("SHA-1");
            byte[] buf = new byte[65536];
            int n;
            while ((n = in.read(buf)) > 0) md.update(buf, 0, n);
            StringBuilder sb = new StringBuilder();
            for (byte b : md.digest()) sb.append(String.format("%02x", b));
            return sb.toString();
        } catch (java.security.NoSuchAlgorithmException e) {
            throw new IOException(e);
        }
    }
}
