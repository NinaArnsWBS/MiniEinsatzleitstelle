package controller;

import model.*;
import view.EinsatzAnlegenDialog;
import view.LeitstelleView;

import javax.swing.*;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Map;

public class LeitstelleController implements EinsatzListener
{
	private final LeitstelleService service;

	private LeitstelleView leitstelleView;

	public LeitstelleController(LeitstelleService service)
	{
		this.service = service;
	}

	public void erstelleUi()
	{
		leitstelleView = new LeitstelleView();

		JFrame frame = new JFrame();
		frame.setContentPane(leitstelleView.getPanel());
		frame.setDefaultCloseOperation(WindowConstants.EXIT_ON_CLOSE);
		frame.setTitle("Mini-Einsatzleitstelle");
		frame.setLocationRelativeTo(null);
		frame.pack();
		frame.setVisible(true);

		leitstelleView.getEinsatzAnlegenButton()
		.addActionListener(e -> onEinsatzAnlegenClick());
		// TODO fahrzeugZuweisenButton abonnieren

		ladeDatenInUi();
	}

	private void ladeDatenInUi()
	{
		try
		{
			Map<Integer, Fahrzeug> fahrzeuge = ladeFahrzeuge();
			Map<Integer, Einsatz> einsätze = ladeEinsätze();
			ladeFahrzeugzuweisungen(einsätze, fahrzeuge);

			leitstelleView.setEinsätze(new ArrayList<>(einsätze.values()));
		}
		catch (SQLException e)
		{
			// TODO Methode in View zur Anzeige von Fehlermeldungen
		}
	}

	@Override
	public void einsatzBeenden(Einsatz einsatz) throws SQLException
	{
		einsatz.setStatus(EinsatzStatus.ABGESCHLOSSEN);
		einsatz.setEndzeit(LocalDateTime.now());
		service.updateEinsatz(einsatz);

		for (Fahrzeug f : einsatz.getFahrzeuge())
		{
			f.setStatus(FahrzeugStatus.VERFÜGBAR);
			service.updateFahrzeug(f);
		}
	}

	public Map<Integer, Einsatz> ladeEinsätze() throws SQLException
	{
		return service.selectEinsätze();
	}

	public Map<Integer, Fahrzeug> ladeFahrzeuge() throws SQLException
	{
		return service.selectFahrzeuge();
	}

	public void ladeFahrzeugzuweisungen(Map<Integer, Einsatz> einsätze,
										Map<Integer, Fahrzeug> fahrzeuge) throws SQLException
	{
		service.selectFahrzeugzuweisungen(einsätze, fahrzeuge);
	}

	public void onEinsatzAnlegenClick()
	{
		EinsatzAnlegenDialog dialog = new EinsatzAnlegenDialog();
		dialog.setLocationRelativeTo(leitstelleView.getPanel());
		dialog.pack();
		dialog.setVisible(true);

		if (dialog.isGespeichert())
		{
			try
			{
				int einsatzId = service.selectMaxEinsatzId() + 1;
				String stichwort = dialog.getStichwort();
				String einsatzort = dialog.getEinsatzort();
				Einsatz e = einsatzAnlegen(einsatzId, stichwort, einsatzort);
				leitstelleView.addEinsatz(e);
			}
			catch (SQLException e)
			{
				// TODO Methode in View zur Anzeige von Fehlermeldungen
			}
		}

	}

	public Einsatz einsatzAnlegen(int id, String stichwort, String einsatzort) throws SQLException
	{
		Einsatz einsatz = new Einsatz(id, stichwort, einsatzort,
									  EinsatzStatus.OFFEN, LocalDateTime.now());

		service.insertEinsatz(einsatz);

		return einsatz;
	}

	public void onFahrzeugZuweisenClick()
	{
		// TODO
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
		fahrzeug.setStatus(FahrzeugStatus.IM_EINSATZ);
		service.updateFahrzeug(fahrzeug);
		service.insertFahrzeugzuweisung(einsatz, fahrzeug);

		if (einsatz.getStatus() == EinsatzStatus.OFFEN)
		{
			einsatz.setStatus(EinsatzStatus.LÄUFT);
			service.updateEinsatz(einsatz);
			// TODO Simulation starten
		}
	}
}
