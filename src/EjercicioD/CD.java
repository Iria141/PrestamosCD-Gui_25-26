package EjercicioD;
import java.awt.EventQueue;

import javax.swing.JFrame;
import javax.swing.JPanel;
import javax.swing.border.EmptyBorder;
import java.awt.Dimension;
import javax.swing.JMenuBar;
import javax.swing.JMenu;
import java.awt.event.KeyEvent;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import javax.swing.JMenuItem;
import javax.swing.JOptionPane;
import javax.swing.JSeparator;
import java.awt.event.ActionListener;
import java.awt.event.ActionEvent;
import javax.swing.JLabel;
import javax.swing.JTextField;
import javax.swing.JTextArea;
import javax.swing.border.EtchedBorder;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.awt.Desktop;
import java.io.File;
import java.sql.Connection;

import net.sf.jasperreports.engine.JasperFillManager;
import net.sf.jasperreports.engine.JasperPrint;
import net.sf.jasperreports.engine.JasperExportManager;

public class CD extends JFrame {

	private static final long serialVersionUID = 1L;
	private BuscarReg dlgBuscar;
	private CDDao cdDao;

	private List<CDBean> CDs;
	private JPanel contentPane;
	private JTextField txtTitulo;
	private JTextField txtAutor;
	private JTextField txtGenero;
	private JTextArea txtPrestamo;
	private String tituloOriginal = null;

	public List<CDBean> getCDs() {
		return CDs;
	}
	
	public CDDao getCDDao() {
		return cdDao;
	}

	public static void main(String[] args) {
		EventQueue.invokeLater(new Runnable() {
			public void run() {
				try {
					CD frame = new CD();
					frame.cargarCDsDeBD();
					frame.setVisible(true);
				} catch (Exception e) {
					e.printStackTrace();
				}
			}
		});
	}

	public CD() {

		setDefaultCloseOperation(JFrame.DO_NOTHING_ON_CLOSE);

		addWindowListener(new WindowAdapter() {
			@Override
			public void windowClosing(WindowEvent e) {
				salir();
			}
		});

		CDs = new ArrayList<>();
		cdDao = new CDDao();
		new Conexion();

		setResizable(false);
		setTitle("CDs - Control de préstamos");
		setBounds(100, 100, 450, 300);

		JMenuBar menuBar = new JMenuBar();
		setJMenuBar(menuBar);

		// --- Menu Archivo ---
		JMenu mnArchivo = new JMenu("Archivo");
		mnArchivo.setMnemonic(KeyEvent.VK_A);
		menuBar.add(mnArchivo);

		JMenuItem mntmAnadirReg = new JMenuItem("Añadir Registro");
		mntmAnadirReg.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent e) {
				String titulo = txtTitulo.getText();
				if (titulo.isBlank()) {
					JOptionPane.showMessageDialog(null, "El campo titulo no puede estar vacio");
					return;
				}
				String autor = txtAutor.getText();
				String genero = txtGenero.getText();
				String descripcion = txtPrestamo.getText();

				CDBean newCD = new CDBean(titulo, autor, genero, descripcion);
				cdDao.insertar(newCD);
				CDs.add(newCD);
				Collections.sort(CDs);

				if (dlgBuscar != null && dlgBuscar.isVisible())
					dlgBuscar.actualizarLista();

				JOptionPane.showMessageDialog(null, "Se ha añadido el CD a la colección");
			}
		});
		mntmAnadirReg.setName("mntmAnadirReg");
		mnArchivo.add(mntmAnadirReg);

		JMenuItem mntmBuscarReg = new JMenuItem("Buscar Registro");
		mntmBuscarReg.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent e) {
				mostrarBusqueda();
			}
		});
		mntmBuscarReg.setName("mntmBuscarReg");
		mnArchivo.add(mntmBuscarReg);

		JSeparator separator = new JSeparator();
		mnArchivo.add(separator);

		JMenuItem mntmSalir = new JMenuItem("Salir");
		mntmSalir.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent arg0) {
				salir();
			}
		});
		mnArchivo.add(mntmSalir);

		// --- Menu Informes ---
		JMenu mnInformes = new JMenu("Informes");
		mnInformes.setMnemonic(KeyEvent.VK_I);
		menuBar.add(mnInformes);

		JMenuItem mntmCompleto = new JMenuItem("Completo");
		mntmCompleto.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent e) {
				generarInforme("Listado completo", "1=1");
			}
		});
		mnInformes.add(mntmCompleto);

		JMenuItem mntmPrestados = new JMenuItem("Prestados");
		mntmPrestados.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent e) {
				generarInforme("Solo prestados", "prestamo IS NOT NULL");
			}
		});
		mnInformes.add(mntmPrestados);

		JMenuItem mntmNoPrestados = new JMenuItem("No prestados");
		mntmNoPrestados.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent e) {
				generarInforme("Solo no prestados", "prestamo IS NULL");
			}
		});
		mnInformes.add(mntmNoPrestados);
		
		// ---Grabar cambios ---
		JMenu mnGrabar = new JMenu("Grabar");
		mnGrabar.setMnemonic(KeyEvent.VK_G);
		menuBar.add(mnGrabar);

		JMenuItem mntmGrabarCambios = new JMenuItem("Grabar cambios");
		mntmGrabarCambios.addActionListener(new ActionListener() {
		    public void actionPerformed(ActionEvent e) {
		        if (tituloOriginal == null) {
		            JOptionPane.showMessageDialog(null, "No hay ningún CD seleccionado para modificar");
		            return;
		        }
		        String titulo = txtTitulo.getText();
		        if (titulo.isBlank()) {
		            JOptionPane.showMessageDialog(null, "El campo titulo no puede estar vacio");
		            return;
		        }
		        String autor = txtAutor.getText();
		        String genero = txtGenero.getText();
		        String descripcion = txtPrestamo.getText();

		        CDBean cdModificado = new CDBean(titulo, autor, genero, descripcion);
		        cdDao.actualizar(cdModificado, tituloOriginal);
		        
		        // Actualizar la lista local
		        for (int i = 0; i < CDs.size(); i++) {
		            if (CDs.get(i).getTitulo().equalsIgnoreCase(tituloOriginal)) {
		                CDs.set(i, cdModificado);
		                break;
		            }
		        }
		        Collections.sort(CDs);
		        tituloOriginal = titulo;
		        
		        if (dlgBuscar != null && dlgBuscar.isVisible())
		            dlgBuscar.actualizarLista();
		            
		        JOptionPane.showMessageDialog(null, "CD actualizado correctamente");
		    }
		});
		mnGrabar.add(mntmGrabarCambios);

		// --- Panel de contenido ---
		contentPane = new JPanel();
		contentPane.setBorder(new EmptyBorder(5, 5, 5, 5));
		setContentPane(contentPane);
		contentPane.setLayout(null);

		JLabel lblTitulo = new JLabel("Titulo");
		lblTitulo.setBounds(20, 20, 50, 14);
		contentPane.add(lblTitulo);

		JLabel lblAutor = new JLabel("Autor");
		lblAutor.setBounds(20, 60, 50, 14);
		contentPane.add(lblAutor);

		JLabel lblGenero = new JLabel("Género");
		lblGenero.setBounds(20, 100, 50, 14);
		contentPane.add(lblGenero);

		JLabel lblPrestamo = new JLabel("Préstamo");
		lblPrestamo.setBounds(20, 140, 100, 14);
		contentPane.add(lblPrestamo);

		JLabel jlbCreditos = new JLabel("copyright 2024 - SoftPuig");
		jlbCreditos.setBounds(3, 225, 392, 14);
		contentPane.add(jlbCreditos);

		txtTitulo = new JTextField();
		txtTitulo.setBounds(100, 17, 275, 21);
		txtTitulo.setColumns(10);
		contentPane.add(txtTitulo);

		txtAutor = new JTextField();
		txtAutor.setColumns(10);
		txtAutor.setBounds(100, 57, 275, 21);
		contentPane.add(txtAutor);

		txtGenero = new JTextField();
		txtGenero.setColumns(10);
		txtGenero.setBounds(100, 97, 275, 21);
		contentPane.add(txtGenero);

		txtPrestamo = new JTextArea();
		txtPrestamo.setBorder(new EtchedBorder(EtchedBorder.LOWERED, null, null));
		txtPrestamo.setLineWrap(true);
		txtPrestamo.setBounds(100, 137, 275, 70);
		contentPane.add(txtPrestamo);
	}

	protected void mostrarBusqueda() {
		dlgBuscar = new BuscarReg(this);
		dlgBuscar.setVisible(true);
	}

	public void setRegDatos(int i) {
	    CDBean cd = CDs.get(i);
	    tituloOriginal = cd.getTitulo(); // guardamos el título original
	    txtTitulo.setText(cd.getTitulo());
	    txtAutor.setText(cd.getAutor());
	    txtGenero.setText(cd.getGenero());
	    txtPrestamo.setText(cd.getPrestamo());
	}

	public void salir() {
		int respuesta = JOptionPane.showConfirmDialog(
			null,
			"Esta acción cerrará la aplicación, ¿desea continuar?",
			"Atención",
			JOptionPane.YES_NO_OPTION
		);
		if (respuesta == JOptionPane.YES_OPTION) {
			Conexion.desconecta();
			System.exit(0);
		}
	}

	private void cargarCDsDeBD() {
		try {
			CDs = cdDao.obtenerTodos();
			if (dlgBuscar != null && dlgBuscar.isVisible()) {
				dlgBuscar.actualizarLista();
			}
		} catch (Exception e) {
			System.err.println("Error al cargar CDs desde la base de datos: " + e.getMessage());
		}
	}

	

	private void generarInforme(String subtitulo, String where) {
		try {
			// Ruta al archivo .jasper
			String rutaJasper = "src/reports/informe.jasper";

			// Parametros del informe
			Map<String, Object> parametros = new HashMap<>();
			parametros.put("mi_subtitulo", subtitulo);
			parametros.put("mi_where", where);

			// Conexion a la BD
			Connection conn = Conexion.getConexion();

			// Generar el informe
			JasperPrint jasperPrint = JasperFillManager.fillReport(rutaJasper, parametros, conn);

			// Exportar a PDF
			String rutaPDF = "src/reports/informe_" + subtitulo.replace(" ", "_") + ".pdf";
			JasperExportManager.exportReportToPdfFile(jasperPrint, rutaPDF);

			// Abrir el PDF automaticamente
			File pdfFile = new File(rutaPDF);
			if (Desktop.isDesktopSupported()) {
				Desktop.getDesktop().open(pdfFile);
			}

		} catch (Exception e) {
			JOptionPane.showMessageDialog(null, "Error al generar el informe: " + e.getMessage());
			e.printStackTrace();
		}
	}
}