package model;

import javax.swing.table.AbstractTableModel;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

/**
 * TableModel-Klasse für die JTable der View.
 */
public class EinsatzTableModel extends AbstractTableModel
{
	/**
	 * Liste der anzuzeigenden Einsätze.
	 */
	private List<Einsatz> einsätze = new ArrayList<>();

	/**
	 * Spaltenüberschriften für die JTable.
	 */
	private final String[] columns = {
	"ID", "Stichwort",
	"Einsatzort", "Status",
	"Startzeit", "Endzeit", "Fahrzeuge" };

	/**
	 * Setzt die Liste der anzuzeigenden Einsätze.
	 * @param einsätze
	 */
	public void setEinsätze(List<Einsatz> einsätze)
	{
		this.einsätze = einsätze;
		fireTableDataChanged();
	}

	/**
	 * Fügt einen neuen Einsatz der Liste hinzu und aktualisiert anschließend die Tabelle.
	 * @param einsatz
	 */
	public void addEinsatz(Einsatz einsatz)
	{
		einsätze.add(einsatz);
		fireTableDataChanged();
	}


	@Override
	public int getRowCount()
	{
		return einsätze.size();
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
		Einsatz e = getEinsatzAt(rowIndex);

		return switch (columnIndex)
		{
			case 0 -> e.getEinsatzId();
			case 1 -> e.getStichwort();
			case 2 -> e.getEinsatzort();
			case 3 -> e.getStatus();
			case 4 -> e.getStartzeit();
			case 5 -> e.getEndzeit();
			// In der Tabelle sollen die zugewiesenen Fahrzeuge mit Funkrufname angezeigt werden.
			case 6 -> e.getFahrzeuge().stream()
						.map(Fahrzeug::getFunkrufname)
						.collect(Collectors.joining(", "));
			default -> "";
		};

	}

	/**
	 * Gibt das Einsatz-Objekt in der ausgewählten Zeile zurück.
	 * @param row Die in der Tabelle ausgewählte Zeile.
	 */
	public Einsatz getEinsatzAt(int row)
	{
		return einsätze.get(row);
	}
}
