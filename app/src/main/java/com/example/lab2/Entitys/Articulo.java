package com.example.lab2.Entitys;

import androidx.room.ColumnInfo;
import androidx.room.Entity;
import androidx.room.ForeignKey;
import androidx.room.Index;
import androidx.room.PrimaryKey;

@Entity(
    tableName = "articulo",
    foreignKeys = @ForeignKey(
        entity = Categoria.class,
        parentColumns = "idCategoria",
        childColumns = "idCategoria",
        onDelete = ForeignKey.SET_NULL
    ),
    indices = {@Index("idCategoria")}
)
public class Articulo {

    @PrimaryKey(autoGenerate = true)
    public int idArticulo;

    @ColumnInfo(name = "nombreArticulo")
    public String nombreArticulo;

    @ColumnInfo(name = "descripcion")
    public String descripcion;

    @ColumnInfo(name = "idCategoria")
    public Integer idCategoria;   // Integer (nullable) para soportar SET_NULL
}