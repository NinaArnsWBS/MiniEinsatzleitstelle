package view;

import model.Einsatz;
import model.EinsatzTableModel;
import model.Fahrzeug;
import model.FahrzeugTableModel;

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
	private JTextArea fahrzeugHistorieTextArea;
	private JTextArea einsatzHistorieTextArea;

	private EinsatzTableModel einsatzTableModel;
	private FahrzeugTableModel fahrzeugTableModel;

	private void createUIComponents()
	{
		einsatzTableModel = new EinsatzTableModel();
		einsätzeTable = new JTable(einsatzTableModel);

		einsätzeTable.getColumnModel().getColumn(0).setPreferredWidth(1);
		einsätzeTable.getColumnModel().getColumn(2).setPreferredWidth(100);
		einsätzeTable.getColumnModel().getColumn(2).setPreferredWidth(200);

		fahrzeugTableModel = new FahrzeugTableModel();
		fahrzeugeTable = new JTable(fahrzeugTableModel);

		fahrzeugeTable.getColumnModel().getColumn(0).setPreferredWidth(1);

	}

	public void setEinsätze(List<Einsatz> einsätze)
	{
		einsatzTableModel.setEinsätze(einsätze);
	}

	public void addEinsatz(Einsatz einsatz)
	{
		einsatzTableModel.addEinsatz(einsatz);
	}

	public void setFahrzeuge(List<Fahrzeug> fahrzeuge)
	{
		fahrzeugTableModel.setFahrzeuge(fahrzeuge);
	}

	public JPanel getPanel()
	{
		return panel;
	}

	public JButton getEinsatzAnlegenButton()
	{
		return einsatzAnlegenButton;
	}

	public JButton getFahrzeugZuweisenButton()
	{
		return fahrzeugZuweisenButton;
	}

	public Fahrzeug getSelectedFahrzeug()
	{
		int row = fahrzeugeTable.getSelectedRow();

		if (row < 0)
			return null;

		return fahrzeugTableModel.getFahrzeugAt(row);
	}

	public Einsatz getSelectedEinsatz()
	{
		int row = einsätzeTable.getSelectedRow();

		if (row < 0)
			return null;

		return einsatzTableModel.getEinsatzAt(row);
	}

	public void updateTables()
	{
		einsatzTableModel.fireTableDataChanged();
		fahrzeugTableModel.fireTableDataChanged();
	}

	public void fehlerAnzeigen(String nachricht)
	{
		JOptionPane.showMessageDialog(panel, nachricht, "Fehler", JOptionPane.ERROR_MESSAGE);
	}
}
