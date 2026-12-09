package model;

import javax.swing.table.AbstractTableModel;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

public class EinsatzTableModel extends AbstractTableModel
{
	private List<Einsatz> einsätze = new ArrayList<>();

	private final String[] columns = {
	"ID", "Stichwort",
	"Einsatzort", "Status",
	"Startzeit", "Endzeit", "Fahrzeuge" };

	public void setEinsätze(List<Einsatz> einsätze)
	{
		this.einsätze = einsätze;
		fireTableDataChanged();
	}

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
			case 6 -> e.getFahrzeuge().stream()
						.map(Fahrzeug::getFunkrufname)
						.collect(Collectors.joining(", "));
			default -> "";
		};

	}

	public Einsatz getEinsatzAt(int row)
	{
		return einsätze.get(row);
	}
}
