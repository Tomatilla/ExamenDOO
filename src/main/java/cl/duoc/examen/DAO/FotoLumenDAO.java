package cl.duoc.examen.DAO;

import cl.duoc.examen.model.*;

import java.util.List;

public interface FotoLumenDAO {
    List<Cliente> listarClientes() throws PersistenciaException;

    List<ReservaFoto> listarReservas() throws PersistenciaException;

    void insertarCliente(Cliente c) throws PersistenciaException;

    void insertarReserva(ReservaFoto r) throws PersistenciaException;

    void actualizarReserva(ReservaFoto r) throws PersistenciaException;

    void eliminarReserva(String codigo) throws PersistenciaException;

    boolean existeCodigoReserva(String codigo) throws PersistenciaException;

    String siguienteCodigoReserva() throws PersistenciaException;

    String siguienteCodigoCliente() throws PersistenciaException;
}
