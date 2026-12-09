package cl.duoc.examen.repository;

import cl.duoc.examen.dao.FotoLumenDAO;
import cl.duoc.examen.dao.MySQLFotoLumenDAO;
import cl.duoc.examen.model.Cliente;
import cl.duoc.examen.model.ReservaFoto;

import java.util.List;
import java.util.Objects;

/**
 * Repository de Foto Lumen.
 *
 * <p>Es la única puerta de entrada de los controladores a los datos: encapsula el
 * {@link FotoLumenDAO} (acceso a MySQL) y concentra las reglas de negocio que antes
 * vivían en el controlador (código único, límite de solicitudes por cliente,
 * validación de correo, no eliminar clientes con solicitudes, etc.).</p>
 *
 * <p>Usa <b>sobrecarga de métodos</b>: {@code registrar}, {@code actualizar} y
 * {@code eliminar} existen para {@link Cliente} y para {@link ReservaFoto};
 * {@code buscarReservas} admite distintos criterios; {@code contarReservas} y
 * {@code calcularValorTotal} trabajan por cliente; y el constructor puede recibir
 * un DAO distinto (útil para pruebas).</p>
 */
public class FotoLumenRepository {

    public static final int LIMITE_SOLICITUDES_POR_CLIENTE = 5;

    private final FotoLumenDAO dao;

    /** Repository por defecto, conectado a MySQL. */
    public FotoLumenRepository() {
        this(new MySQLFotoLumenDAO());
    }

    /** Repository con un DAO a elección (por ejemplo uno en memoria para pruebas). */
    public FotoLumenRepository(FotoLumenDAO dao) {
        this.dao = Objects.requireNonNull(dao, "El DAO es obligatorio.");
    }

    // =====================================================================
    // CLIENTES
    // =====================================================================

    public List<Cliente> listarClientes() {
        return dao.listarClientes();
    }

    /** Registra un cliente nuevo validando formato de código, correo y que no exista. */
    public void registrar(Cliente cliente) {
        validarClienteNuevo(cliente);
        dao.insertarCliente(cliente);
    }

    /** Actualiza nombre y correo de un cliente existente (el código no cambia). */
    public void actualizar(Cliente cliente) {
        validarDatosCliente(cliente);
        dao.actualizarCliente(cliente);
    }

    /**
     * Elimina un cliente. Si todavía tiene solicitudes se rechaza con un mensaje claro,
     * para no dejar solicitudes huérfanas ni depender del error de la base de datos.
     */
    public void eliminar(Cliente cliente) {
        Objects.requireNonNull(cliente, "Debes seleccionar un cliente.");
        int solicitudes = dao.contarReservasDeCliente(cliente.getCodigo());
        if (solicitudes > 0) {
            throw new IllegalArgumentException("No se puede eliminar a " + cliente.getNombre()
                    + " porque tiene " + solicitudes + " solicitud(es) registrada(s)\n"
                    + "elimina o reasigna esas solicitudes primero.");
        }
        dao.eliminarCliente(cliente.getCodigo());
    }

    public String siguienteCodigoCliente() {
        return dao.siguienteCodigoCliente();
    }

    // =====================================================================
    // SOLICITUDES
    // =====================================================================

    /** Registra una solicitud de un cliente que ya existe. */
    public void registrar(ReservaFoto reserva) {
        validarReservaNueva(reserva);
        dao.insertarReserva(reserva);
    }

    /**
     * Registra un cliente nuevo junto con su primera solicitud,
     * se validan ambos antes de uardar
     * si la solicitud falla al guardarse, el cliente se deshace
     */
    public void registrar(Cliente clienteNuevo, ReservaFoto reserva) {
        validarClienteNuevo(clienteNuevo);
        validarReservaNueva(reserva);
        if (!reserva.getCliente().getCodigo().equals(clienteNuevo.getCodigo())) {
            throw new IllegalArgumentException("La solicitud pertenece a otro cliente.");
        }
        dao.insertarCliente(clienteNuevo);
        try {
            dao.insertarReserva(reserva);
        } catch (RuntimeException e) {
            try {
                dao.eliminarCliente(clienteNuevo.getCodigo());
            } catch (RuntimeException ignorada) {
                e.addSuppressed(ignorada);
            }
            throw e;
        }
    }

    public void actualizar(ReservaFoto reserva) {
        Objects.requireNonNull(reserva, "La solicitud es obligatoria.");
        validarLimite(reserva.getCliente().getCodigo(), reserva.getCodigo());
        dao.actualizarReserva(reserva);
    }

    public void eliminar(ReservaFoto reserva) {
        Objects.requireNonNull(reserva, "Debes seleccionar una solicitud.");
        dao.eliminarReserva(reserva.getCodigo());
    }

    /** todas las solicitude */
    public List<ReservaFoto> buscarReservas() {
        return dao.listarReservas();
    }

    public List<ReservaFoto> buscarReservas(String codigoParcial) {
        return buscarReservas(codigoParcial, null);
    }

    /** solicitudes de un cliente */
    public List<ReservaFoto> buscarReservas(Cliente cliente) {
        return buscarReservas(null, cliente);
    }

    public List<ReservaFoto> buscarReservas(String codigoParcial, Cliente cliente) {
        List<ReservaFoto> base = cliente == null
                ? dao.listarReservas()
                : dao.listarReservas(cliente.getCodigo());
        String criterio = codigoParcial == null ? "" : codigoParcial.trim().toLowerCase();
        if (criterio.isEmpty()) return base;
        return base.stream()
                .filter(r -> r.getCodigo().toLowerCase().contains(criterio))
                .toList();
    }

    /** cantidad de solicitudes que tiene cliente */
    public int contarReservas(Cliente cliente) {
        return dao.contarReservasDeCliente(cliente.getCodigo());
    }

    public int calcularValorTotal(Cliente cliente) {
        int total = 0;
        for (ReservaFoto reserva : dao.listarReservas(cliente.getCodigo())) {
            total += reserva.calcularValor();
        }
        return total;
    }

    public String siguienteCodigoReserva() {
        return dao.siguienteCodigoReserva();
    }

    // =====================================================================
    // (reglas de negocio)
    // =====================================================================

    private void validarDatosCliente(Cliente cliente) {
        Objects.requireNonNull(cliente, "El cliente es obligatorio.");
        if (!Cliente.esCorreoValido(cliente.getCorreo())) {
            throw new IllegalArgumentException("Ingresa un correo electrónico válido.");
        }
    }

    private void validarClienteNuevo(Cliente cliente) {
        validarDatosCliente(cliente);
        if (!Cliente.esCodigoValido(cliente.getCodigo())) {
            throw new IllegalArgumentException("El código del cliente debe tener formato ENT-0001.");
        }
        if (dao.existeCodigoCliente(cliente.getCodigo())) {
            throw new IllegalArgumentException("Ya existe un cliente con el código "
                    + cliente.getCodigo() + ". Selecciónalo de la lista.");
        }
    }

    private void validarReservaNueva(ReservaFoto reserva) {
        Objects.requireNonNull(reserva, "La solicitud es obligatoria.");
        if (dao.existeCodigoReserva(reserva.getCodigo())) {
            throw new IllegalArgumentException("Ya existe una solicitud con el código "
                    + reserva.getCodigo() + ".");
        }
        validarLimite(reserva.getCliente().getCodigo(), null);
    }

    /** Un cliente no puede tener más de cinco solicitudes (sin contar la que se está editando). */
    private void validarLimite(String codigoCliente, String codigoExcluido) {
        int cantidad = 0;
        for (ReservaFoto otra : dao.listarReservas(codigoCliente)) {
            if (codigoExcluido == null || !otra.getCodigo().equals(codigoExcluido)) cantidad++;
        }
        if (cantidad >= LIMITE_SOLICITUDES_POR_CLIENTE) {
            throw new IllegalArgumentException(
                    "El cliente ya tiene cinco solicitudes registradas. No puede agregar otra.");
        }
    }
}
