package com.example.lab2.Model;

import androidx.room.ColumnInfo;

/**
 * POJO (no es una @Entity) que Room usa para mapear el resultado
 * del JOIN entre articulo y categoria.
 */
public class ArticuloConCategoria {

    public int idArticulo;

    @ColumnInfo(name = "nombreArticulo")
    public String nombreArticulo;

    @ColumnInfo(name = "descripcion")
    public String descripcion;

    @ColumnInfo(name = "idCategoria")
    public Integer idCategoria;

    @ColumnInfo(name = "nombreCategoria")
    public String nombreCategoria;   // viene del JOIN con categoria
}
