package com.example.lab2.Activity;

import android.app.AlertDialog;
import android.app.DatePickerDialog;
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
import com.example.lab2.Entitys.Persona;
import com.example.lab2.Entitys.Prestamo;
import com.example.lab2.R;
import com.example.lab2.db_prestamo;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class PrestamoActivity extends AppCompatActivity {

    private AutoCompleteTextView spinnerArticulo, spinnerPersona;
    private TextInputEditText etFechaPrestamo, etFechaDevolucion;
    private ImageButton btnAtras;

    private List<Articulo> listaArticulos = new ArrayList<>();
    private List<Persona>  listaPersonas  = new ArrayList<>();

    private long fechaPrestamoMs   = 0;
    private long fechaDevolucionMs = 0;

    private final ExecutorService executor = Executors.newSingleThreadExecutor();
    private final Handler mainHandler      = new Handler(Looper.getMainLooper());
    private final SimpleDateFormat sdf     = new SimpleDateFormat("dd/MM/yyyy", Locale.getDefault());

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_prestamo);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        spinnerArticulo   = findViewById(R.id.spinnerArticuloP);
        spinnerPersona    = findViewById(R.id.spinnerPersonaP);
        etFechaPrestamo   = findViewById(R.id.etFechaPrestamoP);
        etFechaDevolucion = findViewById(R.id.etFechaDevolucionP);
        btnAtras          = findViewById(R.id.btnAtrasP);

        btnAtras.setOnClickListener(v -> finish());

        fechaPrestamoMs = System.currentTimeMillis();
        etFechaPrestamo.setText(sdf.format(new Date(fechaPrestamoMs)));

        etFechaPrestamo.setOnClickListener(v -> mostrarDatePicker(true));
        etFechaDevolucion.setOnClickListener(v -> mostrarDatePicker(false));

        TextInputLayout tilFechaPrestamo   = findViewById(R.id.tilFechaPrestamoP);
        TextInputLayout tilFechaDevolucion = findViewById(R.id.tilFechaDevolucionP);
        tilFechaPrestamo.setEndIconOnClickListener(v -> mostrarDatePicker(true));
        tilFechaDevolucion.setEndIconOnClickListener(v -> mostrarDatePicker(false));

        cargarDatos();
    }

    private void mostrarDatePicker(boolean esFechaPrestamo) {
        Calendar cal = Calendar.getInstance();
        new DatePickerDialog(this, (view, year, month, day) -> {
            Calendar seleccionado = Calendar.getInstance();
            seleccionado.set(year, month, day, 0, 0, 0);
            seleccionado.set(Calendar.MILLISECOND, 0);
            long ms = seleccionado.getTimeInMillis();
            String texto = sdf.format(new Date(ms));
            if (esFechaPrestamo) {
                fechaPrestamoMs = ms;
                etFechaPrestamo.setText(texto);
            } else {
                fechaDevolucionMs = ms;
                etFechaDevolucion.setText(texto);
            }
        }, cal.get(Calendar.YEAR), cal.get(Calendar.MONTH), cal.get(Calendar.DAY_OF_MONTH)).show();
    }

    private void cargarDatos() {
        executor.execute(() -> {
            List<Articulo> arts = db_prestamo.getInstancia(getApplicationContext()).articuloDAO().obtenerTodos();
            List<Persona>  pers = db_prestamo.getInstancia(getApplicationContext()).personaDAO().obtenerTodos();

            mainHandler.post(() -> {
                listaArticulos.addAll(arts);
                listaPersonas.addAll(pers);

                List<String> nombresArts = new ArrayList<>();
                for (Articulo a : arts) nombresArts.add(a.nombreArticulo);
                spinnerArticulo.setAdapter(new ArrayAdapter<>(this,
                        android.R.layout.simple_dropdown_item_1line, nombresArts));

                List<String> nombresPersonas = new ArrayList<>();
                for (Persona p : pers) nombresPersonas.add(p.nombre + " (" + p.contacto + ")");
                spinnerPersona.setAdapter(new ArrayAdapter<>(this,
                        android.R.layout.simple_dropdown_item_1line, nombresPersonas));
            });
        });
    }

    public void guardarPrestamo(View view) {
        String selArt  = spinnerArticulo.getText().toString().trim();
        String selPers = spinnerPersona.getText().toString().trim();

        if (selArt.isEmpty()) {
            new AlertDialog.Builder(this)
                    .setTitle("Campo requerido")
                    .setMessage("Selecciona un artículo.")
                    .setPositiveButton("Aceptar", null)
                    .show();
            return;
        }
        if (selPers.isEmpty()) {
            new AlertDialog.Builder(this)
                    .setTitle("Campo requerido")
                    .setMessage("Selecciona una persona.")
                    .setPositiveButton("Aceptar", null)
                    .show();
            return;
        }
        if (fechaPrestamoMs == 0) {
            new AlertDialog.Builder(this)
                    .setTitle("Campo requerido")
                    .setMessage("Selecciona la fecha de préstamo.")
                    .setPositiveButton("Aceptar", null)
                    .show();
            return;
        }
        if (fechaDevolucionMs == 0) {
            new AlertDialog.Builder(this)
                    .setTitle("Campo requerido")
                    .setMessage("Selecciona la fecha de devolución estimada.")
                    .setPositiveButton("Aceptar", null)
                    .show();
            return;
        }
        if (fechaDevolucionMs < fechaPrestamoMs) {
            new AlertDialog.Builder(this)
                    .setTitle("Fecha inválida")
                    .setMessage("La fecha de devolución debe ser igual o posterior a la fecha de préstamo.")
                    .setPositiveButton("Aceptar", null)
                    .show();
            return;
        }

        int idArticulo = -1;
        for (int i = 0; i < listaArticulos.size(); i++) {
            if (listaArticulos.get(i).nombreArticulo.equals(selArt)) {
                idArticulo = listaArticulos.get(i).idArticulo;
                break;
            }
        }
        int idPersona = -1;
        for (int i = 0; i < listaPersonas.size(); i++) {
            String etiqueta = listaPersonas.get(i).nombre + " (" + listaPersonas.get(i).contacto + ")";
            if (etiqueta.equals(selPers)) {
                idPersona = listaPersonas.get(i).idPersona;
                break;
            }
        }

        if (idArticulo == -1 || idPersona == -1) {
            new AlertDialog.Builder(this)
                    .setTitle("Selección inválida")
                    .setMessage("La selección no es válida. Intenta de nuevo.")
                    .setPositiveButton("Aceptar", null)
                    .show();
            return;
        }

        Prestamo nuevo = new Prestamo();
        nuevo.idArticulo      = idArticulo;
        nuevo.idPersona       = idPersona;
        nuevo.fechaPrestamo   = fechaPrestamoMs;
        nuevo.fechaDevolucion = fechaDevolucionMs;
        nuevo.devuelto        = 0;

        executor.execute(() -> {
            long id = db_prestamo.getInstancia(getApplicationContext())
                    .prestamoDAO().insertar(nuevo);

            mainHandler.post(() -> {
                if (id > 0) {
                    new AlertDialog.Builder(this)
                            .setTitle("Préstamo registrado")
                            .setMessage("El préstamo fue registrado correctamente.")
                            .setPositiveButton("Aceptar", (d, w) -> finish())
                            .show();
                } else {
                    new AlertDialog.Builder(this)
                            .setTitle("Error")
                            .setMessage("No se pudo registrar el préstamo. Intenta de nuevo.")
                            .setPositiveButton("Aceptar", null)
                            .show();
                }
            });
        });
    }
}
