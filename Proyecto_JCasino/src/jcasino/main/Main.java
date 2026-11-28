package jcasino.main;


import java.sql.SQLException;
import jcasino.db.BaseDeDatos;

import javax.swing.SwingUtilities;

import jcasino.dominio.Administrador;
import jcasino.dominio.Casino;
import jcasino.dominio.Jugador;
import jcasino.swing.VentanaInicioSesion;

public class Main {

	public static void main(String[] args) {
		
		BaseDeDatos bd = new BaseDeDatos();
		
		
		// Try and catch para comprobar que se establece correctamente la conexión y tratar errores 
		try {
			bd.conectar();
			System.out.println("Conexión establecida correctamente");
			
			bd.crearTablas();
			System.out.println("Tablas creadas correctamente");
			
			Jugador usuarioPrueba = new Jugador (
			        "iker", "Iker", "Sasia", 22,
			        "Masculino", "600123456",
			        "iker@jcasino.com", "1234"
			);
			
			// Para comprobar si se inserta correctamente
			int filas = bd.insertarUsuario(usuarioPrueba);
			System.out.println("Usuarios insertados: " + filas);
				
			
			bd.desconectar();
			System.out.println("Conexión cerrada correctamente");
		}
		catch (SQLException e) {
			System.out.println("Error de base de datos" + e.getMessage());
		}
		
		Casino casino = new Casino();
		cargarDatosPrueba(casino);
		
		SwingUtilities.invokeLater(new Runnable() {
			
			@Override
			public void run() {
				new VentanaInicioSesion(casino);
			}
		});

	}
	
	private static void cargarDatosPrueba(Casino casino) {
		Jugador jugador1 = new Jugador("iker", "Iker", "Sasia", 22, "Masculino", "600123456", "iker@jcasino.com", "1234");
		jugador1.recargarSaldo(200);
		
		Administrador admin = new Administrador("admin", "Admin", "Casino", 30, "Masculino", "600000000", "admin@jcasino.com", "admin");
		
		casino.registrarUsuarios(jugador1);
		casino.registrarUsuarios(admin);
	}
	
	
	

}
