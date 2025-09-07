package com.example.smartlearning.data;

import android.content.Context;
import android.content.SharedPreferences;
import android.text.TextUtils;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.HashSet;
import java.util.Set;

public class UserStore {

    private static final String PREF = "users";
    private static final String KEY_USERS = "users_set";
    private static final String KEY_ACCESSED = "accessed_set";
    private static final String PASS_PREFIX = "pass_";
    private static final String SALT = "SmartLearning!v1";

    public static boolean registerUser(Context ctx, String username, String password) {
        if (TextUtils.isEmpty(username) || TextUtils.isEmpty(password)) return false;
        username = username.trim();
        SharedPreferences sp = ctx.getSharedPreferences(PREF, Context.MODE_PRIVATE);
        Set<String> users = new HashSet<>(sp.getStringSet(KEY_USERS, new HashSet<>()));
        if (users.contains(username)) return false;

        users.add(username);
        SharedPreferences.Editor ed = sp.edit();
        ed.putStringSet(KEY_USERS, users);
        ed.putString(PASS_PREFIX + username, hash(password));
        return ed.commit();
    }

    public static boolean validate(Context ctx, String username, String password) {
        if (TextUtils.isEmpty(username) || TextUtils.isEmpty(password)) return false;
        username = username.trim();
        SharedPreferences sp = ctx.getSharedPreferences(PREF, Context.MODE_PRIVATE);
        String stored = sp.getString(PASS_PREFIX + username, null);
        if (stored == null) return false;
        return stored.equals(hash(password));
    }

    public static void recordAccess(Context ctx, String username) {
        SharedPreferences sp = ctx.getSharedPreferences(PREF, Context.MODE_PRIVATE);
        Set<String> acc = new HashSet<>(sp.getStringSet(KEY_ACCESSED, new HashSet<>()));
        if (!acc.contains(username)) {
            acc.add(username);
            sp.edit().putStringSet(KEY_ACCESSED, acc).apply();
        }
    }

    public static int getRegisteredCount(Context ctx) {
        SharedPreferences sp = ctx.getSharedPreferences(PREF, Context.MODE_PRIVATE);
        return sp.getStringSet(KEY_USERS, new HashSet<>()).size();
    }

    public static int getAccessedCount(Context ctx) {
        SharedPreferences sp = ctx.getSharedPreferences(PREF, Context.MODE_PRIVATE);
        return sp.getStringSet(KEY_ACCESSED, new HashSet<>()).size();
    }

    private static String hash(String input) {
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            byte[] bytes = md.digest((input + SALT).getBytes(StandardCharsets.UTF_8));
            StringBuilder sb = new StringBuilder();
            for (byte b : bytes) sb.append(String.format("%02x", b));
            return sb.toString();
        } catch (NoSuchAlgorithmException e) {

            return String.valueOf((input + SALT).hashCode());
        }
    }
}
