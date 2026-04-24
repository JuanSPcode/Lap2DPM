package com.example.lab2.Model;

import androidx.room.ColumnInfo;

/**
 * POJO para el resultado del JOIN entre prestamo, articulo y persona.
 * Room lo mapea automáticamente desde la query en PrestamoDAO.
 */
public class PrestamoConDetalle {

    public int idPrestamo;

    @ColumnInfo(name = "idArticulo")
    public int idArticulo;

    @ColumnInfo(name = "idPersona")
    public int idPersona;

    @ColumnInfo(name = "fechaPrestamo")
    public long fechaPrestamo;

    @ColumnInfo(name = "fechaDevolucion")
    public long fechaDevolucion;

    @ColumnInfo(name = "devuelto")
    public int devuelto;

    /** Nombre del artículo (JOIN con articulo) */
    @ColumnInfo(name = "nombreArticulo")
    public String nombreArticulo;

    /** Nombre de la persona (JOIN con persona) */
    @ColumnInfo(name = "nombrePersona")
    public String nombrePersona;

    /** Contacto de la persona (JOIN con persona) */
    @ColumnInfo(name = "contacto")
    public String contacto;
}
