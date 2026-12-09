package cl.duoc.examen.model;

/**
 * Representa a una persona que solicita servicios fotográficos.
 */
public class Cliente {
    private final String codigo;
    private String nombre;
    private String correo;


    /**
     * Cliente válida correos y codigo, del 0 al 9, y si
     * contiene texto antes
     * del @, después del @, si contiene punto y texto
     * antes y después del punto
     */

    private static final String PATRON_CODIGO = "ENT-[0-9]{4}";
    private static final String PATRON_CORREO = "[^@\\s]+@[^@\\s]+\\.[^@\\s]+";


    public Cliente(String codigo, String nombre, String correo) {
        if (codigo == null || codigo.isBlank()) {
            throw new IllegalArgumentException("El código del cliente es obligatorio");
        }
        this.codigo = codigo;
        setNombre(nombre);
        setCorreo(correo);
    }


    public static boolean esCodigoValido(String codigo) {
        return codigo != null && codigo.matches(PATRON_CODIGO);
    }

    public static boolean esCorreoValido(String correo) {
        return correo != null && correo.trim().matches(PATRON_CORREO);
    }


    public String getCodigo() {
        return codigo;
    }

    public String getNombre() {
        return nombre;
    }

    public String getCorreo() {
        return correo;
    }

    public void setNombre(String nombre) {
        if (nombre == null || nombre.equals(" ")) {
            throw new IllegalArgumentException("El nombre del cliente es obligatorio");
        }
        this.nombre = nombre.trim();
    }

    public void setCorreo(String correo) {
        if (correo == null || correo.equals(" ")) {
            throw new IllegalArgumentException("Ingresa un correo electrónico válido.");
        }
        this.correo = correo.trim();
    }

    @Override
    public String toString() {
        return codigo + " - " + nombre;
    }
}
