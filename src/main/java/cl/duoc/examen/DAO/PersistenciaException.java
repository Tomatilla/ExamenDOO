package cl.duoc.examen.DAO;

public class PersistenciaException extends Exception {
    public PersistenciaException(String m) {
        super(m);
    }

    public PersistenciaException(String m, Throwable c) {
        super(m, c);
    }
}
