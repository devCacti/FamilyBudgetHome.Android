package com.example.familybudgethome.data.repository;

import android.content.Context;
import android.util.Log;

import com.android.volley.AuthFailureError;
import com.android.volley.Request;
import com.android.volley.Response;
import com.android.volley.VolleyError;
import com.android.volley.toolbox.JsonObjectRequest;
import com.example.familybudgethome.data.local.SessionManagerSingleton;
import com.example.familybudgethome.data.models.Familia;
import com.example.familybudgethome.network.ApiCallback;
import com.example.familybudgethome.network.VolleySingleton;
import com.example.familybudgethome.utils.ApiErrorParser;
import com.example.familybudgethome.utils.Constants;

import org.json.JSONException;
import org.json.JSONObject;

import java.util.HashMap;
import java.util.Map;

public class FamilyRepository {
    private final Context context;

    public FamilyRepository(Context context) {
        this.context = context.getApplicationContext();
    }

    // Função para chamar a API para obter a família do utilizador
    public void getMyFamily(ApiCallback<Familia> callback) {
        String url = Constants.getBaseUrl(context) + "/familia/my-familia";
        fetchFamilyFromUrl(url, Request.Method.GET, null, callback);
    }

    // Função para chamar a API para obter a família pelo ID
    // Apenas permitida caso o utilizador faça parte da família
    // Mesmo que a aplicação faça o pedido, se o utilizador não fizer parte, o servidor não vai retornar nada
    public void getFamilyById(int id, ApiCallback<Familia> callback) {
        String url = Constants.getBaseUrl(context) + "/familia/" + id;
        fetchFamilyFromUrl(url, Request.Method.GET, null, callback);
    }

    // Função para chamar a API para criar uma família com x nome
    public void createFamily(String name, ApiCallback<Familia> callback) {
        String url = Constants.getBaseUrl(context) + "/familia";

        JSONObject body = new JSONObject();
        try {
            body.put("nome", name);
        } catch (JSONException e) {
            callback.onError("Erro ao criar o JSON object");
            return;
        }

        fetchFamilyFromUrl(url, Request.Method.POST, body, callback);
    }

    // Função para chamar a API para eliminar a família
    public void deleteFamily(int familyId, ApiCallback<String> callback) {
        String url = Constants.getBaseUrl(context) + "/familia/" + familyId;

        JsonObjectRequest request = new JsonObjectRequest(
                Request.Method.DELETE,
                url,
                null,
                new Response.Listener<JSONObject>() {
                    @Override
                    public void onResponse(JSONObject response) {
                        String message = response.optString("message", "Família eliminada com sucesso");
                        callback.onSuccess(message);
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
                return getAuthHeaders();
            }
        };

        VolleySingleton.getInstance(context).addToRequestQueue(request);
    }

    private void fetchFamilyFromUrl(String url, int method, JSONObject body, ApiCallback<Familia> callback) {
        JsonObjectRequest request = new JsonObjectRequest(
                method,
                url,
                body,
                new Response.Listener<JSONObject>() {
                    // Caso a família seja encontrada
                    @Override
                    public void onResponse(JSONObject response) {
                        Log.d("FamilyRepository", "Response: " + response.toString());

                        // Preparar JSON da resposta
                        JSONObject familiaJson = null;

                        // Se a resposta tiver campo de família (e não estiver vazio
                        if (response.has("familia") && !response.isNull("familia")) {
                            // o json da família é igual a esse campo da resposta
                            familiaJson = response.optJSONObject("familia");
                        }
                        // Pelo contrário, se a resposta tiver um campo de 'user' (O que significa que o pedido foi um login)
                        else if (response.has("user") && !response.isNull("user")) {
                            // Criar um JSON Object temporário para o utilizador
                            JSONObject userJson = response.optJSONObject("user");

                            // Ver se existe um campo de família no utilizador (comportamento básico da API)
                            if (userJson != null && userJson.has("familia") && !userJson.isNull("familia")) {
                                // Atribuir os valores ao JSON da família
                                familiaJson = userJson.optJSONObject("familia");
                            }
                        }

                        // Se depois das operações anteriores ainda não houver um JSON da família
                        if (familiaJson == null) {
                            // A resposta é assumida como família
                            // O que vai mais do que provavelmente causar um erro no 'Parse' da família
                            familiaJson = response;
                        }

                        Familia familia = AuthRepository.parseFamilia(familiaJson);
                        callback.onSuccess(familia);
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
                return getAuthHeaders();
            }
        };

        VolleySingleton.getInstance(context).addToRequestQueue(request);
    }

    private Map<String, String> getAuthHeaders() {
        Map<String, String> headers = new HashMap<>();
        String token = SessionManagerSingleton.getInstance(context).getToken();

        // Se o 'token' existir no SessionManager e não estiver vazio
        if (token != null && !token.isEmpty()) {
            headers.put("Authorization", "Bearer " + token);
        }
        return headers;
    }
}
