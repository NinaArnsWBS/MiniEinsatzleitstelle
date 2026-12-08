package controller;

import model.Einsatz;


public class Einsatzsimulation implements Runnable
{
	private final Einsatz einsatz;

	private final EinsatzListener einsatzListener;

	public Einsatzsimulation(Einsatz einsatz, EinsatzListener einsatzListener)
	{
		this.einsatz = einsatz;
		this.einsatzListener = einsatzListener;
	}

	@Override
	public void run()
	{

	}
}
