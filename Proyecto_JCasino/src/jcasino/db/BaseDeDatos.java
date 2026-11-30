package jcasino.db;

import java.sql.Connection;

import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDateTime;
import java.sql.PreparedStatement;
import jcasino.dominio.Jugador;
import jcasino.dominio.Administrador;
import java.sql.ResultSet;
import jcasino.dominio.Usuario;
import java.util.ArrayList;
import jcasino.dominio.Movimiento;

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
	            + "saldo REAL NOT NULL DEFAULT 0, "
	            + "tipo TEXT NOT NULL DEFAULT 'JUGADOR'"
	            + ");";
		
		String sqlMovimientos = "CREATE TABLE IF NOT EXISTS movimientos ("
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
			stat.setString(1, jugador.getNombreUsuario());
		    stat.setString(2, jugador.getNombre());
		    stat.setString(3, jugador.getApellidos());
	        stat.setInt(4, jugador.getEdad());
	        stat.setString(5, jugador.getGenero());
	        stat.setString(6, jugador.getTelefono());
	        stat.setString(7, jugador.getCorreo());
	        stat.setString(8, jugador.getContrasenna());
	        stat.setString(9, jugador.getDni());
	        stat.setDouble(10, jugador.getSaldo());

	        return stat.executeUpdate();
		}
	}
	
	// Añadimos el tipo de usuario 
	
	public void anadirTipoUsuario() throws SQLException {
		
		String sql = "ALTER TABLE usuarios "
	            + "ADD COLUMN tipo TEXT NOT NULL DEFAULT 'JUGADOR'";

	    try (Statement stat = conn.createStatement()) {
	        stat.executeUpdate(sql);
	    }
	}
	
	// Creamos metodo para añadir el admin
	
	public int insertarAdministrador(Administrador admin)
	        throws SQLException {

	    String plantilla = "INSERT INTO usuarios "
	            + "(nombre_usuario, nombre, apellidos, edad, genero, "
	            + "telefono, correo, contrasenna, tipo) "
	            + "VALUES (?, ?, ?, ?, ?, ?, ?, ?, 'ADMIN')";

	    try (PreparedStatement stat = conn.prepareStatement(plantilla)) {

	        stat.setString(1, admin.getNombreUsuario());
	        stat.setString(2, admin.getNombre());
	        stat.setString(3, admin.getApellidos());
	        stat.setInt(4, admin.getEdad());
	        stat.setString(5, admin.getGenero());
	        stat.setString(6, admin.getTelefono());
	        stat.setString(7, admin.getCorreo());
	        stat.setString(8, admin.getContrasenna());

	        return stat.executeUpdate();
	    }
	}
	
	// Metodo que nos servira para el INICIO DE SESION 
	
	public Usuario buscarUsuario(String nombreUsuario) throws SQLException {

	    String plantilla =
	            "SELECT * FROM usuarios WHERE nombre_usuario = ?";

	    try (PreparedStatement stat = conn.prepareStatement(plantilla)) {

	        stat.setString(1, nombreUsuario);

	        try (ResultSet rs = stat.executeQuery()) {

	            if (rs.next()) {
	                return crearUsuario(rs);
	            }

	            return null;
	        }
	    }
	}
	
	// Crear un objeto Usuario a partir de los datos de la BD
	private Usuario crearUsuario(ResultSet rs) throws SQLException {

	    String usuario = rs.getString("nombre_usuario");
	    String nombre = rs.getString("nombre");
	    String apellidos = rs.getString("apellidos");
	    int edad = rs.getInt("edad");
	    String genero = rs.getString("genero");
	    String telefono = rs.getString("telefono");
	    String correo = rs.getString("correo");
	    String contrasenna = rs.getString("contrasenna");
	    String tipo = rs.getString("tipo");

	    if ("ADMIN".equals(tipo)) {

	        return new Administrador(usuario, nombre, apellidos,
	                edad, genero, telefono, correo, contrasenna);

	    } else {

	        Jugador jugador = new Jugador(usuario, nombre, apellidos,
	                edad, genero, telefono, correo, contrasenna);

	        jugador.setDni(rs.getString("dni"));
	        jugador.setSaldo(rs.getDouble("saldo"));

	        return jugador;
	    }
	}
	
	// Obtener todos los usuarios de la base de datos
	public ArrayList<Usuario> obtenerUsuarios() throws SQLException {

	    ArrayList<Usuario> usuarios = new ArrayList<Usuario>();

	    String plantilla = "SELECT * FROM usuarios";

	    try (PreparedStatement stat = conn.prepareStatement(plantilla)) {

	        try (ResultSet rs = stat.executeQuery()) {

	            while (rs.next()) {

	                usuarios.add(crearUsuario(rs));
	            }
	        }
	    }

	    return usuarios;
	}
	
	// Método para modificar un dato guardado (Saldo)
	public int actualizarSaldo(Jugador jugador) throws SQLException {
		String plantilla =  "UPDATE usuarios SET saldo = ? "
	            + "WHERE nombre_usuario = ? AND tipo = 'JUGADOR'";
		
		try (PreparedStatement stat = conn.prepareStatement(plantilla)) {
			 stat.setDouble(1, jugador.getSaldo());
		        stat.setString(2, jugador.getNombreUsuario());

		        return stat.executeUpdate();
		}
	}
	
	// Metodo para borrar usuarios 
	
	public int borrarUsuario(String nombreUsuario) throws SQLException {
		String plantilla = "DELETE FROM usuarios "
	            + "WHERE nombre_usuario = ? AND tipo = 'JUGADOR' "
	            + "AND id NOT IN (SELECT usuario_id FROM movimientos)";
		
		try (PreparedStatement stat = conn.prepareStatement(plantilla)) {

	        stat.setString(1, nombreUsuario);

	        return stat.executeUpdate();
	    }
	}
	
	// Metodo para guardar movimientos 
	
	public int guardarMovimiento(Jugador jugador, String tipo,
	        String juego, double importe, String detalle)
	        throws SQLException {

	    return guardarMovimiento(jugador, tipo, juego, importe,
	            detalle, jugador.getSaldo());
	}

	public int guardarMovimiento(Jugador jugador, String tipo,
	        String juego, double importe, String detalle,
	        double saldoPosterior) throws SQLException {

	    int idUsuario;

	    String buscarId = "SELECT id FROM usuarios "
	            + "WHERE nombre_usuario = ? AND tipo = 'JUGADOR'";

	    try (PreparedStatement stat = conn.prepareStatement(buscarId)) {

	        stat.setString(1, jugador.getNombreUsuario());

	        try (ResultSet rs = stat.executeQuery()) {

	            if (!rs.next()) {
	                throw new SQLException("No se encuentra el jugador en la base de datos");
	            }

	            idUsuario = rs.getInt("id");
	        }
	    }

	    String plantilla = "INSERT INTO movimientos "
	            + "(usuario_id, fecha, tipo, juego, importe, "
	            + "saldo_posterior, detalle) "
	            + "VALUES (?, ?, ?, ?, ?, ?, ?)";

	    try (PreparedStatement stat = conn.prepareStatement(plantilla)) {

	        stat.setInt(1, idUsuario);
	        stat.setString(2, LocalDateTime.now().toString());
	        stat.setString(3, tipo);
	        stat.setString(4, juego);
	        stat.setDouble(5, importe);
	        stat.setDouble(6, saldoPosterior);
	        stat.setString(7, detalle);

	        return stat.executeUpdate();
	    }
	}
	
	// Método para obtener los movimientos del usuario 
	public ArrayList<Movimiento> obtenerMovimientos(String nombreUsuario) throws SQLException {

	    ArrayList<Movimiento> movimientos = new ArrayList<Movimiento>();

	    String plantilla = "SELECT m.* FROM movimientos m "
	            + "JOIN usuarios u ON m.usuario_id = u.id " // 	Join relaciona los movimientos con los usuarios
	            + "WHERE u.nombre_usuario = ? "
	            + "ORDER BY m.id DESC"; // Colocamos los movimientos mas recientes

	    try (PreparedStatement stat = conn.prepareStatement(plantilla)) {

	        stat.setString(1, nombreUsuario);

	        try (ResultSet rs = stat.executeQuery()) {

	            while (rs.next()) { // Recorremos todas las filas encontradas

	                Movimiento movimiento = new Movimiento(
	                        rs.getInt("id"),
	                        rs.getString("fecha"),
	                        rs.getString("tipo"),
	                        rs.getString("juego"),
	                        rs.getDouble("importe"),
	                        rs.getDouble("saldo_posterior"),
	                        rs.getString("detalle")
	                );

	                movimientos.add(movimiento);
	            }
	        }
	    }

	    return movimientos;
	}
	
	//Guardar el saldo y el movimiento en la misma transaccion
	public void guardarSaldoYMovimiento(Jugador jugador, String tipo,
				String juego, double importe, String detalle) throws SQLException {
		
		conn.setAutoCommit(false);
		
		try {
			
			if (actualizarSaldo(jugador) == 0) {
				throw new SQLException("No se ha podido actualizar el saldo");
			}
			
			if (guardarMovimiento(jugador, tipo, juego, importe, detalle) == 0) {
				throw new SQLException("No se ha podido guardar el movimiento");
				
			}
			
			conn.commit();
		} catch (SQLException ex) {
			conn.rollback();
			throw ex;
		} finally {
			conn.setAutoCommit(true);
		}
	}
	
	//Guardar el resultado completo de una partida
	
	public void guardarResultadoJuego(Jugador jugador, String juego,
				double saldoAnterior, double costeTotal, double premio,
				String detalle	) throws SQLException {
		
		conn.setAutoCommit(false);
		
		try {
			
			//Actualizar saldo
			if (actualizarSaldo(jugador) == 0) {
				throw new SQLException("No se ha podido actualizar el saldo");
				
			}
			
			//Registrar apuesta
			if (guardarMovimiento(jugador, "APUESTA", juego, -costeTotal, 
					detalle, saldoAnterior - costeTotal) == 0 ) {
				throw new SQLException("No se ha podido guardar la apuesta");
			}
			
			//Registrar el premio
			if (premio > 0) {
				
				if (guardarMovimiento(jugador, "PREMIO", juego, premio, detalle) == 0) {
					throw new SQLException("No se ha podido guardar el premio");
				}
			}
			
			conn.commit();
			
		} catch (SQLException ex) {
			conn.rollback();
			throw ex;
		} finally {
			conn.setAutoCommit(true);
		}
	}
}
