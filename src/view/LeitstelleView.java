package view;

import model.Einsatz;
import model.EinsatzTableModel;

import javax.swing.*;
import java.util.List;

public class LeitstelleView
{
	private JPanel panel;
	private JTable fahrzeugeTable;
	private JTable einsätzeTable;
	private JButton fahrzeugZuweisenButton;
	private JButton einsatzAnlegenButton;
	private JButton csvExportButton;
	private JTextArea textArea1;
	private JTextArea textArea2;

	private EinsatzTableModel einsatzTableModel;

	private void createUIComponents()
	{
		einsatzTableModel = new EinsatzTableModel();
		fahrzeugeTable = new JTable();
		// TODO fahrzeugTableModel erstellen
		einsätzeTable = new JTable(einsatzTableModel);
		einsätzeTable.getColumnModel().getColumn(0).setPreferredWidth(1);
		einsätzeTable.getColumnModel().getColumn(2).setPreferredWidth(100);
		einsätzeTable.getColumnModel().getColumn(2).setPreferredWidth(200);

	}

	public void setEinsätze(List<Einsatz> einsätze)
	{
		einsatzTableModel.setEinsätze(einsätze);
	}

	public void addEinsatz(Einsatz einsatz)
	{
		einsatzTableModel.addEinsatz(einsatz);
	}

	public JPanel getPanel()
	{
		return panel;
	}

	public JButton getEinsatzAnlegenButton()
	{
		return einsatzAnlegenButton;
	}
}
