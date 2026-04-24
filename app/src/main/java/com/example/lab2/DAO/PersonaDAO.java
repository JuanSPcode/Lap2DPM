package com.example.lab2.DAO;

import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.Query;
import androidx.room.Update;

import com.example.lab2.Entitys.Persona;

import java.util.List;

@Dao
public interface PersonaDAO {

    @Insert
    long insertar(Persona persona);

    @Update
    int actualizar(Persona persona);

    @Delete
    int eliminar(Persona persona);

    @Query("SELECT * FROM persona ORDER BY nombre ASC")
    List<Persona> obtenerTodos();

    @Query("SELECT * FROM persona WHERE idPersona = :id")
    Persona obtenerPorId(int id);

    @Query("DELETE FROM persona WHERE idPersona = :id")
    int eliminarPorId(int id);

    /** Cuenta cuántos préstamos (activos o en historial) tiene esta persona.
     *  Se usa para bloquear la eliminación por FK RESTRICT. */
    @Query("SELECT COUNT(*) FROM prestamo WHERE idPersona = :idPersona")
    int contarPrestamosActivos(int idPersona);
}
