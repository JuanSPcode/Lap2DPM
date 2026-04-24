package com.example.lab2.DAO;

import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.Query;
import androidx.room.Update;

import com.example.lab2.Entitys.Articulo;
import com.example.lab2.Model.ArticuloConCategoria;

import java.util.List;

@Dao
public interface ArticuloDAO {

    @Insert
    long insertar(Articulo articulo);

    @Update
    int actualizar(Articulo articulo);

    @Delete
    int eliminar(Articulo articulo);

    @Query("SELECT * FROM articulo ORDER BY nombreArticulo ASC")
    List<Articulo> obtenerTodos();

    @Query("SELECT * FROM articulo WHERE idArticulo = :id")
    Articulo obtenerPorId(int id);

    @Query("DELETE FROM articulo WHERE idArticulo = :id")
    int eliminarPorId(int id);

    /** Cuenta cuántos préstamos (activos o en historial) tiene este artículo.
     *  Se usa para bloquear la eliminación por FK RESTRICT. */
    @Query("SELECT COUNT(*) FROM prestamo WHERE idArticulo = :idArticulo")
    int contarPrestamosActivos(int idArticulo);

    /** Devuelve artículos con el nombre de su categoría (JOIN) */
    @Query("SELECT a.idArticulo, a.nombreArticulo, a.descripcion, a.idCategoria, " +
           "c.nombre AS nombreCategoria " +
           "FROM articulo a " +
           "LEFT JOIN categoria c ON a.idCategoria = c.idCategoria " +
           "ORDER BY a.nombreArticulo ASC")
    List<ArticuloConCategoria> obtenerTodosConCategoria();
}
