package com.example.familybudgethome.network;


import android.content.Context;

import com.android.volley.Request;
import com.android.volley.RequestQueue;
import com.android.volley.toolbox.Volley;

public class VolleySingleton
{
    private static VolleySingleton instance;
    private final RequestQueue requestQueue;

    private VolleySingleton(Context context) {
        requestQueue = Volley.newRequestQueue(context.getApplicationContext());
    }

    // Função para obter a instância do Singleton
    public static synchronized VolleySingleton getInstance(Context context) {
        if (instance == null) {
            instance = new VolleySingleton(context);
        }
        return instance;
    }

    // Função para adicionar uma requisição à fila de pedidos
    // O programa começa logo a executar os pedidos todos da fila de espera
    //em segundo plano até que a resposta seja recebida
    public <T> void addToRequestQueue(Request<T> request) {
        requestQueue.add(request);
    }
}
