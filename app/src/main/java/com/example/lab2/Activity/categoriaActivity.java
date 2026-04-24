package com.example.lab2.Activity;

import android.app.AlertDialog;
import android.os.Bundle;
import android.view.View;
import android.widget.ImageButton;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.example.lab2.Entitys.Categoria;
import com.example.lab2.R;
import com.example.lab2.db_prestamo;
import com.google.android.material.textfield.TextInputEditText;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class categoriaActivity extends AppCompatActivity {

    private ImageButton btnAtras;
    private TextInputEditText tiCategoria;

    private final ExecutorService executor = Executors.newSingleThreadExecutor();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_categoria);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        tiCategoria = findViewById(R.id.tiCategoria);
        btnAtras    = findViewById(R.id.imageButton);

        btnAtras.setOnClickListener(v -> finish());
    }

    public void Guardar(View view) {
        String nombre = tiCategoria.getText() != null
                ? tiCategoria.getText().toString().trim()
                : "";

        if (nombre.isEmpty()) {
            new AlertDialog.Builder(this)
                    .setTitle("Campo requerido")
                    .setMessage("Por favor ingresa el nombre de la categoría.")
                    .setPositiveButton("Aceptar", null)
                    .show();
            return;
        }

        Categoria nueva = new Categoria();
        nueva.nombre = nombre;

        executor.execute(() -> {
            long id = db_prestamo.getInstancia(getApplicationContext())
                    .categoriaDAO()
                    .insertar(nueva);

            runOnUiThread(() -> {
                if (id > 0) {
                    new AlertDialog.Builder(this)
                            .setTitle("Categoría guardada")
                            .setMessage("La categoría fue guardada correctamente.")
                            .setPositiveButton("Aceptar", (d, w) -> finish())
                            .show();
                } else {
                    new AlertDialog.Builder(this)
                            .setTitle("Error")
                            .setMessage("No se pudo guardar la categoría. Intenta de nuevo.")
                            .setPositiveButton("Aceptar", null)
                            .show();
                }
            });
        });
    }
}