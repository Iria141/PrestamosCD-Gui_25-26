package EjercicioC;

import java.sql.Connection;

public class PruebaConexion {
    public static void main(String[] args) {
        Conexion conexion = new Conexion();
        try {
            Connection conn = conexion.getConexion();
            if (conn != null) {
                System.out.println("¡Conexión establecida!");
                conn.close();
            } else {
                System.out.println("No se pudo establecer la conexión.");
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}