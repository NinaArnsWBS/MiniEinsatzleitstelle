package model;

/**
 * Model-Klasse für die Fahrzeuge.
 */
public class Fahrzeug
{
	private final int fahrzeugId;
	private final String funkrufname;
	private final FahrzeugTyp fahrzeugtyp;
	private FahrzeugStatus status;

	public Fahrzeug(int fahrzeugId, String funkrufname, FahrzeugTyp fahrzeugtyp, FahrzeugStatus status)
	{
		this.fahrzeugId = fahrzeugId;
		this.funkrufname = funkrufname;
		this.fahrzeugtyp = fahrzeugtyp;
		this.status = status;
	}

	public int getFahrzeugId()
	{
		return fahrzeugId;
	}

	public String getFunkrufname()
	{
		return funkrufname;
	}

	public FahrzeugTyp getFahrzeugtyp()
	{
		return fahrzeugtyp;
	}

	public FahrzeugStatus getStatus()
	{
		return status;
	}

	public void setStatus(FahrzeugStatus status)
	{
		this.status = status;
	}

	@Override
	public String toString()
	{
		return "Fahrzeug{" +
		"fahrzeugId=" + fahrzeugId +
		", funkrufname='" + funkrufname + '\'' +
		", fahrzeugtyp=" + fahrzeugtyp +
		", status=" + status +
		'}';
	}
}
