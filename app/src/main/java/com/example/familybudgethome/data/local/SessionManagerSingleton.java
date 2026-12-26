package com.example.familybudgethome.data.local;

import android.content.Context;
import android.content.SharedPreferences;
import android.util.Log;

import com.example.familybudgethome.data.models.Familia;
import com.example.familybudgethome.data.models.Role;
import com.example.familybudgethome.data.models.User;
import com.example.familybudgethome.data.repository.AuthRepository;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

public class SessionManagerSingleton {
    private static final String PREFS = "app_prefs";

    // Relacionado com o utilizador
    private static final String KEY_TOKEN = "token";
    private static final String KEY_USER = "user_json";

    // Relacionado com a família do utilizador
    private static final String KEY_FAMILIA = "familia_json";

    private static SessionManagerSingleton instance;
    private final SharedPreferences prefs;

    private SessionManagerSingleton(Context context) {
        prefs = context.getApplicationContext().getSharedPreferences(PREFS, Context.MODE_PRIVATE);
    }

    public static synchronized SessionManagerSingleton getInstance(Context context) {
        if (instance == null) {
            instance = new SessionManagerSingleton(context);
        }
        return instance;
    }

    public void setToken(String token) {
        prefs.edit().putString(KEY_TOKEN, token).apply();
    }

    public String getToken() {
        return prefs.getString(KEY_TOKEN, null);
    }

    public void saveUser(User user) {
        if (user == null) {
            prefs.edit().remove(KEY_USER).apply();
            return;
        }
        try {
            JSONObject json = new JSONObject();
            json.put("id", user.getId());
            json.put("username", user.getUsername() != null ? user.getUsername() : "");
            json.put("email", user.getEmail() != null ? user.getEmail() : "");
            if (user.getRole() != null) {
                json.put("role", user.getRole().getValue());
            }
            if (user.getFamiliaId() != null) {
                json.put("familia_id", user.getFamiliaId());
            }
            prefs.edit().putString(KEY_USER, json.toString()).apply();
        } catch (JSONException e) {
            Log.e("SessionManager", "Error saving user to JSON", e);
        }
    }

    public User getUser() {
        String jsonStr = prefs.getString(KEY_USER, null);
        if (jsonStr == null || jsonStr.isEmpty()) {
            return null;
        }
        try {
            JSONObject json = new JSONObject(jsonStr);
            return AuthRepository.parseUser(json);
        } catch (JSONException e) {
            Log.e("SessionManager", "Error reading user from JSON", e);
            return null;
        }
    }

    @Deprecated
    public void setUsername(String username) {
        User user = getUser();
        if (user == null) user = new User();
        user.setUsername(username);
        saveUser(user);
    }

    public String getUsername() {
        User user = getUser();
        return user != null ? user.getUsername() : null;
    }

    @Deprecated
    public void setUserId(int userId) {
        User user = getUser();
        if (user == null) user = new User();
        user.setId(userId);
        saveUser(user);
    }

    public int getUserId() {
        User user = getUser();
        return user != null ? user.getId() : -1;
    }

    @Deprecated
    public void setRole(String role) {
        User user = getUser();
        if (user == null) user = new User();
        user.setRole(Role.fromValue(role));
        saveUser(user);
    }

    public String getRole() {
        User user = getUser();
        return (user != null && user.getRole() != null) ? user.getRole().getValue() : null;
    }

    public boolean isLeader() {
        User user = getUser();
        if (user != null && user.getRole() != null) {
            Role role = user.getRole();
            if (role == Role.LEADER || role == Role.ADMIN ||
                    "lider".equalsIgnoreCase(role.getValue()) ||
                    "leader".equalsIgnoreCase(role.getValue()) ||
                    "admin".equalsIgnoreCase(role.getValue())) {
                return true;
            }
        }

        // Se a role no objeto User ainda não estiver atualizada, verificar se o utilizador é o dono da família
        Familia familia = getSavedFamilia();
        if (familia != null && familia.getOwner() != null) {
            User owner = familia.getOwner();
            if (user != null) {
                if (owner.getId() > 0 && owner.getId() == user.getId()) {
                    return true;
                }
                if (owner.getUsername() != null && user.getUsername() != null &&
                        owner.getUsername().equalsIgnoreCase(user.getUsername())) {
                    return true;
                }
            }
        }

        return false;
    }

    public void saveFamilia(Familia familia) {
        if (familia == null) {
            clearFamilia();
            return;
        }
        try {
            JSONObject json = serializeFamilia(familia);
            if (json != null) {
                prefs.edit().putString(KEY_FAMILIA, json.toString()).apply();
            }

            // Atualizar a role do utilizador local se for o owner da família criada/guardada
            User currentUser = getUser();
            if (currentUser != null && familia.getOwner() != null) {
                User owner = familia.getOwner();
                boolean isOwner = (owner.getId() > 0 && owner.getId() == currentUser.getId()) ||
                        (owner.getUsername() != null && currentUser.getUsername() != null &&
                                owner.getUsername().equalsIgnoreCase(currentUser.getUsername()));
                if (isOwner && currentUser.getRole() != Role.LEADER && currentUser.getRole() != Role.ADMIN) {
                    currentUser.setRole(Role.LEADER);
                    saveUser(currentUser);
                }
            }
        } catch (JSONException e) {
            Log.e("SessionManager", "Error saving familia to JSON", e);
        }
    }

    private JSONObject serializeFamilia(Familia familia) throws JSONException {
        if (familia == null) return null;
        JSONObject json = new JSONObject();
        json.put("id", familia.getId());
        json.put("nome", familia.getNome() != null ? familia.getNome() : "");
        if (familia.getOwner() != null) {
            JSONObject ownerJson = new JSONObject();
            ownerJson.put("id", familia.getOwner().getId());
            ownerJson.put("username", familia.getOwner().getUsername() != null ? familia.getOwner().getUsername() : "");
            ownerJson.put("email", familia.getOwner().getEmail() != null ? familia.getOwner().getEmail() : "");
            if (familia.getOwner().getRole() != null) {
                ownerJson.put("role", familia.getOwner().getRole().getValue());
            }
            json.put("owner", ownerJson);
        }
        if (familia.getMembros() != null) {
            JSONArray membrosArray = new JSONArray();
            for (User member : familia.getMembros()) {
                if (member != null) {
                    JSONObject mJson = new JSONObject();
                    mJson.put("id", member.getId());
                    mJson.put("username", member.getUsername() != null ? member.getUsername() : "");
                    mJson.put("email", member.getEmail() != null ? member.getEmail() : "");
                    if (member.getRole() != null) {
                        mJson.put("role", member.getRole().getValue());
                    }
                    membrosArray.put(mJson);
                }
            }
            json.put("membros", membrosArray);
        }
        if (familia.getCreated_at() != null) json.put("created_at", familia.getCreated_at());
        if (familia.getUpdated_at() != null) json.put("updated_at", familia.getUpdated_at());
        if (familia.getDeleted_at() != null) json.put("deleted_at", familia.getDeleted_at());
        return json;
    }

    public void clearFamilia() {
        prefs.edit().remove(KEY_FAMILIA).apply();
    }

    public boolean hasFamily() {
        Familia familia = getSavedFamilia();
        return familia != null && familia.getId() > 0;
    }

    public Familia getSavedFamilia() {
        String jsonStr = prefs.getString(KEY_FAMILIA, null);
        if (jsonStr == null || jsonStr.isEmpty()) {
            return null;
        }
        try {
            JSONObject json = new JSONObject(jsonStr);
            return AuthRepository.parseFamilia(json);
        } catch (JSONException e) {
            Log.e("SessionManager", "Error reading familia from JSON", e);
            return null;
        }
    }

    public void clear() {
        prefs.edit().clear().apply();
    }
}
