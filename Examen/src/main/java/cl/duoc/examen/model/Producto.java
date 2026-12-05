package cl.duoc.examen.model;

public class Producto extends ReservaFoto {
    public static final String ESCALA_PEQUENA = "Pequeña";
    public static final String ESCALA_GRANDE = "Grande";
    public static final String EDICION_BASICA = "Básica";
    public static final String EDICION_AVANZADA = "Avanzada";

    private String escala;
    private String edicion;

    public Producto(String codigo, String descripcion, int sesiones, String estado,
                    Cliente cliente, String escala, String edicion) {
        super(codigo, descripcion, sesiones, estado, cliente);
        setEscala(escala);
        setEdicion(edicion);
    }

    public String getEscala() { return escala; }
    public String getEdicion() { return edicion; }

    public void setEscala(String escala) {
        if (!ESCALA_PEQUENA.equals(escala) && !ESCALA_GRANDE.equals(escala)) {
            throw new IllegalArgumentException("Selecciona una escala válida.");
        }
        this.escala = escala;
    }

    public void setEdicion(String edicion) {
        if (!EDICION_BASICA.equals(edicion) && !EDICION_AVANZADA.equals(edicion)) {
            throw new IllegalArgumentException("Selecciona un tipo de edición válido.");
        }
        this.edicion = edicion;
    }

    @Override public String getTipo() { return "Producto"; }

    @Override
    public int calcularValor() {
        int tarifaEscala = ESCALA_PEQUENA.equals(escala) ? 2000 : 3500;
        int recargoEdicion = EDICION_AVANZADA.equals(edicion) ? 500 : 0;
        return getSesiones() * (tarifaEscala + recargoEdicion);
    }

    @Override
    public String obtenerResumen() {
        return "Fotografía de producto, escala " + escala.toLowerCase() + ", edición "
                + edicion.toLowerCase() + ", " + getSesiones() + " sesión(es).";
    }
}
