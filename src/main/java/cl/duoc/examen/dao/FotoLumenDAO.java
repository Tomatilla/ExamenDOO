package cl.duoc.examen.dao;

import cl.duoc.examen.model.*;

import java.util.List;

public interface FotoLumenDAO {
    List<Cliente> listarClientes() throws PersistenciaException;

    void insertarCliente(Cliente c) throws PersistenciaException;

    void actualizarCliente(Cliente c) throws PersistenciaException;

    void eliminarCliente(String codigo) throws PersistenciaException;

    boolean existeCodigoCliente(String codigo) throws PersistenciaException;

    int contarReservasDeCliente(String codigoCliente) throws PersistenciaException;

    List<ReservaFoto> listarReservas() throws PersistenciaException;

    /**
     * sobrecaarga
     */
    List<ReservaFoto> listarReservas(String codigoCliente) throws PersistenciaException;

    void insertarReserva(ReservaFoto r) throws PersistenciaException;

    void actualizarReserva(ReservaFoto r) throws PersistenciaException;

    void eliminarReserva(String codigo) throws PersistenciaException;

    boolean existeCodigoReserva(String codigo) throws PersistenciaException;

    String siguienteCodigoReserva() throws PersistenciaException;

    String siguienteCodigoCliente() throws PersistenciaException;
}
