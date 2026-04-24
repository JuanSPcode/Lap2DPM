package com.example.lab2.Entitys;

import androidx.room.ColumnInfo;
import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity(tableName = "persona")
public class Persona {

    @PrimaryKey(autoGenerate = true)
    public int idPersona;

    @ColumnInfo(name = "nombre")
    public String nombre;

    @ColumnInfo(name = "contacto")
    public String contacto;
}
