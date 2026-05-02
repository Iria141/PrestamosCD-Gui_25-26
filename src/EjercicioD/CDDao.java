package EjercicioD;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class CDDao {
	
    public CDDao() {
        new Conexion();
    }
    
    public List<CDBean> obtenerTodos() {
        List<CDBean> cds = new ArrayList<>();
        String sql = "SELECT * FROM cds ORDER BY titulo";
        
        try {
            Connection conn = Conexion.getConexion();
            PreparedStatement stmt = conn.prepareStatement(sql);
            ResultSet rs = stmt.executeQuery();
            
            while (rs.next()) {
                CDBean cd = new CDBean(
                    rs.getString("titulo"),
                    rs.getString("autor"),
                    rs.getString("genero"),
                    rs.getString("prestamo")
                );
                cds.add(cd);
            }
        } catch (SQLException e) {
            System.err.println("Error al obtener los CDs: " + e.getMessage());
        }
        return cds;
    }
    
    public void insertar(CDBean cd) {
        String sql = "INSERT INTO cds (titulo, autor, genero, prestamo) VALUES (?, ?, ?, ?)";
        try {
            Connection conn = Conexion.getConexion();
            PreparedStatement stmt = conn.prepareStatement(sql);
            stmt.setString(1, cd.getTitulo());
            stmt.setString(2, cd.getAutor());
            stmt.setString(3, cd.getGenero());
            stmt.setString(4, cd.getPrestamo());
            stmt.executeUpdate();
        } catch (SQLException e) {
            System.err.println("Error al insertar el CD: " + e.getMessage());
        }
    }
    
    public void eliminar(String titulo) {
        String sql = "DELETE FROM cds WHERE titulo = ?";
        try {
            Connection conn = Conexion.getConexion();
            PreparedStatement stmt = conn.prepareStatement(sql);
            stmt.setString(1, titulo);
            stmt.executeUpdate();
        } catch (SQLException e) {
            System.err.println("Error al eliminar el CD: " + e.getMessage());
        }
    }
    
    public void actualizar(CDBean cd, String tituloOriginal) {
        String sql = "UPDATE cds SET titulo=?, autor=?, genero=?, prestamo=? WHERE titulo=?";
        try {
            Connection conn = Conexion.getConexion();
            PreparedStatement stmt = conn.prepareStatement(sql);
            stmt.setString(1, cd.getTitulo());
            stmt.setString(2, cd.getAutor());
            stmt.setString(3, cd.getGenero());
            stmt.setString(4, cd.getPrestamo());
            stmt.setString(5, tituloOriginal);
            stmt.executeUpdate();
        } catch (SQLException e) {
            System.err.println("Error al actualizar el CD: " + e.getMessage());
        }
    }
    
}