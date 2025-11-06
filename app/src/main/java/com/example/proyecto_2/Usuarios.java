package com.example.proyecto_2;

import android.os.Bundle;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.android.volley.Request;
import com.android.volley.RequestQueue;
import com.android.volley.toolbox.JsonArrayRequest;
import com.android.volley.toolbox.Volley;

import org.json.JSONException;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.List;

public class Usuarios extends AppCompatActivity {

    private RecyclerView recyclerViewUsuarios;
    private UsuarioAdapter usuarioAdapter;
    private List<UsuarioModel> usuariosList;
    private RequestQueue requestQueue;
    private String urlApi;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_usuarios);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        // Cargar URL de la API desde local.properties
        urlApi = BuildConfig.URL_API;

        // Inicializar RecyclerView
        recyclerViewUsuarios = findViewById(R.id.recyclerViewUsuarios);
        recyclerViewUsuarios.setLayoutManager(new LinearLayoutManager(this));
        
        usuariosList = new ArrayList<>();
        usuarioAdapter = new UsuarioAdapter(usuariosList);
        recyclerViewUsuarios.setAdapter(usuarioAdapter);

        // Inicializar RequestQueue
        requestQueue = Volley.newRequestQueue(this);

        // Cargar usuarios
        cargarUsuarios();
    }

    private void cargarUsuarios() {
        String url = urlApi + "/usuario";

        JsonArrayRequest jsonArrayRequest = new JsonArrayRequest(
                Request.Method.GET,
                url,
                null,
                response -> {
                    try {
                        usuariosList.clear();
                        for (int i = 0; i < response.length(); i++) {
                            JSONObject usuario = response.getJSONObject(i);
                            int id = usuario.getInt("id");
                            String nombre = usuario.getString("nombre");
                            String usuarioNombre = usuario.getString("usuario");

                            usuariosList.add(new UsuarioModel(id, nombre, usuarioNombre));
                        }
                        usuarioAdapter.notifyDataSetChanged();
                    } catch (JSONException e) {
                        Toast.makeText(Usuarios.this, "Error al procesar los datos", Toast.LENGTH_SHORT).show();
                    }
                },
                error -> {
                    Toast.makeText(Usuarios.this, "Error al cargar usuarios: " + error.getMessage(), Toast.LENGTH_SHORT).show();
                }
        );

        requestQueue.add(jsonArrayRequest);
    }
}