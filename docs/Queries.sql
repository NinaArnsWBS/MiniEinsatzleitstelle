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
(2, 'NEF-1', 'NEF', 'VERFÜGBAR'),
(3, 'LF-1', 'LF', 'VERFÜGBAR');

SELECT * FROM Fahrzeug;

CREATE TABLE Einsatz (
    EinsatzID INT PRIMARY KEY,
    Stichwort VARCHAR(100) NOT NULL,
    Einsatzort VARCHAR(500) NOT NULL,
    Status VARCHAR(20) NOT NULL,
    Startzeit DATETIME NOT NULL,
    Endzeit DATETIME
);

CREATE TABLE Fahrzeugzuweisung (
    EinsatzID INT,
    FahrzeugID INT,
    PRIMARY KEY (EinsatzID, FahrzeugID),
    FOREIGN KEY (EinsatzID) REFERENCES Einsatz (EinsatzID),
    FOREIGN KEY (FahrzeugID) REFERENCES Fahrzeug (FahrzeugID)
);