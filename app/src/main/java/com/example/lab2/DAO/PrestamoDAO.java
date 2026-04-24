package com.example.lab2.DAO;

import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.Query;
import androidx.room.Update;

import com.example.lab2.Entitys.Prestamo;
import com.example.lab2.Model.PrestamoConDetalle;

import java.util.List;

@Dao
public interface PrestamoDAO {

    @Insert
    long insertar(Prestamo prestamo);

    @Update
    int actualizar(Prestamo prestamo);

    @Delete
    int eliminar(Prestamo prestamo);

    @Query("SELECT * FROM prestamo WHERE idPrestamo = :id")
    Prestamo obtenerPorId(int id);

    /** Préstamos ACTIVOS (no devueltos) con detalle de artículo y persona */
    @Query("SELECT p.idPrestamo, p.idArticulo, p.idPersona, " +
           "p.fechaPrestamo, p.fechaDevolucion, p.devuelto, " +
           "a.nombreArticulo, pe.nombre AS nombrePersona, pe.contacto " +
           "FROM prestamo p " +
           "INNER JOIN articulo a  ON p.idArticulo = a.idArticulo " +
           "INNER JOIN persona  pe ON p.idPersona  = pe.idPersona " +
           "WHERE p.devuelto = 0 " +
           "ORDER BY p.fechaDevolucion ASC")
    List<PrestamoConDetalle> obtenerActivos();

    /** Préstamos COMPLETADOS (historial) con detalle */
    @Query("SELECT p.idPrestamo, p.idArticulo, p.idPersona, " +
           "p.fechaPrestamo, p.fechaDevolucion, p.devuelto, " +
           "a.nombreArticulo, pe.nombre AS nombrePersona, pe.contacto " +
           "FROM prestamo p " +
           "INNER JOIN articulo a  ON p.idArticulo = a.idArticulo " +
           "INNER JOIN persona  pe ON p.idPersona  = pe.idPersona " +
           "WHERE p.devuelto = 1 " +
           "ORDER BY p.fechaPrestamo DESC")
    List<PrestamoConDetalle> obtenerHistorial();

    /** Marca un préstamo como devuelto */
    @Query("UPDATE prestamo SET devuelto = 1 WHERE idPrestamo = :idPrestamo")
    int marcarDevuelto(int idPrestamo);

    /** Cuenta préstamos activos de un artículo (para bloquear su eliminación) */
    @Query("SELECT COUNT(*) FROM prestamo WHERE idArticulo = :idArticulo AND devuelto = 0")
    int contarPrestamosActivosPorArticulo(int idArticulo);

    /** Cuenta préstamos activos de una persona (para bloquear su eliminación) */
    @Query("SELECT COUNT(*) FROM prestamo WHERE idPersona = :idPersona AND devuelto = 0")
    int contarPrestamosActivosPorPersona(int idPersona);
}
