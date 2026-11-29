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
	
	//--------------------------------------------------------------//
	//					FUNCIONAMIENTO DEL JUEGO					//
	//--------------------------------------------------------------//

	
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

	// IMPLEMENTACION DE FUNCION RECURSIVA PARA CALCULAR EL COSTE DE LOS NUMEROS
    private double calcularCosteNumeros(double cantidad, int cuantos) {
    	 if (cuantos == 0) {
 	        return 0;
    	 }
    	 
    	 return cantidad + calcularCosteNumeros(cantidad, cuantos - 1);
    }
    
    // Cuando seleccionamos un color, la apuesta vuelve a la seleccionada por el jugador sin incrementarse
	public double calcularCosteTotal(double cantidad) {
       
		if (!numerosApostados.isEmpty()) {
	        return calcularCosteNumeros(cantidad, numerosApostados.size());
	    }
		
		if (!colorApostado.isEmpty()) {
	        return cantidad;
	    }

	    return 0;
       
    }
	
	// Hacer que los colores no funcionen por par e impar 
	
	 public static String obtenerColor(int numero) {
	        if (numero < 0 || numero > 36) {
	            throw new IllegalArgumentException("Número no válido.");
	        }

	        if (numero == 0) {
	            return "VERDE";
	        }

	        int[] rojos = {
	                1, 3, 5, 7, 9, 12, 14, 16, 18,
	                19, 21, 23, 25, 27, 30, 32, 34, 36
	        };

	        for (int rojo : rojos) {
	            if (numero == rojo) {
	                return "ROJO";
	            }
	        }

	        return "NEGRO";
	    }
	
	 // Seleccionar el color ganador 
	 public String getColorGanador() {
	        if (numeroGanador == -1) {
	            return "";
	        }

	        return obtenerColor(numeroGanador);
	    }
	
	 @Override
		public double jugar(double cantidadApostada, Jugador jugador) {
		 if (numerosApostados.isEmpty() && colorApostado.isEmpty()) {
	            throw new IllegalStateException(
	                    "Selecciona números o elige un color.");
	        }
		 
		 if (!Double.isFinite(cantidadApostada)
	                || cantidadApostada <= 0) {

	            throw new IllegalArgumentException(
	                    "Introduce una cantidad válida mayor que cero.");
	        }
		 
		 if (cantidadApostada < getApuestaMinima()) {
	            throw new IllegalArgumentException(
	                    "La apuesta mínima por número o color es de "
	                    + getApuestaMinima() + " €.");
	        }
		 
		 double costeTotal = calcularCosteTotal(cantidadApostada);

	        if (!Double.isFinite(costeTotal)
	                || !Double.isFinite(cantidadApostada * 36)) {

	            throw new IllegalArgumentException(
	                    "La cantidad introducida es demasiado grande.");
	        }
	        
	        if (!jugador.retirarSaldo(costeTotal)) {
	            throw new IllegalStateException(
	                    "Saldo insuficiente. La apuesta total cuesta "
	                    + costeTotal + " €.");
	        }
	        
	        numeroGanador = giro.nextInt(37);

	        double premio = 0;

	        if (!numerosApostados.isEmpty()) {
	            if (numerosApostados.contains(numeroGanador)) {
	                premio = cantidadApostada * 36;
	            }
	        } else if (colorApostado.equals(getColorGanador())) {
	            if (colorApostado.equals("VERDE")) {
	                premio = cantidadApostada * 36;
	            } else {
	                premio = cantidadApostada * 2;
	            }
	        }
	        
	        if (premio > 0) {
	        	jugador.recargarSaldo(premio);
	        }
		 return premio;
		}
}
