package org.example.testvisualcoworkingnodoone.dao;

import org.example.testvisualcoworkingnodoone.model.ContratoEspacio;

import java.util.List;

public interface ContratoEspacioDAO {

    List<ContratoEspacio> obtenerTodos () throws PersistenciaException;

    void insertar(ContratoEspacio contrato) throws PersistenciaException;

    void actualizar(ContratoEspacio contratoEspacio) throws PersistenciaException;

    void eliminar(String idContrato) throws PersistenciaException;
}