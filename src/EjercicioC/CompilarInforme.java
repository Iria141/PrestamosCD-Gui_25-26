package EjercicioC;
import net.sf.jasperreports.engine.JasperCompileManager;

public class CompilarInforme {
    public static void main(String[] args) throws Exception {
        JasperCompileManager.compileReportToFile(
            "src/reports/informe.jrxml",
            "src/reports/informe.jasper"
        );
        System.out.println("Informe compilado correctamente!");
    }
}