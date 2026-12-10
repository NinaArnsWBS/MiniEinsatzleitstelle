package controller;

import model.Einsatz;

import javax.swing.*;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ThreadLocalRandom;

/**
 * Simuliert einen Einsatz mit Einsatzdauer zwischen 10 und 15 Sekunden.
 * Dabei wird ein Thread über CompletableFuture gestartet und nach Abschluss wird der EinsatzListener aufgerufen.
 */
public class Einsatzsimulation implements Runnable
{
	private final Einsatz einsatz;

	private final EinsatzListener einsatzListener;

	/**
	 * @param einsatz Der Einsatz, der simuliert werden soll.
	 * @param einsatzListener Der Listener, der über Abschluss des Einsatzes benachrichtigt werden möchte.
	 */
	public Einsatzsimulation(Einsatz einsatz, EinsatzListener einsatzListener)
	{
		this.einsatz = einsatz;
		this.einsatzListener = einsatzListener;

		// Startet den Thread über den ForkJoinPool und ruft nach Abschluss die onEinsatzBeendet-Methode des Listeners auf. Dadurch können mehrere Einsätze parallel simuliert werden.
		// SwingUtilities.invokeLater() ist wichtig, damit die Oberfläche immer zuverlässig über den GUI-Thread aktualisiert wird.
		CompletableFuture.runAsync(this)
		.thenRunAsync(() ->
			SwingUtilities.invokeLater(() -> einsatzListener.onEinsatzBeendet(einsatz))
		);
	}

	@Override
	public void run()
	{
		try
		{
			int zeit = ThreadLocalRandom.current().nextInt(10000, 15000);
			System.out.println(zeit);
			Thread.sleep(zeit);
		}
		catch (InterruptedException e)
		{
			Thread.currentThread().interrupt();
		}
	}
}
