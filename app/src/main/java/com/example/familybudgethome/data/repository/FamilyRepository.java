package com.example.familybudgethome.data.repository;

import android.content.Context;

import com.example.familybudgethome.utils.Constants;
import com.example.familybudgethome.network.ApiCallback;
import com.example.familybudgethome.data.models.Familia;

import org.json.JSONException;
import org.json.JSONObject;

public class FamilyRepository {
    private final Context context;

    public FamilyRepository(Context context) {
        this.context = context.getApplicationContext();
    }

    public void createFamily(String name, ApiCallback<Familia> callback) {
        String url = Constants.getBaseUrl(context) + "/familia/create";

        JSONObject body = new JSONObject();
        try {
            body.put("nome", name);
        } catch (JSONException e) {
            callback.onError("Erro ao criar o JSON object");
            return;
        }
    }
}
