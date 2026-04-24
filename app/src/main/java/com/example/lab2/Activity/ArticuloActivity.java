package com.example.lab2.Activity;

import android.app.AlertDialog;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.AutoCompleteTextView;
import android.widget.ImageButton;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.example.lab2.Entitys.Articulo;
import com.example.lab2.Entitys.Categoria;
import com.example.lab2.R;
import com.example.lab2.db_prestamo;
import com.google.android.material.textfield.TextInputEditText;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class ArticuloActivity extends AppCompatActivity {

    private TextInputEditText etNombre, etDescripcion;
    private AutoCompleteTextView spinnerCategoria;
    private ImageButton btnAtras;

    private List<Categoria> listaCategorias = new ArrayList<>();
    private final ExecutorService executor  = Executors.newSingleThreadExecutor();
    private final Handler mainHandler       = new Handler(Looper.getMainLooper());

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_articulo);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        etNombre         = findViewById(R.id.etNombreArticulo);
        etDescripcion    = findViewById(R.id.etDescripcionArticulo);
        spinnerCategoria = findViewById(R.id.spinnerCategoriaArticulo);
        btnAtras         = findViewById(R.id.btnAtrasArticulo);

        btnAtras.setOnClickListener(v -> finish());

        cargarCategorias();
    }

    private void cargarCategorias() {
        executor.execute(() -> {
            List<Categoria> cats = db_prestamo.getInstancia(getApplicationContext())
                    .categoriaDAO().obtenerTodos();

            mainHandler.post(() -> {
                listaCategorias.clear();
                listaCategorias.addAll(cats);

                List<String> nombres = new ArrayList<>();
                nombres.add("Sin categoría");
                for (Categoria c : cats) nombres.add(c.nombre);

                ArrayAdapter<String> adapter = new ArrayAdapter<>(
                        this,
                        android.R.layout.simple_dropdown_item_1line,
                        nombres);
                spinnerCategoria.setAdapter(adapter);
                spinnerCategoria.setText("Sin categoría", false);
            });
        });
    }

    public void guardarArticulo(View view) {
        String nombre = etNombre.getText() != null
                ? etNombre.getText().toString().trim() : "";
        String descripcion = etDescripcion.getText() != null
                ? etDescripcion.getText().toString().trim() : "";

        if (nombre.isEmpty()) {
            new AlertDialog.Builder(this)
                    .setTitle("Campo requerido")
                    .setMessage("El nombre del artículo es obligatorio.")
                    .setPositiveButton("Aceptar", null)
                    .show();
            return;
        }

        String catSeleccionada = spinnerCategoria.getText().toString();
        Integer idCatSeleccionada = null;
        for (Categoria c : listaCategorias) {
            if (c.nombre.equals(catSeleccionada)) {
                idCatSeleccionada = c.idCategoria;
                break;
            }
        }

        Articulo nuevo = new Articulo();
        nuevo.nombreArticulo = nombre;
        nuevo.descripcion    = descripcion.isEmpty() ? null : descripcion;
        nuevo.idCategoria    = idCatSeleccionada;

        executor.execute(() -> {
            long id = db_prestamo.getInstancia(getApplicationContext())
                    .articuloDAO().insertar(nuevo);

            mainHandler.post(() -> {
                if (id > 0) {
                    new AlertDialog.Builder(this)
                            .setTitle("Artículo guardado")
                            .setMessage("El artículo fue guardado correctamente.")
                            .setPositiveButton("Aceptar", (d, w) -> finish())
                            .show();
                } else {
                    new AlertDialog.Builder(this)
                            .setTitle("Error")
                            .setMessage("No se pudo guardar el artículo. Intenta de nuevo.")
                            .setPositiveButton("Aceptar", null)
                            .show();
                }
            });
        });
    }
}
