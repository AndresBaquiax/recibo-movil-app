package com.example.proyecto_2;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.floatingactionbutton.FloatingActionButton;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.ArrayList;
import java.util.List;

public class Solicitud_Equipo extends AppCompatActivity {

    private RecyclerView recyclerSolicitudes;
    private SolicitudAdapter solicitudAdapter;
    private List<SolicitudModel> listaSolicitudes;
    private String urlApi;
    private FloatingActionButton fabNuevaSolicitud;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_solicitud_equipo);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        recyclerSolicitudes = findViewById(R.id.recyclerSolicitudes);
        recyclerSolicitudes.setLayoutManager(new LinearLayoutManager(this));
        listaSolicitudes = new ArrayList<>();
        solicitudAdapter = new SolicitudAdapter(listaSolicitudes);
        recyclerSolicitudes.setAdapter(solicitudAdapter);

        fabNuevaSolicitud = findViewById(R.id.fabNuevaSolicitud);

        urlApi = BuildConfig.URL_API;

        cargarSolicitudes();

        fabNuevaSolicitud.setOnClickListener(v -> {
            Intent intent = new Intent(Solicitud_Equipo.this, CrearSolicitud.class);
            startActivity(intent);
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        cargarSolicitudes();
    }

    private void cargarSolicitudes() {
        new Thread(() -> {
            try {
                URL url = new URL(urlApi + "/solicitud");
                HttpURLConnection conn = (HttpURLConnection) url.openConnection();
                conn.setRequestMethod("GET");
                conn.setRequestProperty("Content-Type", "application/json");

                int responseCode = conn.getResponseCode();
                BufferedReader br;
                if (responseCode == HttpURLConnection.HTTP_OK) {
                    br = new BufferedReader(new InputStreamReader(conn.getInputStream()));
                } else {
                    br = new BufferedReader(new InputStreamReader(conn.getErrorStream()));
                }

                StringBuilder response = new StringBuilder();
                String line;
                while ((line = br.readLine()) != null) {
                    response.append(line);
                }
                br.close();

                runOnUiThread(() -> {
                    if (responseCode == HttpURLConnection.HTTP_OK) {
                        try {
                            JSONArray jsonArray = new JSONArray(response.toString());
                            listaSolicitudes.clear();
                            for (int i = 0; i < jsonArray.length(); i++) {
                                JSONObject jsonObject = jsonArray.getJSONObject(i);

                                int id = jsonObject.getInt("id");
                                String carrera = jsonObject.getString("carrera");
                                String curso = jsonObject.getString("curso");
                                long fechaSolicitud = jsonObject.getLong("fechaSolicitud");
                                long fechaUso = jsonObject.getLong("fechaUso");
                                String aula = jsonObject.getString("aula");
                                String horaDe = jsonObject.getString("horaDe");
                                String horaAsta = jsonObject.getString("horaAsta");
                                String celular = jsonObject.getString("celular");
                                String observaciones = jsonObject.getString("observaciones");
                                String recepcionistaEntrega = jsonObject.getString("recepcionistaEntrega");
                                String recepcionistaRecibe = jsonObject.getString("recepcionistaRecibe");
                                boolean revisionCompleto = jsonObject.getBoolean("revisionCompleto");

                                JSONArray equiposArray = jsonObject.getJSONArray("equipos");
                                List<EquipoModel> equipos = new ArrayList<>();
                                for (int j = 0; j < equiposArray.length(); j++) {
                                    JSONObject equipoObj = equiposArray.getJSONObject(j);
                                    equipos.add(new EquipoModel(
                                            equipoObj.getInt("id"),
                                            equipoObj.getString("nombre"),
                                            equipoObj.getBoolean("disponible")
                                    ));
                                }

                                JSONObject usuarioObj = jsonObject.getJSONObject("usuario");
                                UsuarioModel usuario = new UsuarioModel(
                                        usuarioObj.getInt("id"),
                                        usuarioObj.getString("nombre"),
                                        usuarioObj.getString("usuario")
                                );

                                listaSolicitudes.add(new SolicitudModel(
                                        id, carrera, curso, fechaSolicitud, fechaUso, aula,
                                        horaDe, horaAsta, celular, equipos, observaciones,
                                        recepcionistaEntrega, recepcionistaRecibe, revisionCompleto, usuario
                                ));
                            }
                            solicitudAdapter.notifyDataSetChanged();
                        } catch (Exception e) {
                            Toast.makeText(Solicitud_Equipo.this, "Error al procesar los datos", Toast.LENGTH_SHORT).show();
                        }
                    } else {
                        Toast.makeText(Solicitud_Equipo.this, "Error al cargar solicitudes", Toast.LENGTH_SHORT).show();
                    }
                });

            } catch (Exception e) {
                runOnUiThread(() -> Toast.makeText(Solicitud_Equipo.this, "Error de conexión: " + e.getMessage(), Toast.LENGTH_SHORT).show());
            }
        }).start();
    }
}