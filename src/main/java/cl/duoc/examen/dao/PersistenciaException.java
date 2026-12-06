package cl.duoc.examen.dao;

public class PersistenciaException extends RuntimeException {
    public PersistenciaException(String m) {
        super(m);
    }

    public PersistenciaException(String m, Throwable c) {
        super(m, c);
    }
}
