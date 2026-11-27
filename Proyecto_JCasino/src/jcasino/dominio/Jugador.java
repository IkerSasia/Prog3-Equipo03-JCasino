package jcasino.dominio;

public class Jugador extends Usuario{

	private double saldo;
	private String dni;
	
	public Jugador(String nombreUsuario, String nombre, String apellidos, int edad, String genero, String telefono,
			String correo, String contrasenna) {
		super(nombreUsuario, nombre, apellidos, edad, genero, telefono, correo, contrasenna);
		this.saldo = 0;
	}
	
	@Override
	public String toString() {
		return super.toString() + "Jugador [saldo=" + saldo + ", DNI="+ dni +"]";
	}
	
	public double getSaldo() {
		return saldo;
	}
	public void setSaldo(double saldo) {
	    if (!Double.isFinite(saldo) || saldo < 0) {
	        throw new IllegalArgumentException("El saldo no es válido");
	    }

	    this.saldo = saldo;
	}
	
	public String getDni() {
		return dni;
	}
	public void setDni(String dni) {
		this.dni = dni;
	}
	
	
	// ---MÉTODOS PARA GESTIONAR EL SALDO---

	// Método para recargar saldo 
	public void recargarSaldo(double cantidad) {
	    if (!Double.isFinite(cantidad) || cantidad < 0) {
	        throw new IllegalArgumentException("La cantidad no es válida");
	    }

	    if (cantidad > 0) {
	        setSaldo(this.saldo + cantidad);
	    }
	}
	
	// Método para retirar saldo
	public boolean retirarSaldo(double cantidad) {

	    if (!Double.isFinite(cantidad) || cantidad <= 0) {
	        return false;
	    }

	    if (cantidad > this.saldo) {
	        return false;
	    }

	    setSaldo(this.saldo - cantidad);

	    return true;
	}

	
}
