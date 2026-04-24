package com.example.lab2.Entitys;

import androidx.room.ColumnInfo;
import androidx.room.Entity;
import androidx.room.ForeignKey;
import androidx.room.Index;
import androidx.room.PrimaryKey;

@Entity(
    tableName = "prestamo",
    foreignKeys = {
        @ForeignKey(
            entity = Articulo.class,
            parentColumns = "idArticulo",
            childColumns  = "idArticulo",
            onDelete      = ForeignKey.RESTRICT
        ),
        @ForeignKey(
            entity = Persona.class,
            parentColumns = "idPersona",
            childColumns  = "idPersona",
            onDelete      = ForeignKey.RESTRICT
        )
    },
    indices = {
        @Index("idArticulo"),
        @Index("idPersona")
    }
)
public class Prestamo {

    @PrimaryKey(autoGenerate = true)
    public int idPrestamo;

    @ColumnInfo(name = "idArticulo")
    public int idArticulo;

    @ColumnInfo(name = "idPersona")
    public int idPersona;

    /** Fecha de préstamo en milisegundos (System.currentTimeMillis) */
    @ColumnInfo(name = "fechaPrestamo")
    public long fechaPrestamo;

    /** Fecha estimada de devolución en milisegundos */
    @ColumnInfo(name = "fechaDevolucion")
    public long fechaDevolucion;

    /**
     * Estado: 0 = activo (no devuelto), 1 = devuelto (historial)
     */
    @ColumnInfo(name = "devuelto")
    public int devuelto;
}
