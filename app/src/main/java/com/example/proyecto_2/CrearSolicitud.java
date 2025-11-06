package com.example.proyecto_2;

import android.app.DatePickerDialog;
import android.app.TimePickerDialog;
import android.os.Bundle;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Locale;

public class CrearSolicitud extends AppCompatActivity {

    private EditText etCarrera, etCurso, etFechaSolicitud, etFechaUso, etAula;
    private EditText etHoraDe, etHoraAsta, etCelular, etEquipoId, etObservaciones;
    private EditText etRecepcionistaEntrega, etRecepcionistaRecibe, etUsuarioId;
    private CheckBox cbRevisionCompleto;
    private Button btnCancelar, btnGuardar;
    private String urlApi;

    private Calendar calendarSolicitud = Calendar.getInstance();
    private Calendar calendarUso = Calendar.getInstance();
    private Calendar calendarHoraDe = Calendar.getInstance();
    private Calendar calendarHoraAsta = Calendar.getInstance();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_crear_solicitud);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        etCarrera = findViewById(R.id.etCarrera);
        etCurso = findViewById(R.id.etCurso);
        etFechaSolicitud = findViewById(R.id.etFechaSolicitud);
        etFechaUso = findViewById(R.id.etFechaUso);
        etAula = findViewById(R.id.etAula);
        etHoraDe = findViewById(R.id.etHoraDe);
        etHoraAsta = findViewById(R.id.etHoraAsta);
        etCelular = findViewById(R.id.etCelular);
        etEquipoId = findViewById(R.id.etEquipoId);
        etObservaciones = findViewById(R.id.etObservaciones);
        etRecepcionistaEntrega = findViewById(R.id.etRecepcionistaEntrega);
        etRecepcionistaRecibe = findViewById(R.id.etRecepcionistaRecibe);
        cbRevisionCompleto = findViewById(R.id.cbRevisionCompleto);
        etUsuarioId = findViewById(R.id.etUsuarioId);
        btnCancelar = findViewById(R.id.btnCancelar);
        btnGuardar = findViewById(R.id.btnGuardar);

        urlApi = BuildConfig.URL_API;

        configurarDateTimePickers();

        btnCancelar.setOnClickListener(v -> finish());

        btnGuardar.setOnClickListener(v -> {
            String carrera = etCarrera.getText().toString();
            String curso = etCurso.getText().toString();
            String fechaSolicitud = etFechaSolicitud.getText().toString();
            String fechaUso = etFechaUso.getText().toString();
            String aula = etAula.getText().toString();
            String horaDe = etHoraDe.getText().toString();
            String horaAsta = etHoraAsta.getText().toString();
            String celular = etCelular.getText().toString();
            String equipoId = etEquipoId.getText().toString();
            String observaciones = etObservaciones.getText().toString();
            String recepcionistaEntrega = etRecepcionistaEntrega.getText().toString();
            String recepcionistaRecibe = etRecepcionistaRecibe.getText().toString();
            boolean revisionCompleto = cbRevisionCompleto.isChecked();
            String usuarioId = etUsuarioId.getText().toString();

            if (carrera.isEmpty() || curso.isEmpty() || fechaSolicitud.isEmpty() || fechaUso.isEmpty() ||
                aula.isEmpty() || horaDe.isEmpty() || horaAsta.isEmpty() || celular.isEmpty() ||
                equipoId.isEmpty() || observaciones.isEmpty() || recepcionistaEntrega.isEmpty() ||
                recepcionistaRecibe.isEmpty() || usuarioId.isEmpty()) {
                Toast.makeText(this, "Complete todos los campos", Toast.LENGTH_SHORT).show();
                return;
            }

            crearSolicitud(carrera, curso, fechaSolicitud, fechaUso, aula, horaDe, horaAsta,
                celular, equipoId, observaciones, recepcionistaEntrega, recepcionistaRecibe,
                revisionCompleto, usuarioId);
        });
    }

    private void configurarDateTimePickers() {
        etFechaSolicitud.setFocusable(false);
        etFechaSolicitud.setClickable(true);
        etFechaSolicitud.setOnClickListener(v -> mostrarDatePicker(etFechaSolicitud, calendarSolicitud));

        etFechaUso.setFocusable(false);
        etFechaUso.setClickable(true);
        etFechaUso.setOnClickListener(v -> mostrarDatePicker(etFechaUso, calendarUso));

        etHoraDe.setFocusable(false);
        etHoraDe.setClickable(true);
        etHoraDe.setOnClickListener(v -> mostrarDateTimePicker(etHoraDe, calendarHoraDe));

        etHoraAsta.setFocusable(false);
        etHoraAsta.setClickable(true);
        etHoraAsta.setOnClickListener(v -> mostrarDateTimePicker(etHoraAsta, calendarHoraAsta));
    }

    private void mostrarDatePicker(EditText editText, Calendar calendar) {
        DatePickerDialog datePickerDialog = new DatePickerDialog(
            this,
            (view, year, month, dayOfMonth) -> {
                calendar.set(Calendar.YEAR, year);
                calendar.set(Calendar.MONTH, month);
                calendar.set(Calendar.DAY_OF_MONTH, dayOfMonth);

                SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault());
                editText.setText(sdf.format(calendar.getTime()));
            },
            calendar.get(Calendar.YEAR),
            calendar.get(Calendar.MONTH),
            calendar.get(Calendar.DAY_OF_MONTH)
        );
        datePickerDialog.show();
    }

    private void mostrarDateTimePicker(EditText editText, Calendar calendar) {
        DatePickerDialog datePickerDialog = new DatePickerDialog(
            this,
            (view, year, month, dayOfMonth) -> {
                calendar.set(Calendar.YEAR, year);
                calendar.set(Calendar.MONTH, month);
                calendar.set(Calendar.DAY_OF_MONTH, dayOfMonth);

                mostrarTimePicker(editText, calendar);
            },
            calendar.get(Calendar.YEAR),
            calendar.get(Calendar.MONTH),
            calendar.get(Calendar.DAY_OF_MONTH)
        );
        datePickerDialog.show();
    }

    private void mostrarTimePicker(EditText editText, Calendar calendar) {
        TimePickerDialog timePickerDialog = new TimePickerDialog(
            this,
            (view, hourOfDay, minute) -> {
                calendar.set(Calendar.HOUR_OF_DAY, hourOfDay);
                calendar.set(Calendar.MINUTE, minute);
                calendar.set(Calendar.SECOND, 0);

                SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy HH:mm:ss", Locale.getDefault());
                editText.setText(sdf.format(calendar.getTime()));
            },
            calendar.get(Calendar.HOUR_OF_DAY),
            calendar.get(Calendar.MINUTE),
            true
        );
        timePickerDialog.show();
    }

    private void crearSolicitud(String carrera, String curso, String fechaSolicitud, String fechaUso,
                                String aula, String horaDe, String horaAsta, String celular,
                                String equipoId, String observaciones, String recepcionistaEntrega,
                                String recepcionistaRecibe, boolean revisionCompleto, String usuarioId) {
        new Thread(() -> {
            try {
                URL url = new URL(urlApi + "/solicitud");
                HttpURLConnection conn = (HttpURLConnection) url.openConnection();
                conn.setRequestMethod("POST");
                conn.setRequestProperty("Content-Type", "application/json");
                conn.setDoOutput(true);

                JSONObject jsonBody = new JSONObject();
                jsonBody.put("carrera", carrera);
                jsonBody.put("curso", curso);
                jsonBody.put("fechaSolicitud", fechaSolicitud);
                jsonBody.put("fechaUso", fechaUso);
                jsonBody.put("aula", aula);
                jsonBody.put("horaDe", horaDe);
                jsonBody.put("horaAsta", horaAsta);
                jsonBody.put("celular", celular);

                JSONArray equiposArray = new JSONArray();
                JSONObject equipoObj = new JSONObject();
                equipoObj.put("id", Integer.parseInt(equipoId));
                equiposArray.put(equipoObj);
                jsonBody.put("equipos", equiposArray);

                jsonBody.put("observaciones", observaciones);
                jsonBody.put("recepcionistaEntrega", recepcionistaEntrega);
                jsonBody.put("recepcionistaRecibe", recepcionistaRecibe);
                jsonBody.put("revisionCompleto", revisionCompleto);

                JSONObject usuarioObj = new JSONObject();
                usuarioObj.put("id", Integer.parseInt(usuarioId));
                jsonBody.put("usuario", usuarioObj);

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
                        Toast.makeText(CrearSolicitud.this, "Solicitud creada exitosamente", Toast.LENGTH_SHORT).show();
                        finish();
                    } else {
                        Toast.makeText(CrearSolicitud.this, "Error al crear solicitud", Toast.LENGTH_SHORT).show();
                    }
                });

            } catch (Exception e) {
                runOnUiThread(() -> Toast.makeText(CrearSolicitud.this, "Error de conexión: " + e.getMessage(), Toast.LENGTH_SHORT).show());
            }
        }).start();
    }
}
