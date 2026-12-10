package view;

import model.Einsatz;
import model.EinsatzTableModel;
import model.Fahrzeug;
import model.FahrzeugTableModel;

import javax.swing.*;
import javax.swing.table.TableColumn;
import java.util.List;

/**
 * Stellt das Hauptfenster der Anwendung dar. Hier werden die verfügbaren Fahrzeuge und die Einsätze angezeigt. Neue Einsätze können angelegt und Fahrzeuge zugewiesen werden.
 */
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

	/**
	 * Ein spezielles Model-Objekt, um die Einsätze in der JTable anzeigen zu können.
	 */
	private EinsatzTableModel einsatzTableModel;
	/**
	 * Ein spezielles Model-Objekt, um die Fahrzeuge in der JTable anzeigen zu können.
	 */
	private FahrzeugTableModel fahrzeugTableModel;

	/**
	 * Die JTable wird manuell instanziiert, damit ihr die TableModel-Objekte zugewiesen werden können. Außerdem werden die Spaltenbreiten eingestellt.
	 */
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

	/**
	 * Weist die übergebenen Einsätze dem {@link EinsatzTableModel} zu.
	 * @param einsätze
	 */
	public void setEinsätze(List<Einsatz> einsätze)
	{
		einsatzTableModel.setEinsätze(einsätze);
	}

	/**
	 * Fügt einen weiteren Einsatz dem {@link EinsatzTableModel} hinzu.
	 * @param einsatz
	 */
	public void addEinsatz(Einsatz einsatz)
	{
		einsatzTableModel.addEinsatz(einsatz);
	}

	/**
	 * Weist die übergebenen Fahrzeuge dem {@link FahrzeugTableModel} zu.
	 * @param fahrzeuge
	 */
	public void setFahrzeuge(List<Fahrzeug> fahrzeuge)
	{
		fahrzeugTableModel.setFahrzeuge(fahrzeuge);
	}

	public JPanel getPanel()
	{
		return panel;
	}

	/**
	 * Gibt den Button zurück, damit der ActionListener zugewiesen werden kann.
	 * @return
	 */
	public JButton getEinsatzAnlegenButton()
	{
		return einsatzAnlegenButton;
	}

	/**
	 * Gibt den Button zurück, damit der ActionListener zugewiesen werden kann.
	 * @return
	 */
	public JButton getFahrzeugZuweisenButton()
	{
		return fahrzeugZuweisenButton;
	}

	/**
	 * Gibt das in der Tabelle ausgewählte Fahrzeug zurück.
	 * @return
	 */
	public Fahrzeug getSelectedFahrzeug()
	{
		int row = fahrzeugeTable.getSelectedRow();

		if (row < 0)
			return null;

		return fahrzeugTableModel.getFahrzeugAt(row);
	}

	/**
	 * Gibt den in der Tabelle ausgewählten Einsatz zurück.
	 * @return
	 */
	public Einsatz getSelectedEinsatz()
	{
		int row = einsätzeTable.getSelectedRow();

		if (row < 0)
			return null;

		return einsatzTableModel.getEinsatzAt(row);
	}

	/**
	 * Aktualisiert die {@link #einsätzeTable} und die {@link #fahrzeugeTable}.
	 * Dies ist notwendig, damit geänderte Daten angezeigt werden. Der {@link controller.LeitstelleController} kann dazu diese Methode aufrufen.
	 */
	public void updateTables()
	{
		einsatzTableModel.fireTableDataChanged();
		fahrzeugTableModel.fireTableDataChanged();
	}

	/**
	 * Methode zur Ausgabe von Fehlermeldungen. Der {@link controller.LeitstelleController} ruft diese Methode in Catch-Blöcken auf.
	 * @param nachricht
	 */
	public void fehlerAnzeigen(String nachricht)
	{
		JOptionPane.showMessageDialog(panel, nachricht, "Fehler", JOptionPane.ERROR_MESSAGE);
	}

	public String getEinsätzeCsv()
	{
		return null;
	}

	public void addEinsatzHistorie(String text)
	{
		einsatzHistorieTextArea.append(text);
	}

	public void addFahrzeugHistorie(String text)
	{
		fahrzeugHistorieTextArea.append(text);
	}
}
