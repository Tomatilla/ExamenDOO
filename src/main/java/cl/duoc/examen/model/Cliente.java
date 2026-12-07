package cl.duoc.examen.model;

/** Representa a una persona que solicita servicios fotográficos. */
public class Cliente {
    private final String codigo;
    private String nombre;
    private String correo;

    public Cliente(String codigo, String nombre, String correo) {
        if (codigo == null || codigo.isBlank()) {
            throw new IllegalArgumentException("El código del cliente es obligatorio");
        }
        this.codigo = codigo;
        setNombre(nombre);
        setCorreo(correo);
    }

    public String getCodigo() { return codigo; }
    public String getNombre() { return nombre; }
    public String getCorreo() { return correo; }

    public void setNombre(String nombre) {
        if (nombre== null || nombre.equals(" ")) {
            throw new IllegalArgumentException("El nombre del cliente es obligatorio");
        }
        this.nombre =nombre.trim();
    }

    public void setCorreo(String correo) {
        if (correo ==null || correo.equals(" ")) {
            throw new IllegalArgumentException("Ingresa un correo electrónico válido.");
        }
        this.correo = correo.trim();
    }

    @Override
    public String toString() { return codigo + " - " + nombre; }
}
