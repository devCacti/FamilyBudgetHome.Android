package com.example.familybudgethome.utils;

import android.util.Log;

import com.android.volley.VolleyError;

import org.json.JSONArray;
import org.json.JSONObject;

import java.util.Iterator;

public class ApiErrorParser {
    public static String getMessage(VolleyError error) {
        // Sem erro / erro sem resposta
        if (error.networkResponse == null || error.networkResponse.data == null) {
            return "Não foi possível aceder ao servidor.";
        }

        int statusCode = error.networkResponse.statusCode;
        String body = new String(error.networkResponse.data);

        try {
            // Obter o objeto de resposta inteiro
            JSONObject json = new JSONObject(body);

            // Obter o objeto "errors"
            JSONObject errors = json.optJSONObject("errors");

            if (errors != null && errors.length() > 0) {
                StringBuilder stringBuilder = new StringBuilder();
                Iterator<String> keys = errors.keys();

                while (keys.hasNext()) {
                    // Obter o array de mensagens de erro
                    JSONArray messages = errors.getJSONArray(keys.next());

                    for (int i = 0; i < messages.length(); i++) {
                        // Adicionar uma nova linha
                        if (stringBuilder.length() > 0) stringBuilder.append("\n");

                        stringBuilder.append(messages.getString(i));
                    }
                }
                // Caso haja erros para retornar, retornar a mensagem
                if (stringBuilder.length() > 0) return stringBuilder.toString();
            }

            // Caso não haja nada para devolver, retornar uma mensagem genérica
            String message = json.optString("message");
            if (!message.isEmpty()) return message;
        }
        catch (Exception e) {
            Log.e("API_ERROR_PARSER", "Error parsing JSON: " + e.getMessage());
        }

        return "Erro: " + statusCode;
    }
}
