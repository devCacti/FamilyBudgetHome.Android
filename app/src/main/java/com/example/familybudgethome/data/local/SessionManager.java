package com.example.familybudgethome.data.local;

import android.content.Context;
import android.content.SharedPreferences;

import com.example.familybudgethome.data.models.Familia;
import com.example.familybudgethome.data.models.User;

public class SessionManager {
    private static final String PREFS = "app_prefs";

    // Relacionado com o utilizador
    private static final String KEY_TOKEN = "token";
    private static final String KEY_USERNAME = "username";
    private static final String KEY_USER_ID = "user_id";
    private static final String KEY_USER_ROLE = "user_role";

    // Relacionado com a família do utilizador
    private static final String KEY_FAMILIA_ID = "familia_id";
    private static final String KEY_FAMILIA_NOME = "familia_nome";
    private static final String KEY_OWNER_USERNAME = "owner_username";

    private static SessionManager instance;
    private final SharedPreferences prefs;

    private SessionManager(Context context) {
        prefs = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE);
    }

    public static synchronized SessionManager getInstance(Context context) {
        if (instance == null) {
            instance = new SessionManager(context);
        }
        return instance;
    }

    public void setToken(String token) {
        prefs.edit().putString(KEY_TOKEN, token).apply();
    }

    public String getToken() {
        return prefs.getString(KEY_TOKEN, null);
    }

    public void setUsername(String username) {
        prefs.edit().putString(KEY_USERNAME, username).apply();
    }

    public String getUsername() {
        return prefs.getString(KEY_USERNAME, null);
    }

    public void setUserId(int userId) {
        prefs.edit().putInt(KEY_USER_ID, userId).apply();
    }

    public int getUserId() {
        return prefs.getInt(KEY_USER_ID, -1);
    }

    public void setRole(String role) {
        prefs.edit().putString(KEY_USER_ROLE, role).apply();
    }

    public String getRole() {
        return prefs.getString(KEY_USER_ROLE, null);
    }

    public boolean isLeader() {
        String role = getRole();
        return role != null && (role.equalsIgnoreCase("lider") || role.equalsIgnoreCase("leader") || role.equalsIgnoreCase("admin"));
    }

    public void saveFamilia(Familia familia) {
        if (familia != null) {
            SharedPreferences.Editor editor = prefs.edit()
                    .putInt(KEY_FAMILIA_ID, familia.getId())
                    .putString(KEY_FAMILIA_NOME, familia.getNome());
            if (familia.getOwner() != null) {
                editor.putString(KEY_OWNER_USERNAME, familia.getOwner().getUsername());
            } else {
                editor.remove(KEY_OWNER_USERNAME);
            }
            editor.apply();
        } else {
            clearFamilia();
        }
    }

    public void clearFamilia() {
        prefs.edit()
                .remove(KEY_FAMILIA_ID)
                .remove(KEY_FAMILIA_NOME)
                .remove(KEY_OWNER_USERNAME)
                .apply();
    }

    public boolean hasFamily() {
        return prefs.getInt(KEY_FAMILIA_ID, -1) != -1;
    }

    public Familia getSavedFamilia() {
        int id = prefs.getInt(KEY_FAMILIA_ID, -1);
        if (id == -1) return null;
        Familia f = new Familia();
        f.setId(id);
        f.setNome(prefs.getString(KEY_FAMILIA_NOME, ""));
        String ownerUsername = prefs.getString(KEY_OWNER_USERNAME, null);
        if (ownerUsername != null) {
            User owner = new User();
            owner.setUsername(ownerUsername);
            f.setOwner(owner);
        }
        return f;
    }

    public void clear() {
        prefs.edit().clear().apply();
    }
}
