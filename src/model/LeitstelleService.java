package model;

import com.mysql.cj.jdbc.MysqlDataSource;

import java.sql.*;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

/**
 * DAO/Service-Klasse zur Interaktion mit der Datenbank. Daten können aus der Datenbank abgefragt werden, Daten können aktualisiert werden und neue Daten können in der Datenbank gespeichert werden.
 */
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

	/**
	 * Selektiert alle Fahrzeuge aus der Datenbank und gibt sie als Map zurück.
	 * Key ist die FahrzeugID, Value ist das {@link Fahrzeug}-Objekt.
	 * @return Die Fahrzeuge aus der Datenbank in einer HashMap gespeichert.
	 * @throws SQLException
	 */
	public Map<Integer, Fahrzeug> selectFahrzeuge() throws SQLException
	{
		Map<Integer, Fahrzeug> fahrzeuge = new HashMap<>();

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
				fahrzeuge.put(fahrzeugId, f);
			}
		}

		return fahrzeuge;
	}

	/**
	 * Selektiert alle Einsätze aus der Datenbank und gibt sie als Map zurück.
	 * Key ist die EinsatzID, Value ist das {@link Einsatz}-Objekt.
	 * @return Die Einsätze aus der Datenbank in einer HashMap gespeichert.
	 * @throws SQLException
	 */
	public Map<Integer, Einsatz> selectEinsätze() throws SQLException
	{
		Map<Integer, Einsatz> einsätze = new HashMap<>();

		try (Connection connection = getConnection();
			 Statement statement = connection.createStatement())
		{
			ResultSet resultSet = statement.executeQuery("SELECT * FROM Einsatz");

			while (resultSet.next())
			{
				int einsatzId = resultSet.getInt("EinsatzID");
				String stichwort = resultSet.getString("Stichwort");
				String einsatzort = resultSet.getString("Einsatzort");
				EinsatzStatus status = EinsatzStatus.valueOf(resultSet.getString("Status"));
				LocalDateTime startzeit = resultSet.getObject("Startzeit", LocalDateTime.class);
				LocalDateTime endzeit = resultSet.getObject("Endzeit", LocalDateTime.class);

				Einsatz e = new Einsatz(einsatzId, stichwort, einsatzort, status, startzeit);
				// Der Konstruktor hat keinen Parameter für die Endzeit, darum muss sie nachträglich im Setter gesetzt werden.
				e.setEndzeit(endzeit);

				einsätze.put(einsatzId, e);
			}
		}

		return einsätze;
	}

	/**
	 * Selektiert alle Fahrzeugzuweisungen aus der Datenbank. In der Datenbank sind nur die IDs gespeichert. Über die Keys der Map werden die passenden Objekte ausgewählt. Die Fahrzeuge werden den Einsätzen zugewiesen.
	 * @param einsätze Die bereits geladenen Einsätze.
	 * @param fahrzeuge Die bereits geladenen Fahrzeuge.
	 * @throws SQLException
	 */
	public void selectFahrzeugzuweisungen(Map<Integer, Einsatz> einsätze, Map<Integer, Fahrzeug> fahrzeuge)
	throws SQLException
	{
		String sql = "SELECT * FROM Fahrzeugzuweisung";

		try (Connection connection = getConnection();
			 Statement statement = connection.createStatement())
		{
			ResultSet resultSet = statement.executeQuery(sql);

			while (resultSet.next())
			{
				int einsatzId = resultSet.getInt("EinsatzID");
				int fahrzeugId = resultSet.getInt("FahrzeugID");

				Einsatz e = einsätze.get(einsatzId);
				Fahrzeug f = fahrzeuge.get(fahrzeugId);

				e.addFahrzeug(f);
			}
		}
	}

	/**
	 * Ein neuer Einsatz wird der Datenbank hinzugefügt.
	 * @param einsatz Der Einsatz, der in die Datenbank eingefügt werden soll.
	 * @throws SQLException
	 */
	public void insertEinsatz(Einsatz einsatz) throws SQLException
	{
		String sql = """
		INSERT INTO Einsatz (EinsatzID, Stichwort, Einsatzort, Status, Startzeit)
		VALUES (?,?,?,?,?)
		""";

		try (Connection connection = getConnection();
			 PreparedStatement statement = connection.prepareStatement(sql))
		{
			statement.setInt(1, einsatz.getEinsatzId());
			statement.setString(2, einsatz.getStichwort());
			statement.setString(3, einsatz.getEinsatzort());
			statement.setString(4, einsatz.getStatus().name());
			statement.setObject(5, einsatz.getStartzeit());

			statement.executeUpdate();
		}
	}

	/**
	 * Aktualisiert den Status eines Fahrzeuges in der Datenbank.
	 * @param fahrzeug Das Fahrzeug, das aktualisiert werden soll.
	 * @throws SQLException
	 */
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

	/**
	 * Aktualisiert den Status und die Endzeit eines Einsatzes in der Datenbank.
	 * @param einsatz Der Einsatz, das aktualisiert werden soll.
	 * @throws SQLException
	 */
	public void updateEinsatz(Einsatz einsatz) throws SQLException
	{
		String sql = """
		UPDATE Einsatz
		SET Status = ?,
		Endzeit = ?
		WHERE EinsatzID = ?
		""";

		try (Connection connection = getConnection();
			 PreparedStatement statement = connection.prepareStatement(sql))
		{
			statement.setString(1, einsatz.getStatus().name());
			statement.setObject(2, einsatz.getEndzeit());
			statement.setInt(3, einsatz.getEinsatzId());

			statement.executeUpdate();
		}
	}

	/**
	 * Eine neue Fahrzeugzuweisung wird der Datenbank hinzugefügt.
	 * @param einsatz Der Einsatz, dem das Fahrzeug zugewiesen wird.
	 * @param fahrzeug Das Fahrzeug, das zugewiesen werden soll.
	 * @throws SQLException
	 */
	public void insertFahrzeugzuweisung(Einsatz einsatz, Fahrzeug fahrzeug) throws SQLException
	{
		String sql = "INSERT INTO Fahrzeugzuweisung(EinsatzID, FahrzeugID) VALUES (?,?)";

		try (Connection connection = getConnection();
			 PreparedStatement statement = connection.prepareStatement(sql))
		{
			statement.setInt(1, einsatz.getEinsatzId());
			statement.setInt(2, fahrzeug.getFahrzeugId());

			statement.executeUpdate();
		}
	}

	/**
	 * Selektiert den größten EinsatzID-Wert aus der Einsatz-Tabelle.
	 * @throws SQLException
	 */
	public int selectMaxEinsatzId() throws SQLException
	{
		String sql = "SELECT MAX(EinsatzID) FROM Einsatz";

		try (Connection connection = getConnection();
			 Statement statement = connection.createStatement())
		{
			ResultSet resultSet = statement.executeQuery(sql);
			if (resultSet.next())
				return resultSet.getInt(1);

			return 0;
		}
	}
}
