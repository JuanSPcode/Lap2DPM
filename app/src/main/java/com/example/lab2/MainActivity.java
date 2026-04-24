package com.example.lab2;

import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.MenuItem;

import androidx.activity.EdgeToEdge;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.fragment.app.Fragment;

import com.example.lab2.Entitys.Articulo;
import com.example.lab2.Entitys.Categoria;
import com.example.lab2.Entitys.Persona;
import com.example.lab2.Entitys.Prestamo;
import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.android.material.navigation.NavigationBarView;

import java.util.Calendar;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class MainActivity extends AppCompatActivity {

    private static final String PREFS_NAME   = "app_prefs";
    private static final String KEY_SEEDED   = "datos_iniciales_insertados";

    public BottomNavigationView btnNavegar;
    private final ExecutorService executor = Executors.newSingleThreadExecutor();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        SharedPreferences prefs = getSharedPreferences(PREFS_NAME, MODE_PRIVATE);
        if (!prefs.getBoolean(KEY_SEEDED, false)) {
            insertarDatosIniciales();
            prefs.edit().putBoolean(KEY_SEEDED, true).apply();
        }

        btnNavegar = findViewById(R.id.btnNavegation);
        load(new HomeFragment());

        btnNavegar.setOnItemSelectedListener(new NavigationBarView.OnItemSelectedListener() {
            @Override
            public boolean onNavigationItemSelected(@NonNull MenuItem menuItem) {
                if (menuItem.getItemId() == R.id.home) {
                    load(new HomeFragment());
                    return true;
                } else if (menuItem.getItemId() == R.id.articulo) {
                    load(new ArticuloFragment());
                    return true;
                } else if (menuItem.getItemId() == R.id.categoria) {
                    load(new CategoriaFragment());
                    return true;
                } else if (menuItem.getItemId() == R.id.user) {
                    load(new ClienteFragment());
                    return true;
                }
                return false;
            }
        });
    }

    private void insertarDatosIniciales() {
        executor.execute(() -> {
            db_prestamo db = db_prestamo.getInstancia(getApplicationContext());

            // ── Personas ──────────────────────────────────────────────────────
            String[] nombres = {"Cesar", "Alexander", "Garayo", "Juan", "Antonio"};
            long[] idsPersona = new long[nombres.length];
            for (int i = 0; i < nombres.length; i++) {
                Persona p = new Persona();
                p.nombre   = nombres[i];
                p.contacto = "7777-7777";
                idsPersona[i] = db.personaDAO().insertar(p);
            }

            // ── Categorías ────────────────────────────────────────────────────
            String[] cats = {"Teclados", "Bocinas", "PC"};
            long[] idsCategoria = new long[cats.length];
            for (int i = 0; i < cats.length; i++) {
                Categoria c = new Categoria();
                c.nombre = cats[i];
                idsCategoria[i] = db.categoriaDAO().insertar(c);
            }

            int catTeclados = (int) idsCategoria[0];
            int catBocinas  = (int) idsCategoria[1];
            int catPC       = (int) idsCategoria[2];

            // ── Artículos (10) ────────────────────────────────────────────────
            String[][] articulosData = {
                {"Teclado Mecánico Redragon",  "Switches Blue, retroiluminado RGB",        String.valueOf(catTeclados)},
                {"Teclado Logitech K380",      "Teclado inalámbrico compacto Bluetooth",   String.valueOf(catTeclados)},
                {"Teclado Corsair K70",        "Teclado mecánico gaming full-size",         String.valueOf(catTeclados)},
                {"Bocina JBL Flip 6",          "Bocina portátil resistente al agua",        String.valueOf(catBocinas)},
                {"Bocina Sony SRS-XB33",       "Bocina Bluetooth con Extra Bass",           String.valueOf(catBocinas)},
                {"Bocina Bose SoundLink Mini", "Bocina compacta de alta fidelidad",         String.valueOf(catBocinas)},
                {"PC Dell Inspiron",           "Intel Core i5, 16 GB RAM, 512 GB SSD",     String.valueOf(catPC)},
                {"PC HP Pavilion Gaming",      "Ryzen 5, RTX 3050, 8 GB RAM",              String.valueOf(catPC)},
                {"PC Lenovo IdeaCentre",       "Intel i7, 32 GB RAM, 1 TB HDD",            String.valueOf(catPC)},
                {"PC Asus ROG Strix",          "Intel i9, RTX 4070, 64 GB RAM",            String.valueOf(catPC)}
            };

            long[] idsArticulo = new long[articulosData.length];
            for (int i = 0; i < articulosData.length; i++) {
                Articulo a = new Articulo();
                a.nombreArticulo = articulosData[i][0];
                a.descripcion    = articulosData[i][1];
                a.idCategoria    = Integer.parseInt(articulosData[i][2]);
                idsArticulo[i]   = db.articuloDAO().insertar(a);
            }

            // ── Préstamos activos (3) ─────────────────────────────────────────
            // Fechas de préstamo: hoy
            // Fechas de devolución: +7, +14, +30 días
            long ahora = System.currentTimeMillis();
            long dia   = 24L * 60 * 60 * 1000;

            int[][] prestamosData = {
                {(int) idsArticulo[0], (int) idsPersona[0], 7},   // Teclado Mecánico → Cesar, devolver en 7 días
                {(int) idsArticulo[3], (int) idsPersona[2], 14},  // Bocina JBL → Garayo, devolver en 14 días
                {(int) idsArticulo[6], (int) idsPersona[4], 30}   // PC Dell → Antonio, devolver en 30 días
            };

            for (int[] pd : prestamosData) {
                Prestamo pr = new Prestamo();
                pr.idArticulo      = pd[0];
                pr.idPersona       = pd[1];
                pr.fechaPrestamo   = ahora;
                pr.fechaDevolucion = ahora + (pd[2] * dia);
                pr.devuelto        = 0;
                db.prestamoDAO().insertar(pr);
            }
        });
    }

    public void load(Fragment fragment) {
        getSupportFragmentManager().beginTransaction()
                .replace(R.id.fragmen, fragment)
                .commit();
    }
}