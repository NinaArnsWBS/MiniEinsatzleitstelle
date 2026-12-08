package controller;

import model.*;

import java.sql.SQLException;
import java.time.LocalDateTime;

public class LeitstelleController implements EinsatzListener
{
	private final LeitstelleService service;

	// TODO: Referenz zur View hinzufügen

	public LeitstelleController(LeitstelleService service)
	{
		this.service = service;
	}

	@Override
	public void einsatzBeenden(Einsatz einsatz)
	{
		einsatz.setStatus(EinsatzStatus.ABGESCHLOSSEN);
		einsatz.setEndzeit(LocalDateTime.now());

		for (Fahrzeug f : einsatz.getFahrzeuge())
			f.setStatus(FahrzeugStatus.VERFÜGBAR);
	}

	public void onEinsatzAnlegenClick()
	{
		// Dialogfenster erstellen und öffnen
		// Speichern-Button abonnieren
	}

	public void onEinsatzAnlegenSpeichernClick()
	{
		// neue ID erzeugen
		// Stichwort abfragen
		// Einsatzort abfragen
		//Einsatz einsatz = einsatzAnlegen(...);
		// Einsatz der Tabelle hinzufügen
	}

	public Einsatz einsatzAnlegen(int id, String stichwort, String einsatzort) throws SQLException
	{
		Einsatz einsatz = new Einsatz(id, stichwort, einsatzort, EinsatzStatus.OFFEN, LocalDateTime.now());

		service.insertEinsatz(einsatz);

		return einsatz;
	}

	public void onFahrzeugZuweisenClick()
	{
		// Fahrzeug aus Tabelle abfragen
		// Einsatz aus Tabelle abfragen
		//fahrzeugZuweisen(...);
	}

	public void fahrzeugZuweisen(Einsatz einsatz, Fahrzeug fahrzeug)
	throws IllegalArgumentException, SQLException
	{
		if (einsatz.getStatus() == EinsatzStatus.ABGESCHLOSSEN)
			throw new IllegalArgumentException("Einsatz bereits abgeschlossen!");

		if (fahrzeug.getStatus() != FahrzeugStatus.VERFÜGBAR)
			throw new IllegalArgumentException("Fahrzeug nicht verfügbar!");

		einsatz.addFahrzeug(fahrzeug);
		service.insertFahrzeugzuweisung(einsatz, fahrzeug);

		fahrzeug.setStatus(FahrzeugStatus.IM_EINSATZ);
		service.updateFahrzeug(fahrzeug);

		if (einsatz.getStatus() == EinsatzStatus.OFFEN)
		{
			einsatz.setStatus(EinsatzStatus.LÄUFT);
			service.updateEinsatz(einsatz);
			// Simulation starten
		}
	}
}
