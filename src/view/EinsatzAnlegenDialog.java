package view;

import javax.swing.*;
import java.awt.event.*;

/**
 * Dialogfenster zur Eingabe von Stichwort und Einsatzort für neue Einsätze.
 */
public class EinsatzAnlegenDialog extends JDialog
{
	private JPanel contentPane;
	private JButton speichernButton;
	private JButton abbrechenButton;
	private JTextField stichwortTextField;
	private JTextField einsatzortTextField;

	private boolean gespeichert = false;

	/**
	 * Nimmt Einstellungen für das neue Dialogfenster vor.
	 */
	public EinsatzAnlegenDialog()
	{
		setTitle("Einsatz anlegen");
		setContentPane(contentPane);
		setModalityType(ModalityType.APPLICATION_MODAL);
		getRootPane().setDefaultButton(speichernButton);

		// Wenn im Dialog auf Speichern geklickt wird, wird gespeichert auf true gesetzt. Dadurch kann der Controller herausfinden, ob gespeichert wurde oder nicht. Nur wenn gespeichert wurde, wird auch ein neuer Einsatz erstellt.
		speichernButton.addActionListener(e -> {
			gespeichert = true;
			dispose();
		});

		abbrechenButton.addActionListener(e -> dispose());

		setDefaultCloseOperation(DISPOSE_ON_CLOSE);
		addWindowListener(new WindowAdapter()
		{
			public void windowClosing(WindowEvent e)
			{
				dispose();
			}
		});
	}

	public boolean isGespeichert()
	{
		return gespeichert;
	}

	public String getStichwort()
	{
		return stichwortTextField.getText();
	}

	public String getEinsatzort()
	{
		return einsatzortTextField.getText();
	}
}
