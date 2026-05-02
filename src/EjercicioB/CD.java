package EjercicioB;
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
import java.util.List;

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

	public List<CDBean> getCDs() {
		return CDs;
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

		// IMPORTANTE: DO_NOTHING_ON_CLOSE para que el WindowAdapter controle el cierre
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
	
	public CDDao getCDDao() {
	    return cdDao;
	}
}