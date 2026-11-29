package jcasino.dominio;

public class Movimiento {
	 private int id;
	 private String fecha;
	 private String tipo;
	 private String juego;
	 private double importe;
	 private double saldoPosterior;
	 private String detalle;
	 
	 public Movimiento(int id, String fecha, String tipo, String juego, double importe, double saldoPosterior,
			String detalle) {
		super();
		this.id = id;
		this.fecha = fecha;
		this.tipo = tipo;
		this.juego = juego;
		this.importe = importe;
		this.saldoPosterior = saldoPosterior;
		this.detalle = detalle;
	 }

	 public int getId() {
		 return id;
	 }

	 public void setId(int id) {
		 this.id = id;
	 }

	 public String getFecha() {
		 return fecha;
	 }

	 public void setFecha(String fecha) {
		 this.fecha = fecha;
	 }

	 public String getTipo() {
		 return tipo;
	 }

	 public void setTipo(String tipo) {
		 this.tipo = tipo;
	 }

	 public String getJuego() {
		 return juego;
	 }

	 public void setJuego(String juego) {
		 this.juego = juego;
	 }

	 public double getImporte() {
		 return importe;
	 }

	 public void setImporte(double importe) {
		 this.importe = importe;
	 }

	 public double getSaldoPosterior() {
		 return saldoPosterior;
	 }

	 public void setSaldoPosterior(double saldoPosterior) {
		 this.saldoPosterior = saldoPosterior;
	 }

	 public String getDetalle() {
		 return detalle;
	 }

	 public void setDetalle(String detalle) {
		 this.detalle = detalle;
	 }

	 @Override
	 public String toString() {
		return "Movimiento [id=" + id + ", fecha=" + fecha + ", tipo=" + tipo + ", juego=" + juego + ", importe="
				+ importe + ", saldoPosterior=" + saldoPosterior + ", detalle=" + detalle + "]";
	 }
	 
	 
}
