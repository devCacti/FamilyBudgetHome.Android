package com.example.familybudgethome.data.repository;

import android.content.Context;
import android.util.Log;

import androidx.core.util.Pair;

import com.android.volley.AuthFailureError;
import com.android.volley.Request;
import com.android.volley.Response;
import com.android.volley.VolleyError;
import com.android.volley.toolbox.JsonObjectRequest;
import com.example.familybudgethome.data.local.SessionManager;
import com.example.familybudgethome.data.models.Familia;
import com.example.familybudgethome.data.models.Role;
import com.example.familybudgethome.data.models.User;
import com.example.familybudgethome.network.ApiCallback;
import com.example.familybudgethome.network.VolleySingleton;
import com.example.familybudgethome.utils.ApiErrorParser;
import com.example.familybudgethome.utils.Constants;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class AuthRepository {
    private final Context context;

    public AuthRepository(Context context) {
        this.context = context.getApplicationContext();
    }

    public void login(String username, String password, ApiCallback<Pair<User, Familia>> callback) {
        // Obter o url para login
        String url = Constants.getBaseUrl(context) + "/auth/login";

        // Preparar o corpo do request
        JSONObject body = new JSONObject();
        try {
            body.put("username", username);
            body.put("password", password);
        } catch (JSONException e) {
            callback.onError("Erro ao criar o JSON object");
            return;
        }

        // Preparar o request com handlers
        JsonObjectRequest request = new JsonObjectRequest(
                Request.Method.POST, // Method
                url, // URL
                body, // Body
                new Response.Listener<JSONObject>() { // Handler de sucesso
                    @Override
                    public void onResponse(JSONObject response) {
                        // Escrever a resposta na consola
                        Log.d("LoginResponse", response.toString());

                        // Obter o token da resposta
                        String token = response.optString("token");
                        SessionManager.getInstance(context).setToken(token);

                        // Obter o utilizador da sessão pela resposta
                        JSONObject userJson = response.optJSONObject("user");
                        User user = parseUser(userJson);
                        if (user != null) {
                            SessionManager sessionMgr = SessionManager.getInstance(context);
                            sessionMgr.setUserId(user.getId());
                            if (user.getRole() != null) {
                                sessionMgr.setRole(user.getRole().getValue());
                            }
                            if (user.getUsername() != null) {
                                sessionMgr.setUsername(user.getUsername());
                            }
                        }

                        // Obter a família do utilizador
                        JSONObject familiaJson = userJson == null ? null : userJson.optJSONObject("familia");
                        Familia familia = familiaJson == null ? null : parseFamilia(familiaJson);

                        // Criar um pair com o utilizador e a familia
                        Pair<User, Familia> userFamiliaPair = new Pair<>(user, familia);

                        // Callback com sucesso
                        callback.onSuccess(userFamiliaPair);
                    }
                },
                new Response.ErrorListener() { // Handler de erros
                    @Override
                    public void onErrorResponse(VolleyError volleyError) {
                        callback.onError(ApiErrorParser.getMessage(volleyError));
                    }
                }
        );

        VolleySingleton.getInstance(context).addToRequestQueue(request);
    }

    public void register(String username, String email, String password, ApiCallback<User> callback) {
        String url = Constants.getBaseUrl(context) + "/auth/signup";

        JSONObject body = new JSONObject();
        try {
            body.put("username", username);
            body.put("email", email);
            body.put("password", password);
        } catch (JSONException e) {
            callback.onError("Erro ao criar o JSON object");
            return;
        }

        JsonObjectRequest request = new JsonObjectRequest(
                Request.Method.POST,
                url,
                body,
                new Response.Listener<JSONObject>() {
                    @Override
                    public void onResponse(JSONObject response) {
                        String token = response.optString("token");
                        SessionManager.getInstance(context).setToken(token);

                        JSONObject userJson = response.optJSONObject("user");
                        User user = parseUser(userJson);
                        if (user != null) {
                            SessionManager sessionMgr = SessionManager.getInstance(context);
                            sessionMgr.setUserId(user.getId());
                            if (user.getRole() != null) {
                                sessionMgr.setRole(user.getRole().getValue());
                            }
                            if (user.getUsername() != null) {
                                sessionMgr.setUsername(user.getUsername());
                            }
                        }

                        callback.onSuccess(user);
                    }

                },
                new Response.ErrorListener() {
                    @Override
                    public void onErrorResponse(VolleyError volleyError) {
                        callback.onError(ApiErrorParser.getMessage(volleyError));
                    }
                }
        );

        VolleySingleton.getInstance(context).addToRequestQueue(request);
    }

    public void getCurrentUser(ApiCallback<Pair<User, Familia>> callback) {
        String url = Constants.getBaseUrl(context) + "/auth/me";

        JsonObjectRequest request = new JsonObjectRequest(
                Request.Method.GET,
                url,
                null,
                new Response.Listener<JSONObject>() {
                    @Override
                    public void onResponse(JSONObject response) {
                        Log.d("GetCurrentUserResponse", response.toString());

                        JSONObject userJson = response.has("user") ? response.optJSONObject("user") : response;
                        User user = parseUser(userJson);

                        if (user != null) {
                            SessionManager sessionMgr = SessionManager.getInstance(context);
                            sessionMgr.setUserId(user.getId());
                            if (user.getRole() != null) {
                                sessionMgr.setRole(user.getRole().getValue());
                            }
                            if (user.getUsername() != null) {
                                sessionMgr.setUsername(user.getUsername());
                            }
                        }

                        JSONObject familiaJson = null;
                        if (userJson != null && userJson.has("familia") && !userJson.isNull("familia")) {
                            familiaJson = userJson.optJSONObject("familia");
                        } else if (response.has("familia") && !response.isNull("familia")) {
                            familiaJson = response.optJSONObject("familia");
                        }
                        Familia familia = familiaJson == null ? null : parseFamilia(familiaJson);

                        callback.onSuccess(new Pair<>(user, familia));
                    }
                },
                new Response.ErrorListener() {
                    @Override
                    public void onErrorResponse(VolleyError volleyError) {
                        callback.onError(ApiErrorParser.getMessage(volleyError));
                    }
                }
        ) {
            @Override
            public Map<String, String> getHeaders() throws AuthFailureError {
                Map<String, String> headers = new HashMap<>();
                String token = SessionManager.getInstance(context).getToken();
                if (token != null && !token.isEmpty()) {
                    headers.put("Authorization", "Bearer " + token);
                }
                return headers;
            }
        };

        VolleySingleton.getInstance(context).addToRequestQueue(request);
    }

    // Método auxiliar para converter um JSONObject em um User
    public static User parseUser(JSONObject userJson) {
        // Retorna null se não houver nada para converter
        if (userJson == null) { return null; }

        User user = new User();
        user.setId(userJson.optInt("id", -1));
        user.setUsername(userJson.optString("username", ""));
        user.setEmail(userJson.optString("email", ""));

        String roleStr = userJson.optString("role", null);

        // Guardar a role do utilizador
        user.setRole(Role.fromValue(roleStr));

        // Tentar obter o ID da família (pode vir como número "familia_id" ou como objeto "familia")
        if (!userJson.isNull("familia_id")) {
            user.setFamiliaId(userJson.optInt("familia_id", -1));
        } else if (!userJson.isNull("familia")) {
            JSONObject familiaJson = userJson.optJSONObject("familia");
            if (familiaJson != null) {
                user.setFamiliaId(familiaJson.optInt("id", -1));
            } else {
                user.setFamiliaId(null);
            }
        } else {
            user.setFamiliaId(null);
        }

        return user;
    }

    public static Familia parseFamilia(JSONObject familiaJson) {
        // Retorna null se não houver nada para converter
        if (familiaJson == null) { return null; }

        Familia familia = new Familia();
        familia.setId(familiaJson.optInt("id", -1));
        familia.setNome(familiaJson.optString("nome", ""));

        JSONObject ownerJson = familiaJson.optJSONObject("owner");
        if (ownerJson != null) {
            familia.setOwner(parseUser(ownerJson));
        } else {
            familia.setOwner(null);
        }

        JSONArray membrosArray = familiaJson.optJSONArray("membros");
        if (membrosArray != null) {
            List<User> membrosList = new ArrayList<>();
            for (int i = 0; i < membrosArray.length(); i++) {
                JSONObject mJson = membrosArray.optJSONObject(i);
                if (mJson != null) {
                    membrosList.add(parseUser(mJson));
                }
            }
            familia.setMembros(membrosList);
        }

        return familia;
    }
}
