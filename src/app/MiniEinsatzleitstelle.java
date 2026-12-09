package app;

import controller.LeitstelleController;
import model.Einsatz;
import model.Fahrzeug;
import model.LeitstelleService;

import java.sql.SQLException;
import java.util.Map;

public class MiniEinsatzleitstelle
{
	public static void main(String[] args)
	{
		LeitstelleService service = new LeitstelleService();
		LeitstelleController controller = new LeitstelleController(service);

		controller.erstelleUi();



	}

	private void controllerTest(LeitstelleController controller)
	{
		try
		{
			Map<Integer, Einsatz> einsätze = controller.ladeEinsätze();
			Map<Integer, Fahrzeug> fahrzeuge = controller.ladeFahrzeuge();
			controller.ladeFahrzeugzuweisungen(einsätze, fahrzeuge);
			einsätze.values().forEach(System.out::println);
			System.out.println();

			// Einsatz manuell anlegen und ausgeben
			int nextId = einsätze.keySet().stream().max(Integer::compareTo).orElse(0) + 1;
			Einsatz e = controller.einsatzAnlegen(nextId, "Bewusstlose Person",
									  "Stadtpark, am großen Brunnen");
			System.out.println(e);

			// Fahrzeuge zuweisen, ausgeben und Status prüfen
			Fahrzeug f = fahrzeuge.get(1);
			System.out.println(f);
			controller.fahrzeugZuweisen(e, f);
			System.out.println(e);
			System.out.println(f);

			// Einsatz manuell beenden, ausgeben und Status prüfen
			controller.einsatzBeenden(e);
			System.out.println(e);
			System.out.println(f);

		}
		catch (SQLException | IllegalArgumentException e)
		{
			e.printStackTrace();
		}
	}
}
