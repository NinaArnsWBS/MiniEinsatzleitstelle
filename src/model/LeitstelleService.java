package model;

import com.mysql.cj.jdbc.MysqlDataSource;

import java.sql.*;
import java.util.ArrayList;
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

	public List<Fahrzeug> selectFahrzeuge() throws SQLException
	{
		List<Fahrzeug> fahrzeuge = new ArrayList<>();

		try (Connection connection = getConnection();
			 Statement statement = connection.createStatement())
		{
			ResultSet resultSet = statement.executeQuery("SELECT * FROM Fahrzeug");

			while (resultSet.next())
			{
				int fahrzeugId = resultSet.getInt("FahrzeugId");
				String funkrufname = resultSet.getString("Funkrufname");
				String fahrzeugTypString = resultSet.getString("Fahrzeugtyp");
				FahrzeugTyp fahrzeugTyp = FahrzeugTyp.valueOf(fahrzeugTypString);
				String statusString = resultSet.getString("Status");
				FahrzeugStatus status = FahrzeugStatus.valueOf(statusString);

				Fahrzeug f = new Fahrzeug(fahrzeugId, funkrufname, fahrzeugTyp, status);
				fahrzeuge.add(f);
			}
		}

		return fahrzeuge;
	}

	public List<Einsatz> selectEinsätze()
	{
		return null;
	}

	public void insertEinsatz(Einsatz einsatz)
	{

	}

	public void updateFahrzeug(Fahrzeug fahrzeug) throws SQLException
	{
		String sql = """
		UPDATE Fahrzeug
		SET Status = ?
		WHERE FahrzeugID = ?
		""";

		try (Connection connection = getConnection();
			 PreparedStatement statement = connection.prepareStatement(sql))
		{
			statement.setString(1, fahrzeug.getStatus().name());
			statement.setInt(2, fahrzeug.getFahrzeugId());

			statement.executeUpdate();
		}
	}

	public void updateEinsatz(Einsatz einsatz)
	{

	}

	public void insertFahrzeugzuweisung(Einsatz einsatz, Fahrzeug fahrzeug)
	{

	}
}
