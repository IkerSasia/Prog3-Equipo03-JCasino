package jcasino.db;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.PreparedStatement;
import jcasino.dominio.Jugador;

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
		
		String sqlMovimientos = "CREATE TABLA IF NOT EXISTS movimientos ("
				+ "id INTEGER PRIMARY KEY AUTOINCREMENT ,"
				+ "usuario_id INTEGER NOT NULL, "
	            + "fecha TEXT NOT NULL, "
	            + "tipo TEXT NOT NULL, "
	            + "juego TEXT, "
	            + "importe REAL NOT NULL, "
	            + "saldo_posterior REAL NOT NULL, "
	            + "detalle TEXT, "
	            + "FOREIGN KEY (usuario_id) REFERENCES usuarios(id)"
	            + ");";
		
		try (Statement stat = conn.createStatement()) {
		    stat.executeUpdate(sqlUsuarios);
		    stat.executeUpdate(sqlMovimientos);
		}
		
	}
	
	// INSERTAR USUARIOS
	
	public int insertarUsuario(Jugador jugador) throws SQLException{
		
		String plantilla = "INSERT INTO usuarios "
				+ "(nombre_usuario, nombre, apellidos, edad, genero, "
	            + "telefono, correo, contrasenna, dni, saldo) "
				+ "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
		
		try (PreparedStatement stat = conn.prepareStatement(plantilla)) {
			
		}
	}
}
