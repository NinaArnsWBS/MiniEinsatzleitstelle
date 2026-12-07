package model;

import com.mysql.cj.jdbc.MysqlDataSource;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.List;

public class LeitstelleService
{
	private final MysqlDataSource dataSource = new MysqlDataSource();

	public LeitstelleService()
    {
        dataSource.setUser("root");
        dataSource.setPassword("");

		dataSource.setURL("jdbc:mysql://127.0.0.1:3306/MiniEinsatzleitstelle");
	}

	private Connection getConnection() throws SQLException
    {
        return dataSource.getConnection();
    }

	public List<Fahrzeug> selectFahrzeuge()
	{
		return null;
	}

	public List<Einsatz> selectEinsätze()
	{
		return null;
	}

	public void insertEinsatz(Einsatz einsatz)
	{

	}

	public void updateFahrzeug(Fahrzeug fahrzeug)
	{

	}

	public void updateEinsatz(Einsatz einsatz)
	{

	}
}
