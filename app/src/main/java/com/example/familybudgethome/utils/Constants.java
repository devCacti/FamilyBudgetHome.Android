package com.example.familybudgethome.utils;

import android.content.Context;

public class Constants {
    public static final String BASE_URL = "/FamilyBudgetHome/backend/web/api";

    public static String getBaseUrl(Context context) {
        return ServerConfig.getUrl(context) + BASE_URL;
    }
}
