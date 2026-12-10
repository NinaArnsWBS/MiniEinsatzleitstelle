package controller;

import model.Einsatz;

/**
 * Listener-Interface zum Abonnieren des EinsatzBeendet-Events
 */
public interface EinsatzListener
{
	/**
	 * Wird vom Event-Publisher aufgerufen, wenn ein Einsatz beendet ist.
	 * @param einsatz Der beendete Einsatz.
	 */
	public abstract void onEinsatzBeendet(Einsatz einsatz);

}
