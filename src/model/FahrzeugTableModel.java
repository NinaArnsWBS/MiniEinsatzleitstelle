package model;

import javax.swing.table.AbstractTableModel;
import java.util.ArrayList;
import java.util.List;

/**
 * TableModel-Klasse für die JTable der View.
 */
public class FahrzeugTableModel extends AbstractTableModel
{
	/**
	 * Liste der anzuzeigenden Fahrzeuge.
	 */
	private List<Fahrzeug> fahrzeuge = new ArrayList<>();

	/**
	 * Spaltenüberschriften für die JTable.
	 */
	private final String[] columns = {
		"ID", "Funkrufname", "Fahrzeugtyp", "Status"
	};

	/**
	 * Setzt die Liste der anzuzeigenden Fahrzeuge.
	 * @param fahrzeuge
	 */
	public void setFahrzeuge(List<Fahrzeug> fahrzeuge)
	{
		this.fahrzeuge = fahrzeuge;
		fireTableDataChanged();
	}

	@Override
	public int getRowCount()
	{
		return fahrzeuge.size();
	}

	@Override
	public int getColumnCount()
	{
		return columns.length;
	}

	@Override
	public String getColumnName(int column)
	{
		return columns[column];
	}

	@Override
	public Object getValueAt(int rowIndex, int columnIndex)
	{
		Fahrzeug f = getFahrzeugAt(rowIndex);

		return switch (columnIndex)
		{
			case 0 -> f.getFahrzeugId();
			case 1 -> f.getFunkrufname();
			case 2 -> f.getFahrzeugtyp();
			case 3 -> f.getStatus();
			default -> "";
		};
	}

	/**
	 * Gibt das Fahrzeug-Objekt in der ausgewählten Zeile zurück.
	 * @param row Die in der Tabelle ausgewählte Zeile.
	 */
	public Fahrzeug getFahrzeugAt(int row)
	{
		return fahrzeuge.get(row);
	}
}
