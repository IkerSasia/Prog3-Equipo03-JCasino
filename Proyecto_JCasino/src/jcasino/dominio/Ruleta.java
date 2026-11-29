package jcasino.dominio;

import java.util.ArrayList;
import java.util.Random;

public class Ruleta extends Juego{

	private Random giro;
	private String colorApostado;
	private int numeroGanador;
	 private ArrayList<Integer> numerosApostados;
	
	public Ruleta(String nombre, double apuestaMinima) {
		super(nombre, apuestaMinima);
		this.giro = new Random();
		this.colorApostado = "";
		this.numeroGanador = -1;
		numerosApostados = new ArrayList<Integer>(); // Añadimos un arraylist con los num apostados
	}
	

	public String getColorApostado() {
		return colorApostado;
	}
	
	public int getNumeroGanador() {
		return numeroGanador;
	}
	
	public ArrayList<Integer> getNumerosApostados() {
        return new ArrayList<Integer>(numerosApostados);
    }
	
	 // Elegir un color elimina la selección de números.
	public void setColorApostado(String color) {
		 if (!"ROJO".equals(color)
	                && !"NEGRO".equals(color)
	                && !"VERDE".equals(color)) {

	            throw new IllegalArgumentException("Elige un color válido.");
	        }

	        colorApostado = color;
	        numerosApostados.clear();
	}

	// Un clic añade el número; otro clic sobre él lo quita.
    public void seleccionarNumero(int numero) {
        if (numero < 0 || numero > 36) {
            throw new IllegalArgumentException(
                    "El número debe estar entre 0 y 36."
            );
        }

        colorApostado = "";

        if (numerosApostados.contains(numero)) {
            numerosApostados.remove(Integer.valueOf(numero));
        } else {
            numerosApostados.add(numero);
        }
    }
    
    public boolean estaSeleccionado(int numero) {
        return numerosApostados.contains(numero);
    }
    
    public void limpiarApuesta() {
        colorApostado = "";
        numerosApostados.clear();
    }


	@Override
	public double jugar(double cantidadApostada, Jugador jugador) {
		// TODO Auto-generated method stub
		return 0;
	}
	
	public double calcularCosteTotal(double cantidad) {
        if (!numerosApostados.isEmpty()) {
            return cantidad * numerosApostados.size();
        }

        if (!colorApostado.isEmpty()) {
            return cantidad;
        }

        return 0;
    }
	
	

	//--------------------------------------------------------------//
	//					FUNCIONAMIENTO DEL JUEGO					//
	//--------------------------------------------------------------//

	
	
}
