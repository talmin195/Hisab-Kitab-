package com.example.hisabkitab;

import android.content.Context;
import org.json.JSONArray;
import org.json.JSONObject;

public class Store {
    static JSONObject load(Context c) {
        try {
            return new JSONObject(c.getSharedPreferences("hisab", 0).getString("data", "{}"));
        } catch (Exception e) {
            return new JSONObject();
        }
    }

    static void save(Context c, JSONObject o) {
        c.getSharedPreferences("hisab", 0).edit().putString("data", o.toString()).apply();
    }

    static long balance(JSONArray a) {
        long t = 0;
        for (int i = 0; i < a.length(); i++) t += a.optJSONObject(i).optLong("amt");
        return t;
    }

    static int dp(Context c, int v) {
        return (int) (v * c.getResources().getDisplayMetrics().density);
    }
}