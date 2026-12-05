package cl.duoc.examen.model;

public class Retrato extends ReservaFoto {
    public static final String FONDO_SIMPLE = "Simple";
    public static final String FONDO_ESPECIAL = "Especial";

    private int personas;
    private String fondo;

    public Retrato(String codigo, String descripcion, int sesiones, String estado,
                   Cliente cliente, int personas, String fondo) {
        super(codigo, descripcion, sesiones, estado, cliente);
        setPersonas(personas);
        setFondo(fondo);
    }

    public int getPersonas() { return personas; }
    public String getFondo() { return fondo; }

    public void setPersonas(int personas) {
        if (personas < 1 || personas > 500) {
            throw new IllegalArgumentException("La cantidad de personas debe estar entre 1 y 500.");
        }
        this.personas = personas;
    }

    public void setFondo(String fondo) {
        if (!FONDO_SIMPLE.equals(fondo) && !FONDO_ESPECIAL.equals(fondo)) {
            throw new IllegalArgumentException("Selecciona un fondo válido.");
        }
        this.fondo = fondo;
    }

    @Override public String getTipo() { return "Retrato"; }

    @Override
    public int calcularValor() {
        int tarifa = FONDO_SIMPLE.equals(fondo) ? 50 : 150;
        return getSesiones() * personas * tarifa;
    }

    @Override
    public String obtenerResumen() {
        return "Retrato para " + personas + " persona(s), fondo " + fondo.toLowerCase()
                + ", " + getSesiones() + " sesión(es).";
    }
}
