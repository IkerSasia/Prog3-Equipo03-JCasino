package jcasino.db;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;

public class BaseDeDatos {
	private Connection conn;
	
	public void conectar() throws SQLException{
		if (conn == null || conn.isClosed()) { // Evitar abrir otra conexion si ya hay una abierta
			conn = DriverManager.getConnection( "jdbc:sqlite:resources/db/jcasino.db");
		}
	}
	
	public void desconectar() throws SQLException{
		if (conn != null && !conn.isClosed()) {  // Comprobamos que haya una conexión abierta 
            conn.close();
		}
		
	}
	
	// Creacion de las tablas
	
	public void crearTablas() throws SQLException {
		String sqlUsuarios = "CREATE TABLE IF NOT EXISTS usuarios (" 
				+ "id INTEGER PRIMARY KEY AUTOINCREMENT, "
				+ "nombre_usuario TEXT NOT NULL UNIQUE, "
				+ "nombre TEXT NOT NULL, "
				+ "apellidos TEXT, "
	            + "edad INTEGER, "
	            + "genero TEXT, "
	            + "telefono TEXT, "
	            + "correo TEXT, "
	            + "contrasenna TEXT NOT NULL, "
	            + "dni TEXT, "
	            + "saldo REAL NOT NULL DEFAULT 0"
	            + ");";
	}
}
