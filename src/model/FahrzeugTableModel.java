package model;

import javax.swing.table.AbstractTableModel;
import java.util.ArrayList;
import java.util.List;

public class FahrzeugTableModel extends AbstractTableModel
{
	private List<Fahrzeug> fahrzeuge = new ArrayList<>();

	private final String[] columns = {
		"ID", "Funkrufname", "Fahrzeugtyp", "Status"
	};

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

	public Fahrzeug getFahrzeugAt(int row)
	{
		return fahrzeuge.get(row);
	}
}
