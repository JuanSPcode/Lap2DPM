package com.example.lab2.DAO;

import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.Query;
import androidx.room.Update;

import com.example.lab2.Entitys.Categoria;

import java.util.List;

@Dao
public interface CategoriaDAO {

    @Insert
    long insertar(Categoria categoria);

    @Update
    int actualizar(Categoria categoria);

    @Delete
    int eliminar(Categoria categoria);

    @Query("SELECT * FROM categoria ORDER BY nombre ASC")
    List<Categoria> obtenerTodos();

    @Query("SELECT * FROM categoria WHERE idCategoria = :id")
    Categoria obtenerPorId(int id);

    @Query("DELETE FROM categoria WHERE idCategoria = :id")
    int eliminarPorId(int id);

    /** Cuenta cuántos artículos tienen esta categoría asignada */
    @Query("SELECT COUNT(*) FROM articulo WHERE idCategoria = :idCategoria")
    int contarArticulosAsociados(int idCategoria);
}
