package cl.duoc.examen.model;

/** Datos y comportamientos comunes de cualquier solicitud fotográfica. */
public abstract class ReservaFoto implements Resumible {
    public static final String PENDIENTE = "Pendiente";
    public static final String EN_PROCESO = "En proceso";
    public static final String FINALIZADA = "Finalizada";

    private final String codigo;
    private String descripcion;
    private int sesiones;
    private String estado;
    private Cliente cliente;

    protected ReservaFoto(String codigo, String descripcion, int sesiones,
                          String estado, Cliente cliente) {
        if (codigo == null || !codigo.matches("FOT-[0-9]{4}")) {
            throw new IllegalArgumentException("El código debe tener formato FOT-0001.");
        }
        this.codigo = codigo;
        setDescripcion(descripcion);
        setSesiones(sesiones);
        setEstado(estado == null ? PENDIENTE : estado);
        setCliente(cliente);
    }

    public String getCodigo() { return codigo; }
    public String getDescripcion() { return descripcion; }
    public int getSesiones() { return sesiones; }
    public String getEstado() { return estado; }
    public Cliente getCliente() { return cliente; }

    public void setDescripcion(String descripcion) {
        if (descripcion == null || descripcion.isBlank()) {
            throw new IllegalArgumentException("La descripción es obligatoria.");
        }
        this.descripcion = descripcion.trim();
    }

    public void setSesiones(int sesiones) {
        if (sesiones < 1 || sesiones > 100) {
            throw new IllegalArgumentException("Las sesiones deben estar entre 1 y 100.");
        }
        this.sesiones = sesiones;
    }

    public void setEstado(String estado) {
        if (!PENDIENTE.equals(estado) && !EN_PROCESO.equals(estado) && !FINALIZADA.equals(estado)) {
            throw new IllegalArgumentException("Selecciona un estado válido. (Pendiente / En proceso / Finalizada)");
        }
        this.estado = estado;
    }

    public void setCliente(Cliente cliente) {
        if (cliente == null) {
            throw new IllegalArgumentException("Debes seleccionar un cliente.");
        }
        this.cliente = cliente;
    }

    public abstract String getTipo();
    public abstract int calcularValor();
}
