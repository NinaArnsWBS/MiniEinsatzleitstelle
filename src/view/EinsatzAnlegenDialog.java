package view;

import javax.swing.*;
import java.awt.event.*;

public class EinsatzAnlegenDialog extends JDialog
{
	private JPanel contentPane;
	private JButton speichernButton;
	private JButton abbrechenButton;
	private JTextField stichwortTextField;
	private JTextField einsatzortTextField;

	private boolean gespeichert = false;

	public EinsatzAnlegenDialog()
	{
		setTitle("Einsatz anlegen");
		setContentPane(contentPane);
		setModalityType(ModalityType.APPLICATION_MODAL);
		getRootPane().setDefaultButton(speichernButton);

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
