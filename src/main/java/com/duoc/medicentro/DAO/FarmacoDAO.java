package com.duoc.medicentro.DAO;

import com.duoc.medicentro.Models.Farmaco;
import com.duoc.medicentro.Models.Paciente;

import java.util.List;

public interface FarmacoDAO {

    // Obtener todos los fármacos de la base de datos
    List<Farmaco> obtenerTodo() throws PersistenciaException;
    List<Paciente> obtenerPacientes() throws PersistenciaException;

    // Guardar registro a la DB
    void insertar(Farmaco farmaco) throws PersistenciaException;

    // Modificar registro en la DB
    void actualizar(Farmaco farmaco) throws PersistenciaException;

    // Eliminar registro de la DB
    void eliminar(int id) throws PersistenciaException;

    void avanzarEstado(int id) throws PersistenciaException;
}
