package controller;

import model.Einsatz;

import javax.swing.*;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ThreadLocalRandom;


public class Einsatzsimulation implements Runnable
{
	private final Einsatz einsatz;

	private final EinsatzListener einsatzListener;

	public Einsatzsimulation(Einsatz einsatz, EinsatzListener einsatzListener)
	{
		this.einsatz = einsatz;
		this.einsatzListener = einsatzListener;

		CompletableFuture.runAsync(this)
		.thenRunAsync(() ->
			SwingUtilities.invokeLater(() -> einsatzListener.einsatzBeenden(einsatz))
		);
	}

	@Override
	public void run()
	{
		try
		{
			int zeit = ThreadLocalRandom.current().nextInt(10000, 20000);
			Thread.sleep(zeit);
		}
		catch (InterruptedException e)
		{
			Thread.currentThread().interrupt();
		}
	}
}
