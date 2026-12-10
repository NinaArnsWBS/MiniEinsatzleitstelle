package controller;

import model.*;
import view.EinsatzAnlegenDialog;
import view.LeitstelleView;

import javax.swing.*;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Map;

/**
 * Zentralstück der Anwendung. Der Controller erzeugt die Oberfläche, ruft den Service auf, um die Datenbank zu aktualisieren und nimmt Benutzerinteraktionen entgegen.
 */
public class LeitstelleController implements EinsatzListener
{
	private final LeitstelleService service;

	private LeitstelleView leitstelleView;

	/**
	 * @param service Die Klasse mit den Datenbank-Methoden.
	 */
	public LeitstelleController(LeitstelleService service)
	{
		this.service = service;
	}

	/**
	 * Erzeugt die LeitstelleView, abonniert die Buttons und lädt anschließend die Daten aus der Datenbank, um sie in der Oberfläche anzuzeigen.
	 */
	public void erstelleUi()
	{
		SwingUtilities.invokeLater(() -> {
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
		});
	}

	/**
	 * Lädt die Daten aus der Datenbank und gibt sie an die View weiter, damit sie dort angezeigt werden.
	 * @see #ladeFahrzeuge()
	 * @see #ladeEinsätze()
	 * @see #ladeFahrzeugzuweisungen(Map, Map)
	 */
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

	/**
	 * Wird vom Event-Publisher aufgerufen, wenn ein Einsatz beendet ist.
	 * @param einsatz Der beendete Einsatz.
	 */
	@Override
	public void onEinsatzBeendet(Einsatz einsatz)
	{
		try
		{
			einsatzBeenden(einsatz);

			if (leitstelleView != null)
			{
				leitstelleView.updateTables();

				String text = String.format("Einsatz %s beendet um %s. Status: %s\n", einsatz.getEinsatzId(), einsatz.getEndzeit().format(DateTimeFormatter.ofPattern("hh:mm:ss")), einsatz.getStatus());
				leitstelleView.addEinsatzHistorie(text);

				for (Fahrzeug f : einsatz.getFahrzeuge())
				{
					text = String.format("Fahrzeug %s freigegeben. Status: %s\n", f.getFahrzeugId(), f.getStatus());
					leitstelleView.addFahrzeugHistorie(text);
				}
			}
		}
		catch (SQLException e)
		{
			System.err.println(e.getMessage());
			if (leitstelleView != null)
				leitstelleView.fehlerAnzeigen(e.getMessage());
		}
	}

	/**
	 * Beendet einen übergebenen Einsatz. Dabei wird der Status auf {@link EinsatzStatus#ABGESCHLOSSEN} gesetzt. Die zugewiesenen Fahrzeuge werden auf {@link FahrzeugStatus#VERFÜGBAR} gesetzt. Gleichzeitig wird die Datenbank aktualisiert.
	 * @param einsatz Der beendete Einsatz
	 * @throws SQLException Wenn beim Aktualisieren der Datenbank Fehler auftreten.
	 */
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

	/**
	 * Lädt die Einsätze aus der Datenbank. Dazu wird das gespeicherte {@link LeitstelleService}-Objekt verwendet.
	 * @return Eine Map mit den erzeugten Einsätzen
	 * @throws SQLException Wenn beim Aktualisieren der Datenbank Fehler auftreten.
	 */
	public Map<Integer, Einsatz> ladeEinsätze() throws SQLException
	{
		return service.selectEinsätze();
	}

	/**
	 * Lädt die Fahrzeuge aus der Datenbank. Dazu wird das gespeicherte {@link LeitstelleService}-Objekt verwendet.
	 * @return Eine Map mit den erzeugten Fahrzeugen
	 * @throws SQLException Wenn beim Aktualisieren der Datenbank Fehler auftreten.
	 */
	public Map<Integer, Fahrzeug> ladeFahrzeuge() throws SQLException
	{
		return service.selectFahrzeuge();
	}

	/**
	 * Lädt die Fahrzeugzuweisungen aus der Datenbank und weist die Fahrzeuge den Einsätzen zu. Dazu wird das gespeicherte {@link LeitstelleService}-Objekt verwendet.
	 * @param einsätze Eine Map der bereits geladenen Einsätze.
	 * @param fahrzeuge Eine Map der bereits geladenen Fahrzeuge.
	 * @throws SQLException Wenn beim Aktualisieren der Datenbank Fehler auftreten.
	 */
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

	/**
	 * Wird aufgerufen, wenn in der {@link LeitstelleView} auf den Einsatz-Anlegen-Button geklickt wird.
	 * Diese Methode erzeugt ein {@link EinsatzAnlegenDialog} und ruft {@link #einsatzAnlegen(int, String, String)} auf, wenn im Dialog gespeichert wird.
	 * Anschließend wird der Einsatz der {@link LeitstelleView } hinzugefügt.
	 */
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
				// Nächste EinsatzID ermitteln
				int einsatzId = service.selectMaxEinsatzId() + 1;
				// Daten aus dem Dialog abfragen
				String stichwort = dialog.getStichwort();
				String einsatzort = dialog.getEinsatzort();
				// Einsatz erzeugen
				Einsatz e = einsatzAnlegen(einsatzId, stichwort, einsatzort);
				// und der View hinzufügen
				leitstelleView.addEinsatz(e);

				String text = String.format("Einsatz %s erzeugt. Startzeit: %s, Status:%s\n", e.getEinsatzId(), e.getStartzeit().format(DateTimeFormatter.ofPattern("hh:mm:ss")), e.getStatus());
				leitstelleView.addEinsatzHistorie(text);

			}
			catch (SQLException e)
			{
				System.err.println(e.getMessage());
				if (leitstelleView != null)
					leitstelleView.fehlerAnzeigen(e.getMessage());
			}
		}

	}

	/**
	 * Erzeugt aus den übergebenen Daten ein {@link Einsatz}-Objekt und fügt es der Datenbank hinzu.
	 * @param id
	 * @param stichwort
	 * @param einsatzort
	 * @return Das erzeugte Einsatz-Objekt
	 * @throws SQLException Wenn beim Aktualisieren der Datenbank Fehler auftreten.
	 */
	public Einsatz einsatzAnlegen(int id, String stichwort, String einsatzort) throws SQLException
	{
		Einsatz einsatz = new Einsatz(id, stichwort, einsatzort,
									  EinsatzStatus.OFFEN, LocalDateTime.now());

		service.insertEinsatz(einsatz);

		return einsatz;
	}

	/**
	 * Wird aufgerufen, wenn in der {@link LeitstelleView} auf den Fahrzeug-Zuweisen-Button geklickt wird.
	 * Diese Methode fragt aus der View den ausgewählten Einsatz und das ausgewählte Fahrzeug ab und ruft {@link #fahrzeugZuweisen(Einsatz, Fahrzeug)} auf. Anschließend wird die View aktualisiert.
	 */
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

				String text = String.format("Fahrzeug %s dem Einsatz %s zugewiesen. Status: %s\n", fahrzeug.getFahrzeugId(), einsatz.getEinsatzId(), einsatz.getStatus());
				leitstelleView.addEinsatzHistorie(text);

				text = String.format("Fahrzeug %s dem Einsatz %s zugewiesen. Status: %s\n", fahrzeug.getFahrzeugId(), einsatz.getEinsatzId(), fahrzeug.getStatus());
				leitstelleView.addFahrzeugHistorie(text);
			}
			catch (SQLException | IllegalArgumentException e)
			{
				System.err.println(e.getMessage());
				leitstelleView.fehlerAnzeigen(e.getMessage());
			}
		}
	}

	/**
	 * Weist das übergebene Fahrzeug dem übergebenen Einsatz zu. Dabei wird das Fahrzeug auf {@link FahrzeugStatus#IM_EINSATZ} gesetzt und der Einsatz wechselt von {@link EinsatzStatus#OFFEN} auf {@link  EinsatzStatus#LÄUFT}. Die Datenbank wird über den {@link LeitstelleService} aktualisiert. Wenn der Status vorher auf OFFEN war, wird auch eine {@link Einsatzsimulation} erzeugt.
	 * @param einsatz
	 * @param fahrzeug
	 * @throws IllegalArgumentException Wenn der übergebene Einsatz schon abgeschlossen ist oder das Fahrzeug nicht verfügbar ist.
	 * @throws SQLException Wenn beim Aktualisieren der Datenbank Fehler auftreten.
	 */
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

		// Wir wollen die Simulation nur bei Zuweisung des ersten Fahrzeugs starten.
		if (einsatz.getStatus() == EinsatzStatus.OFFEN)
		{
			einsatz.setStatus(EinsatzStatus.LÄUFT);
			service.updateEinsatz(einsatz);
			new Einsatzsimulation(einsatz, this);
		}
	}
}
