DROP DATABASE IF EXISTS MiniEinsatzleitstelle;
CREATE DATABASE MiniEinsatzleitstelle;

USE MiniEinsatzleitstelle;

CREATE TABLE Fahrzeug (
    FahrzeugID INT PRIMARY KEY,
    Funkrufname VARCHAR(100) NOT NULL,
    Fahrzeugtyp CHAR(3) NOT NULL,
    Status VARCHAR(20) NOT NULL
);

INSERT INTO Fahrzeug (FahrzeugID, Funkrufname, Fahrzeugtyp, Status) VALUES 
(1, 'RTW-1', 'RTW', 'VERFÜGBAR'),
(2, 'NEF-1', 'NEF', 'VERFÜGBAR');

SELECT * FROM Fahrzeug