package model;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Model-Klasse für die Einsätze.
 */
public class Einsatz
{
	private final int einsatzId;
	private final String stichwort;
	private final String einsatzort;
	private EinsatzStatus status;
	private final LocalDateTime startzeit;
	private LocalDateTime endzeit;
	private final List<Fahrzeug> fahrzeuge = new ArrayList<>(); // Im Multi-User-Betrieb (das heißt, mehrere Programme laufen parallel auf derselben Datenbank) würden wir hier eher IDs anstatt Objekte speichern, da es dann einfacher ist, die Daten aktuell zu halten.

	public Einsatz(int einsatzId, String stichwort, String einsatzort, EinsatzStatus status, LocalDateTime startzeit)
	{
		this.einsatzId = einsatzId;
		this.stichwort = stichwort;
		this.einsatzort = einsatzort;
		this.status = status;
		this.startzeit = startzeit;
	}

	public int getEinsatzId()
	{
		return einsatzId;
	}

	public String getStichwort()
	{
		return stichwort;
	}

	public String getEinsatzort()
	{
		return einsatzort;
	}

	public EinsatzStatus getStatus()
	{
		return status;
	}

	public LocalDateTime getStartzeit()
	{
		return startzeit;
	}

	public LocalDateTime getEndzeit()
	{
		return endzeit;
	}

	public List<Fahrzeug> getFahrzeuge()
	{
		return new ArrayList<>(fahrzeuge);
	}

	public void setStatus(EinsatzStatus status)
	{
		this.status = status;
	}

	public void setEndzeit(LocalDateTime endzeit)
	{
		this.endzeit = endzeit;
	}

	public void addFahrzeug(Fahrzeug fahrzeug)
	{
		fahrzeuge.add(fahrzeug);
	}

	@Override
	public String toString()
	{
		return "Einsatz{" +
		"einsatzId=" + einsatzId +
		", stichwort='" + stichwort + '\'' +
		", einsatzort='" + einsatzort + '\'' +
		", status=" + status +
		", startzeit=" + startzeit +
		", endzeit=" + endzeit +
		", fahrzeuge=" + fahrzeuge +
		'}';
	}
}
