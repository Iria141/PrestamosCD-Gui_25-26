package EjercicioD;


import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.util.Vector;

import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JFrame;
import javax.swing.JPanel;
import javax.swing.border.EmptyBorder;
import javax.swing.JList;
import javax.swing.JOptionPane;
import javax.swing.JScrollPane;
import java.awt.event.ActionListener;
import java.awt.event.ActionEvent;

public class BuscarReg extends JDialog {

	private static final long serialVersionUID = 1L;
	private final JPanel contentPanel = new JPanel();
	private CD ventanaPadre;
	JList lstCDs;

	public BuscarReg(JFrame frame) {
		ventanaPadre = (CD) frame;
		setTitle("Buscar Registro");
		setResizable(false);
		setBounds(100, 100, 450, 300);
		getContentPane().setLayout(new BorderLayout());
		contentPanel.setBorder(new EmptyBorder(5, 5, 5, 5));
		getContentPane().add(contentPanel, BorderLayout.CENTER);
		contentPanel.setLayout(null);

		JScrollPane scPanel = new JScrollPane();
		scPanel.setBounds(17, 21, 247, 220);
		contentPanel.add(scPanel);

		lstCDs = new JList();
		lstCDs.setListData(new Vector<>(ventanaPadre.getCDs()));
		lstCDs.setAutoscrolls(true);
		scPanel.setViewportView(lstCDs);

		JPanel buttonPane = new JPanel();
		buttonPane.setLayout(new FlowLayout(FlowLayout.RIGHT));
		getContentPane().add(buttonPane, BorderLayout.SOUTH);

		JButton okButton = new JButton("Aceptar");
		okButton.setActionCommand("Ok");
		okButton.addActionListener(listenerDialogo);
		okButton.setMnemonic('a');
		buttonPane.add(okButton);
		getRootPane().setDefaultButton(okButton);

		JButton btnBorrar = new JButton("Borrar");
		btnBorrar.setActionCommand("Delete");
		btnBorrar.addActionListener(listenerDialogo);
		btnBorrar.setMnemonic('b');
		buttonPane.add(btnBorrar);

		JButton cancelButton = new JButton("Cancelar");
		cancelButton.setActionCommand("Cancel");
		cancelButton.addActionListener(listenerDialogo);
		cancelButton.setMnemonic('c');
		buttonPane.add(cancelButton);
	}

	ActionListener listenerDialogo = new ActionListener() {
		@Override
		public void actionPerformed(ActionEvent e) {
			gestionarBotones(e);
		}
	};

	protected void gestionarBotones(ActionEvent e) {
		switch (e.getActionCommand()) {
		case "Ok":
			int i = lstCDs.getSelectedIndex();
			if (i >= 0) ventanaPadre.setRegDatos(i);
			break;
		case "Cancel":
			setVisible(false);
			dispose();
			break;
		case "Delete":
		    int j = lstCDs.getSelectedIndex();
		    if (j >= 0) {
		        int respuesta = JOptionPane.showConfirmDialog(null,
		                "Esta acción eliminará el CD de la colección, ¿desea continuar?",
		                "Atención", JOptionPane.YES_NO_OPTION);
		        if (respuesta == JOptionPane.YES_OPTION) {
		            CDBean cd = ventanaPadre.getCDs().get(j);
		            ventanaPadre.getCDDao().eliminar(cd.getTitulo()); // eliminar de BD
		            ventanaPadre.getCDs().remove(j);
		            this.actualizarLista();
		        }
		    }
		    break;
		}
	}

	public void actualizarLista() {
		lstCDs.setListData(new Vector<>(ventanaPadre.getCDs()));
	}
}