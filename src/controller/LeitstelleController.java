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
		frame.pack();
		frame.setVisible(true);
		frame.setLocationRelativeTo(null);

		leitstelleView.getEinsatzAnlegenButton()
		.addActionListener(e -> onEinsatzAnlegenClick());

		leitstelleView.getFahrzeugZuweisenButton()
		.addActionListener(e -> onFahrzeugZuweisenClick());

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
			leitstelleView.setFahrzeuge(new ArrayList<>(fahrzeuge.values()));
		}
		catch (SQLException e)
		{
			System.err.println(e.getMessage());
			if (leitstelleView != null)
				leitstelleView.fehlerAnzeigen(e.getMessage());
		}
	}

	@Override
	public void einsatzBeenden(Einsatz einsatz)
	{
		try
		{
			beendeEinsatz(einsatz);

			if (leitstelleView != null)
				leitstelleView.updateTables();
		}
		catch (SQLException e)
		{
			System.err.println(e.getMessage());
			if (leitstelleView != null)
				leitstelleView.fehlerAnzeigen(e.getMessage());
		}
	}

	public void beendeEinsatz(Einsatz einsatz) throws SQLException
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

		for (Einsatz e : einsätze.values())
		{
			if (e.getStatus() == EinsatzStatus.LÄUFT)
				new Einsatzsimulation(e, this);
		}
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
				System.err.println(e.getMessage());
				if (leitstelleView != null)
					leitstelleView.fehlerAnzeigen(e.getMessage());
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
		Einsatz einsatz = leitstelleView.getSelectedEinsatz();
		Fahrzeug fahrzeug = leitstelleView.getSelectedFahrzeug();

		if (einsatz != null && fahrzeug != null)
		{
			try
			{
				fahrzeugZuweisen(einsatz, fahrzeug);
				leitstelleView.updateTables();
			}
			catch (SQLException | IllegalArgumentException e)
			{
				System.err.println(e.getMessage());
				if (leitstelleView != null)
					leitstelleView.fehlerAnzeigen(e.getMessage());
			}
		}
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
			new Einsatzsimulation(einsatz, this);
		}
	}
}
