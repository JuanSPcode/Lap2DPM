package com.example.lab2;

import android.content.Context;

import androidx.room.Database;
import androidx.room.Room;
import androidx.room.RoomDatabase;
import androidx.room.migration.Migration;
import androidx.sqlite.db.SupportSQLiteDatabase;

import com.example.lab2.DAO.ArticuloDAO;
import com.example.lab2.DAO.CategoriaDAO;
import com.example.lab2.DAO.PersonaDAO;
import com.example.lab2.DAO.PrestamoDAO;
import com.example.lab2.Entitys.Articulo;
import com.example.lab2.Entitys.Categoria;
import com.example.lab2.Entitys.Persona;
import com.example.lab2.Entitys.Prestamo;

@Database(
        entities = {
                Articulo.class,
                Categoria.class,
                Persona.class,
                Prestamo.class
        },
        version = 5,
        exportSchema = false
)
public abstract class db_prestamo extends RoomDatabase {

    public abstract ArticuloDAO articuloDAO();
    public abstract CategoriaDAO categoriaDAO();
    public abstract PersonaDAO personaDAO();
    public abstract PrestamoDAO prestamoDAO();

    private static volatile db_prestamo INSTANCE;

    // ── Migración 1 → 2 ────────────────────────────────────────────────────
    static final Migration MIGRATION_1_2 = new Migration(1, 2) {
        @Override
        public void migrate(SupportSQLiteDatabase database) {
            database.execSQL("DROP TABLE IF EXISTS categoria");
            database.execSQL("CREATE TABLE IF NOT EXISTS `categoria` (" +
                    "`idCategoria` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, " +
                    "`nombre` TEXT)");
        }
    };

    // ── Migración 2 → 3 ────────────────────────────────────────────────────
    static final Migration MIGRATION_2_3 = new Migration(2, 3) {
        @Override
        public void migrate(SupportSQLiteDatabase database) {
            database.execSQL("ALTER TABLE articulo ADD COLUMN descripcion TEXT");
            database.execSQL("ALTER TABLE articulo ADD COLUMN idCategoria INTEGER " +
                    "REFERENCES categoria(idCategoria) ON DELETE SET NULL");
            database.execSQL("CREATE INDEX IF NOT EXISTS `index_articulo_idCategoria` " +
                    "ON `articulo` (`idCategoria`)");
        }
    };

    // ── Migración 3 → 4 ────────────────────────────────────────────────────
    static final Migration MIGRATION_3_4 = new Migration(3, 4) {
        @Override
        public void migrate(SupportSQLiteDatabase database) {
            database.execSQL("CREATE TABLE IF NOT EXISTS `persona` (" +
                    "`idPersona` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, " +
                    "`nombre` TEXT, " +
                    "`contacto` TEXT)");
        }
    };

    // ── Migración 4 → 5: crea tabla prestamo ───────────────────────────────
    static final Migration MIGRATION_4_5 = new Migration(4, 5) {
        @Override
        public void migrate(SupportSQLiteDatabase database) {
            database.execSQL("CREATE TABLE IF NOT EXISTS `prestamo` (" +
                    "`idPrestamo`      INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, " +
                    "`idArticulo`      INTEGER NOT NULL, " +
                    "`idPersona`       INTEGER NOT NULL, " +
                    "`fechaPrestamo`   INTEGER NOT NULL, " +
                    "`fechaDevolucion` INTEGER NOT NULL, " +
                    "`devuelto`        INTEGER NOT NULL DEFAULT 0, " +
                    "FOREIGN KEY(`idArticulo`) REFERENCES `articulo`(`idArticulo`) ON DELETE RESTRICT, " +
                    "FOREIGN KEY(`idPersona`)  REFERENCES `persona`(`idPersona`)  ON DELETE RESTRICT)");
            database.execSQL("CREATE INDEX IF NOT EXISTS `index_prestamo_idArticulo` " +
                    "ON `prestamo` (`idArticulo`)");
            database.execSQL("CREATE INDEX IF NOT EXISTS `index_prestamo_idPersona` " +
                    "ON `prestamo` (`idPersona`)");
        }
    };

    public static db_prestamo getInstancia(Context context) {
        if (INSTANCE == null) {
            synchronized (db_prestamo.class) {
                if (INSTANCE == null) {
                    INSTANCE = Room.databaseBuilder(
                                    context.getApplicationContext(),
                                    db_prestamo.class,
                                    "db_prestamo"
                            )
                            .addMigrations(
                                    MIGRATION_1_2,
                                    MIGRATION_2_3,
                                    MIGRATION_3_4,
                                    MIGRATION_4_5
                            )
                            .build();
                }
            }
        }
        return INSTANCE;
    }
}
