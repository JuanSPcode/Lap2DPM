package com.example.lab2.Entitys;

import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity(tableName = "categoria")
public class Categoria {

    @PrimaryKey(autoGenerate = true)
    public int idCategoria;

    public String nombre;
}