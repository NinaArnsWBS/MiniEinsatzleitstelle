package controller;

import model.Einsatz;

import java.sql.SQLException;

public interface EinsatzListener
{
	public abstract void einsatzBeenden(Einsatz einsatz) throws SQLException;

}
