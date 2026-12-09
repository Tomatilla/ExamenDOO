package cl.duoc.examen.database;

import cl.duoc.examen.dao.PersistenciaException;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class ConexionBD {

    private static final String URL = "jdbc:mysql://localhost:3306/fotolumen";
    private static final String USUARIO = "alumno-eft";
    private static final String CLAVE = "duoc2026";

    private ConexionBD(){
    }

    public static Connection abrir(){
        try{
            return DriverManager.getConnection(URL, USUARIO, CLAVE);
        } catch (SQLException e){
            throw new PersistenciaException("No se pudo abrir la conexion: ", e);
        }
    }
}
