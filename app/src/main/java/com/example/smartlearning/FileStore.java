package com.example.smartlearning;

import android.content.Context;
import android.util.Log;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public final class FileStore {
    private static final String TAG = "FileStore";

    public static final String QA_FILE    = "qa_log.txt";
    public static final String LOGIN_FILE = "login_log.txt";
    private static final String USERS_FILE = "users.tsv";

    private FileStore() {}

    private static File dir(Context ctx) {
        File d = new File(ctx.getFilesDir(), "store");
        if (!d.exists() && !d.mkdirs()) {
            Log.w(TAG, "Ne mogu kreirati dir: " + d);
        }
        return d;
    }

    private static File file(Context ctx, String name) {
        return new File(dir(ctx), name);
    }

    public static String absolutePath(Context ctx, String fileName) {
        return file(ctx, fileName).getAbsolutePath();
    }

    public static void appendLine(Context ctx, String fileName, String line) {
        File f = file(ctx, fileName);
        try (FileWriter fw = new FileWriter(f, true);
             BufferedWriter bw = new BufferedWriter(fw);
             PrintWriter out = new PrintWriter(bw)) {
            out.println(line);
        } catch (IOException e) {
            Log.e(TAG, "appendLine failed for " + f, e);
        }
    }

    public static List<String> readAll(Context ctx, String fileName) {
        File f = file(ctx, fileName);
        if (!f.exists()) return Collections.emptyList();
        List<String> lines = new ArrayList<>();
        try (BufferedReader br = new BufferedReader(new FileReader(f))) {
            String s;
            while ((s = br.readLine()) != null) lines.add(s);
        } catch (IOException e) {
            Log.e(TAG, "readAll failed for " + f, e);
        }
        return lines;
    }

    // --- login log (opciono) ---
    public static void logLogin(Context ctx, String username, boolean success) {
        String line = System.currentTimeMillis() + " | " + username + " | " + (success ? "OK" : "FAIL");
        appendLine(ctx, LOGIN_FILE, line);
    }

    // ============================
    //    USER MANAGEMENT (TSV)
    // ============================
    private static Map<String, String> readUsers(Context ctx) {
        Map<String, String> map = new HashMap<>();
        File f = file(ctx, USERS_FILE);
        if (!f.exists()) return map;

        try (BufferedReader br = new BufferedReader(new FileReader(f))) {
            String s;
            while ((s = br.readLine()) != null) {
                if (s.trim().isEmpty()) continue;
                String[] parts = s.split("\t", 2);
                if (parts.length == 2) {
                    String u = parts[0];
                    String h = parts[1];
                    map.put(u, h);
                }
            }
        } catch (IOException e) {
            Log.e(TAG, "readUsers failed", e);
        }
        return map;
    }

    private static String sha256(String s) {
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            byte[] dig = md.digest(s.getBytes(StandardCharsets.UTF_8));
            StringBuilder sb = new StringBuilder(dig.length * 2);
            for (byte b : dig) {
                String hx = Integer.toHexString(b & 0xff);
                if (hx.length() == 1) sb.append('0');
                sb.append(hx);
            }
            return sb.toString();
        } catch (NoSuchAlgorithmException e) {
            // fallback (ne bi trebalo da se desi)
            return s;
        }
    }

    private static boolean isValidUsername(String u) {
        if (u == null) return false;
        u = u.trim();
        if (u.isEmpty()) return false;
        // zabranimo whitespace i tab da ne kvari TSV
        return !u.contains("\t") && !u.contains("\n") && !u.contains("\r");
    }

    // --- API koje zovu tvoji fragmenti ---
    public static boolean userExists(Context ctx, String username) {
        if (!isValidUsername(username)) return false;
        return readUsers(ctx).containsKey(username.trim());
    }

    public static boolean addUser(Context ctx, String username, String password) {
        if (!isValidUsername(username) || password == null) return false;
        username = username.trim();

        Map<String, String> users = readUsers(ctx);
        if (users.containsKey(username)) return false; // već postoji

        String hash = sha256(password);

        File f = file(ctx, USERS_FILE);
        try (FileWriter fw = new FileWriter(f, true);
             BufferedWriter bw = new BufferedWriter(fw);
             PrintWriter out = new PrintWriter(bw)) {
            out.println(username + "\t" + hash);
            return true;
        } catch (IOException e) {
            Log.e(TAG, "addUser failed", e);
            return false;
        }
    }

    public static boolean validateUser(Context ctx, String username, String password) {
        if (!isValidUsername(username) || password == null) return false;
        username = username.trim();
        String stored = readUsers(ctx).get(username);
        if (stored == null) return false;
        return stored.equals(sha256(password));
    }
}
