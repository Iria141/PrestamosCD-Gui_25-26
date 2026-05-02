package EjercicioA;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;


public class Conexion {
    private static final String URL = "jdbc:mysql://192.168.1.100:3306/PrestamosCDs";
    private static final String USER = "iria";
    private static final String PASSWORD = "secreto";
    private static Connection conDB = null;

    public Conexion () {
        try {
            // Registamos el driver
            Class.forName("com.mysql.cj.jdbc.Driver");
        } catch (Exception e) {
            System.out.println("No se ha encontrado el driver JDBC");
        }
    }
    
    public static Connection getConexion() {
        if (conDB == null) {
            try {
                // Obtenemos la conexion
                conDB = DriverManager.getConnection(URL, USER, PASSWORD);
            } catch (SQLException sqle) {
                System.out.println("SQLException: " + sqle.getMessage());
                System.out.println("SQLState: " + sqle.getSQLState());
                System.out.println("VendorError: " + sqle.getErrorCode());
            }
        }
        // Devolvemos un objeto Connection
        return conDB;
    }
	
    // Desconecta de la base de datos y libera recurso
    public static void desconecta() {
        if (conDB != null) {
            try {
                conDB.close();
                conDB = null;
            } catch (SQLException sqle) {
                System.out.println("SQLException: " + sqle.getMessage());
                System.out.println("SQLState: " + sqle.getSQLState());
                System.out.println("VendorError: " + sqle.getErrorCode());
            }
        }
    }
}
