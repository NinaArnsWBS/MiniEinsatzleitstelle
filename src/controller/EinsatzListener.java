package controller;

import model.Einsatz;

/**
 * Listener-Interface zum Abonnieren des EinsatzBeendet-Events
 */
public interface EinsatzListener
{
	public abstract void onEinsatzBeendet(Einsatz einsatz);

}
