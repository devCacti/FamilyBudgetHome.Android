package com.example.familybudgethome.utils;

import android.content.Context;

public class ServerConfig {
    private static final String PREFS = "server_prefs";

    // URL da API
    private static final String URL_KEY = "server_url";

    // "Default" é o servidor de produção
    private static final String DEFAULT_URL = "http://172.22.21.211:8080";

    public static String getUrl(Context context) {
        // Vai buscar o URL da Shared Preferences
        return context.getApplicationContext()
                .getSharedPreferences(PREFS, Context.MODE_PRIVATE)
                .getString(URL_KEY, DEFAULT_URL);
    }

    public static void setUrl(Context context, String url) {
        // Guarda o URL na Shared Preferences
        context.getApplicationContext()
                .getSharedPreferences(PREFS, Context.MODE_PRIVATE)
                .edit()
                .putString(URL_KEY, url)
                .apply();
    }
}
