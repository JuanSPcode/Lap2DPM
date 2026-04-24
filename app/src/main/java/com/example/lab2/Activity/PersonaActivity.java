package com.example.lab2.Activity;

import android.app.AlertDialog;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.View;
import android.widget.ImageButton;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.example.lab2.Entitys.Persona;
import com.example.lab2.R;
import com.example.lab2.db_prestamo;
import com.google.android.material.textfield.TextInputEditText;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class PersonaActivity extends AppCompatActivity {

    private TextInputEditText etNombre, etContacto;
    private ImageButton btnAtras;

    private final ExecutorService executor = Executors.newSingleThreadExecutor();
    private final Handler mainHandler      = new Handler(Looper.getMainLooper());

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_persona);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        etNombre   = findViewById(R.id.etNombrePersona);
        etContacto = findViewById(R.id.etContactoPersona);
        btnAtras   = findViewById(R.id.btnAtrasPersona);

        btnAtras.setOnClickListener(v -> finish());
    }

    public void guardarPersona(View view) {
        String nombre   = etNombre.getText()   != null ? etNombre.getText().toString().trim()   : "";
        String contacto = etContacto.getText() != null ? etContacto.getText().toString().trim() : "";

        if (nombre.isEmpty()) {
            new AlertDialog.Builder(this)
                    .setTitle("Campo requerido")
                    .setMessage("El nombre es obligatorio.")
                    .setPositiveButton("Aceptar", null)
                    .show();
            return;
        }
        if (contacto.isEmpty()) {
            new AlertDialog.Builder(this)
                    .setTitle("Campo requerido")
                    .setMessage("El número de contacto es obligatorio.")
                    .setPositiveButton("Aceptar", null)
                    .show();
            return;
        }

        Persona nueva = new Persona();
        nueva.nombre   = nombre;
        nueva.contacto = contacto;

        executor.execute(() -> {
            long id = db_prestamo.getInstancia(getApplicationContext())
                    .personaDAO()
                    .insertar(nueva);

            mainHandler.post(() -> {
                if (id > 0) {
                    new AlertDialog.Builder(this)
                            .setTitle("Persona guardada")
                            .setMessage("La persona fue registrada correctamente.")
                            .setPositiveButton("Aceptar", (d, w) -> finish())
                            .show();
                } else {
                    new AlertDialog.Builder(this)
                            .setTitle("Error")
                            .setMessage("No se pudo guardar la persona. Intenta de nuevo.")
                            .setPositiveButton("Aceptar", null)
                            .show();
                }
            });
        });
    }
}
