package jcasino.dominio;

import java.util.ArrayList;
import jcasino.db.BaseDeDatos;
import java.sql.SQLException;

public class Casino {
	
	private ArrayList<Usuario> listaUsuarios;
	private ArrayList<Juego> listaJuegos;
	private BaseDeDatos bd;
	
	public Casino(BaseDeDatos bd) {
		this.bd = bd;
		this.listaUsuarios = new ArrayList<Usuario>();
		this.listaJuegos = new ArrayList<Juego>();
		cargarJuegosPorDefecto();
		
	}
	
	private void cargarJuegosPorDefecto() {
		this.listaJuegos.add(new Slot("Tragaperras", 2.0));
		this.listaJuegos.add(new Ruleta("Ruleta", 1.0));
		this.listaJuegos.add(new Blackjack("Blackjack", 2.0));
	}
	
	public ArrayList<Usuario> getListaUsuarios(){
		return listaUsuarios;
	}
	
	public ArrayList<Juego> getListaJuegos() {
		return listaJuegos;
	}

	public void agregarJuego(Juego juego) {
		if (juego != null) {
			this.listaJuegos.add(juego);
		}
	}

	public Slot getSlot() {
		for (Juego j : listaJuegos) {
			if (j instanceof Slot) {
				return (Slot) j;
			}
		}
		return null;
	}

	public Ruleta getRuleta() {
		for (Juego j : listaJuegos) {
			if (j instanceof Ruleta) {
				return (Ruleta) j;
			}
		}
		return null;
	}

	public Blackjack getBlackjack() {
		for (Juego j : listaJuegos) {
			if (j instanceof Blackjack) {
				return (Blackjack) j;
			}
		}
		return null;
	}
	
	
	
	//Método para registrar nuevos usuarios
	public boolean registrarUsuarios(Usuario nuevoUsuario) throws SQLException{
		Usuario existente = bd.buscarUsuario(nuevoUsuario.getNombreUsuario());
		
		if (existente != null) {
			sincronizarUsuario(existente);
			return false;
		}
		
		int resultado = 0;
		
		if (nuevoUsuario instanceof Jugador) {
			resultado = bd.insertarUsuario((Jugador) nuevoUsuario);
		} else if (nuevoUsuario instanceof Administrador) {
			resultado = bd.insertarAdministrador((Administrador) nuevoUsuario);
		}
		
		if (resultado > 0) {
			sincronizarUsuario(nuevoUsuario);
			return true;
		}
		
		return false;
		
	}
	
	
	//Método para iniciar sesión
	public Usuario iniciarSesion(String nombreUsuario, String contrasenna)  
			throws SQLException {
		
		Usuario usuario = bd.buscarUsuario(nombreUsuario);
		
		if (usuario != null && usuario.getContrasenna().equals(contrasenna)) {
			sincronizarUsuario(usuario);
			return usuario;
		}
		
		return null;
	}
	
	private void sincronizarUsuario(Usuario usuario) {
		for (int i = 0; i < listaUsuarios.size(); i++) {
			Usuario u = listaUsuarios.get(i);
			
			if (u.getNombreUsuario().equals(usuario.getNombreUsuario())) {
				listaUsuarios.set(i, usuario);
				return;
			}
		}
		
		listaUsuarios.add(usuario);
	}
	
	
	//Método para eliminar usuarios siendo Admin(excepto usuarios administradores)
	public boolean eliminarUsuario(String nombreUsuario){
		for (int i = 0; i < listaUsuarios.size(); i++) {
			Usuario u = listaUsuarios.get(i);
			if(u.getNombreUsuario().equals(nombreUsuario)) {
				if(u instanceof Administrador) {
					throw new IllegalStateException("No se puede eliminar una cuenta de Administrador");
				}
				listaUsuarios.remove(i);
				return true;
			}
		}	
		return false;
	}
	
	
	//Método para actualizar el saldo de los jugadores siendo Admin
	public boolean actualizarSaldoJugador(String nombreUsuario, double nuevoSaldo) {
		if (nuevoSaldo < 0) {
			throw new IllegalArgumentException("El saldo no puede ser negativo");
		}
		for (Usuario u: listaUsuarios) {
			if(u.getNombreUsuario().equals(nombreUsuario) && u instanceof Jugador) {
				((Jugador) u).setSaldo(nuevoSaldo);
				return true;
			}
		}
		return false;
	}
	
	
	//Método para actualizar las apuestas mínimas siendo Admin
	public boolean actualizarApuestaMinima(String nombreJuego, double nuevaApuesta) {
		if(nuevaApuesta <= 0) {
			throw new IllegalArgumentException("La apuesta no puede ser 0 o menor");
		}
		for (Juego j: listaJuegos) {
			if(j.getNombre().equals(nombreJuego)) {
				j.setApuestaMinima(nuevaApuesta);
				return true;
			}
		}
		return false;
	}
	
	//Guardar el saldo actual en la base de datos
	public void guardarSaldo(Jugador jugador) throws SQLException {
		
		if (bd.actualizarSaldo(jugador) == 0) {
			throw new SQLException("No se ha podido actualizar el saldo");
		}
	}
	
	//Guardar un movimiento en la base de datos
	public void guardarMovimiento(Jugador jugador, String tipo, String juego, double importe,
					String detalle) throws SQLException {
		if (bd.guardarMovimiento(jugador, tipo, juego, importe, detalle) == 0) {
			throw new SQLException("No se ha podido guardar el movimiento");
			
		}
	}
	
	// Guardar el resultado de una partida
	public void guardarResultadoJuego(Jugador jugador, String juego,
	        double saldoAnterior, double costeTotal, double premio,
	        String detalle) throws SQLException {

	    try {
	        guardarSaldo(jugador);

	    } catch (SQLException ex) {
	        jugador.setSaldo(saldoAnterior);
	        throw ex;
	    }

	    // Registrar la apuesta
	    if (bd.guardarMovimiento(jugador, "APUESTA", juego,
	            -costeTotal, detalle, saldoAnterior - costeTotal) == 0) {

	        throw new SQLException("No se ha podido guardar la apuesta");
	    }

	    // Registrar el premio, si existe
	    if (premio > 0) {

	        guardarMovimiento(jugador, "PREMIO", juego,
	                premio, detalle);
	    }
	}
	
	// Obtener el historial de movimientos de un jugador
	public ArrayList<Movimiento> obtenerMovimientos(Jugador jugador)
	        throws SQLException {

	    return bd.obtenerMovimientos(jugador.getNombreUsuario());
	}
	
	
	
	
	
}
