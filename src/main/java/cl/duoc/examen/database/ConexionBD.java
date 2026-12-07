package cl.duoc.examen.database;

import cl.duoc.examen.DAO.PersistenciaException;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class ConexionBD {

    private static final String URL = "";
    private static final String USUARIO = "";
    private static final String CLAVE = "";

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
