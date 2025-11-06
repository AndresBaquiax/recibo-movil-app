package com.example.proyecto_2;

import android.app.Dialog;
import android.os.Bundle;
import android.view.Window;
import android.widget.Button;
import android.widget.EditText;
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
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.ArrayList;
import java.util.List;

public class Equipo extends AppCompatActivity {

    private RecyclerView recyclerEquipos;
    private EquipoAdapter equipoAdapter;
    private List<EquipoModel> listaEquipos;
    private String urlApi;
    private FloatingActionButton fabAgregarEquipo;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_equipo);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        recyclerEquipos = findViewById(R.id.recyclerEquipos);
        recyclerEquipos.setLayoutManager(new LinearLayoutManager(this));
        listaEquipos = new ArrayList<>();
        equipoAdapter = new EquipoAdapter(listaEquipos);
        recyclerEquipos.setAdapter(equipoAdapter);

        fabAgregarEquipo = findViewById(R.id.fabAgregarEquipo);

        urlApi = BuildConfig.URL_API;

        cargarEquipos();

        fabAgregarEquipo.setOnClickListener(v -> mostrarDialogoAgregarEquipo());

        equipoAdapter.setOnEditClickListener(equipo -> mostrarDialogoEditarEquipo(equipo));
    }

    private void mostrarDialogoAgregarEquipo() {
        Dialog dialog = new Dialog(this);
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
        dialog.setContentView(R.layout.dialog_agregar_equipo);
        dialog.setCancelable(true);

        // Configurar el ancho del diálogo
        if (dialog.getWindow() != null) {
            dialog.getWindow().setLayout((int)(getResources().getDisplayMetrics().widthPixels * 0.90),
                android.view.ViewGroup.LayoutParams.WRAP_CONTENT);
            dialog.getWindow().setBackgroundDrawableResource(android.R.color.transparent);
        }

        EditText etNombreEquipo = dialog.findViewById(R.id.etNombreEquipo);
        Button btnCancelar = dialog.findViewById(R.id.btnCancelar);
        Button btnGuardar = dialog.findViewById(R.id.btnGuardar);

        btnCancelar.setOnClickListener(v -> dialog.dismiss());

        btnGuardar.setOnClickListener(v -> {
            String nombre = etNombreEquipo.getText().toString();
            if (nombre.isEmpty()) {
                Toast.makeText(this, "Ingrese el nombre del equipo", Toast.LENGTH_SHORT).show();
                return;
            }
            agregarEquipo(nombre);
            dialog.dismiss();
        });

        dialog.show();
    }

    private void agregarEquipo(String nombre) {
        new Thread(() -> {
            try {
                URL url = new URL(urlApi + "/equipo");
                HttpURLConnection conn = (HttpURLConnection) url.openConnection();
                conn.setRequestMethod("POST");
                conn.setRequestProperty("Content-Type", "application/json");
                conn.setDoOutput(true);

                JSONObject jsonBody = new JSONObject();
                jsonBody.put("nombre", nombre);

                OutputStream os = conn.getOutputStream();
                os.write(jsonBody.toString().getBytes());
                os.flush();
                os.close();

                int responseCode = conn.getResponseCode();
                BufferedReader br;
                if (responseCode == HttpURLConnection.HTTP_OK || responseCode == HttpURLConnection.HTTP_CREATED) {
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
                    if (responseCode == HttpURLConnection.HTTP_OK || responseCode == HttpURLConnection.HTTP_CREATED) {
                        Toast.makeText(Equipo.this, "Equipo agregado exitosamente", Toast.LENGTH_SHORT).show();
                        cargarEquipos();
                    } else {
                        Toast.makeText(Equipo.this, "Error al agregar equipo", Toast.LENGTH_SHORT).show();
                    }
                });

            } catch (Exception e) {
                runOnUiThread(() -> Toast.makeText(Equipo.this, "Error de conexión: " + e.getMessage(), Toast.LENGTH_SHORT).show());
            }
        }).start();
    }

    private void cargarEquipos() {
        new Thread(() -> {
            try {
                URL url = new URL(urlApi + "/equipo");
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
                            listaEquipos.clear();
                            for (int i = 0; i < jsonArray.length(); i++) {
                                JSONObject jsonObject = jsonArray.getJSONObject(i);
                                int id = jsonObject.getInt("id");
                                String nombre = jsonObject.getString("nombre");
                                boolean disponible = jsonObject.getBoolean("disponible");
                                listaEquipos.add(new EquipoModel(id, nombre, disponible));
                            }
                            equipoAdapter.notifyDataSetChanged();
                        } catch (Exception e) {
                            Toast.makeText(Equipo.this, "Error al procesar los datos", Toast.LENGTH_SHORT).show();
                        }
                    } else {
                        Toast.makeText(Equipo.this, "Error al cargar equipos", Toast.LENGTH_SHORT).show();
                    }
                });

            } catch (Exception e) {
                runOnUiThread(() -> Toast.makeText(Equipo.this, "Error de conexión: " + e.getMessage(), Toast.LENGTH_SHORT).show());
            }
        }).start();
    }

    private void mostrarDialogoEditarEquipo(EquipoModel equipo) {
        Dialog dialog = new Dialog(this);
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
        dialog.setContentView(R.layout.dialog_editar_equipo);
        dialog.setCancelable(true);

        if (dialog.getWindow() != null) {
            dialog.getWindow().setLayout((int)(getResources().getDisplayMetrics().widthPixels * 0.90),
                android.view.ViewGroup.LayoutParams.WRAP_CONTENT);
            dialog.getWindow().setBackgroundDrawableResource(android.R.color.transparent);
        }

        EditText etNombreEquipo = dialog.findViewById(R.id.etNombreEquipo);
        Button btnCancelar = dialog.findViewById(R.id.btnCancelar);
        Button btnActualizar = dialog.findViewById(R.id.btnActualizar);

        etNombreEquipo.setText(equipo.getNombre());

        btnCancelar.setOnClickListener(v -> dialog.dismiss());

        btnActualizar.setOnClickListener(v -> {
            String nombre = etNombreEquipo.getText().toString();
            if (nombre.isEmpty()) {
                Toast.makeText(this, "Ingrese el nombre del equipo", Toast.LENGTH_SHORT).show();
                return;
            }
            editarEquipo(equipo.getId(), nombre);
            dialog.dismiss();
        });

        dialog.show();
    }

    private void editarEquipo(int id, String nombre) {
        new Thread(() -> {
            try {
                URL url = new URL(urlApi + "/equipo/" + id);
                HttpURLConnection conn = (HttpURLConnection) url.openConnection();
                conn.setRequestMethod("PUT");
                conn.setRequestProperty("Content-Type", "application/json");
                conn.setDoOutput(true);

                JSONObject jsonBody = new JSONObject();
                jsonBody.put("nombre", nombre);

                OutputStream os = conn.getOutputStream();
                os.write(jsonBody.toString().getBytes());
                os.flush();
                os.close();

                int responseCode = conn.getResponseCode();
                BufferedReader br;
                if (responseCode == HttpURLConnection.HTTP_OK || responseCode == HttpURLConnection.HTTP_CREATED) {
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
                    if (responseCode == HttpURLConnection.HTTP_OK || responseCode == HttpURLConnection.HTTP_CREATED) {
                        Toast.makeText(Equipo.this, "Equipo actualizado exitosamente", Toast.LENGTH_SHORT).show();
                        cargarEquipos();
                    } else {
                        Toast.makeText(Equipo.this, "Error al actualizar equipo", Toast.LENGTH_SHORT).show();
                    }
                });

            } catch (Exception e) {
                runOnUiThread(() -> Toast.makeText(Equipo.this, "Error de conexión: " + e.getMessage(), Toast.LENGTH_SHORT).show());
            }
        }).start();
    }
}