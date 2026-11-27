package jcasino.swing;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;
import javax.swing.JOptionPane;

import jcasino.dominio.Casino;
import jcasino.dominio.Jugador;

public class VentanaSaldo extends JFrame{
	
	private static final long serialVersionUID = 1L;
	
	//Datos del casino y del jugador
	private Casino casino;
	private Jugador jugador;
	
	//Colores de la ventana
	private static final Color COLOR_FONDO = new Color(30, 30, 30);
	private static final Color COLOR_BOTON = new Color(40, 120, 80);
	
	//Etiquetas
	private JLabel labelSaldo;
	
	//Campos de texto
	private JTextField txtCantidad;
	
	//Botones 
	private JButton botonRecargar;
	private JButton botonRetirar;
	private JButton botonVolver;
	
	public VentanaSaldo(Casino casino, Jugador jugador) {
		this.casino = casino;
		this.jugador = jugador;
		
		configurarVentana();
		
		crearPanelSaldo();
		crearPanelRecarga();
		crearPanelSur();
		
		configurarEventos();
		actualizarSaldo();
		
		setVisible(true);
	}	
		
	
	//Configuracion general de la ventana
	private void configurarVentana() {
		setTitle("Gestión de saldo");
	    setSize(450, 350);
	    setLocationRelativeTo(null);
	    setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
	    setLayout(new BorderLayout());
	    getContentPane().setBackground(COLOR_FONDO);
	}
	
	//Panel superior con el saldo del jugador
	private void crearPanelSaldo() {
		JPanel panelSaldo  = new JPanel();
		panelSaldo.setBackground(COLOR_FONDO);
		panelSaldo.setBorder(BorderFactory.createEmptyBorder(30, 0, 0, 0));
		
		labelSaldo = new JLabel();
		labelSaldo.setForeground(Color.WHITE);
		labelSaldo.setFont(new Font("Segoe UI", Font.BOLD, 20));
		
		panelSaldo.add(labelSaldo);
		add(panelSaldo, BorderLayout.NORTH);
	}
	
	//Panel central con las operaciones de saldo
	private void crearPanelRecarga() {
		JPanel panelRecarga = new JPanel(new FlowLayout());
		panelRecarga.setBackground(COLOR_FONDO);
		
		JLabel labelCantidad = new JLabel("Cantidad");
		labelCantidad.setForeground(Color.WHITE);
		
		txtCantidad = new JTextField(10);
		
		botonRecargar = crearBoton("Recargar");
		botonRetirar = crearBoton("Retirar");
		
		panelRecarga.add(labelCantidad);
		panelRecarga.add(txtCantidad);
		panelRecarga.add(botonRecargar);
		panelRecarga.add(botonRetirar);
		
		add(panelRecarga, BorderLayout.CENTER);
		
	}
	
	//Panel inferior para volver al menú
	private void crearPanelSur() {
		JPanel panelSur = new JPanel();
		panelSur.setBackground(COLOR_FONDO);
		
		botonVolver = crearBoton("Volver al manú");
		
		panelSur.add(botonVolver);
		
		add(panelSur, BorderLayout.SOUTH);
	}
	
	//Configuracion de los botones
	private JButton crearBoton(String texto) {
		JButton boton = new JButton(texto);
		
		boton.setBackground(COLOR_BOTON);
		boton.setForeground(Color.WHITE);
		boton.setFont(new Font("Segoe UI", Font.PLAIN, 14));
		boton.setFocusPainted(false);
		
		return boton;
	}
	
	//Eventos
	private void configurarEventos() {
		botonRecargar.addActionListener(e -> recargarSaldo());
		botonRetirar.addActionListener(e -> retirarSaldo());
		botonVolver.addActionListener(e -> volverAlMenu());
		
		addWindowListener(new WindowAdapter() {
			@Override
			public void windowClosing(WindowEvent e) {
				volverAlMenu();
			}
		});
		
	}
	
	//Recargar salgo
	private void recargarSaldo() {
		try {
			double cantidad = obtenerCantidad();
			
			if (!Double.isFinite(jugador.getSaldo() + cantidad)) {
				mostrarError("La cantidad supera el saldo máximo representable");
				return;
			}
			
			jugador.recargarSaldo(cantidad);
			
			actualizarSaldo();
			txtCantidad.setText("");
		} catch (IllegalArgumentException ex) {
			mostrarError(ex.getMessage());
		}
	}
	
	//Retirar saldo
	private void retirarSaldo() {
		try {
			double cantidad = obtenerCantidad();
			
			if (cantidad > jugador.getSaldo()) {
				mostrarError("No tienes saldo suficiente.");
				return;
				
			}
			
			if (!confirmarContrasenna()) {
				return;
			}
			
			boolean retirado = jugador.retirarSaldo(cantidad);
			
			if (retirado) {
				
				actualizarSaldo();
				txtCantidad.setText("");
				
				JOptionPane.showMessageDialog(
	                    this,
	                    String.format("Has retirado %.2f €", cantidad)
	            );
				
			} else {
				mostrarError("No se ha podido retirar esa cantidad.");
			}
		} catch (IllegalArgumentException ex) {
			mostrarError(ex.getMessage());
		}
	}
	
	//Obtener y validad cantidad
	private double obtenerCantidad() {
		String texto = txtCantidad.getText().trim();
		
		if (texto.isEmpty()) {
			throw new IllegalArgumentException("Escribe una cantidad");
		}
		
		double cantidad;
		
		try {
			
			cantidad = Double.parseDouble(texto);
		} catch (NumberFormatException ex) {
			throw new IllegalArgumentException(
					"Escribe un numero. Para los decimales usa punto");
		}
		
		if (!Double.isFinite(cantidad) || cantidad <= 0) {
			throw new IllegalArgumentException(
					"Introduce una cantidad válida mayor que cero");
		}
		
		return cantidad;
	}
	
	
	//Comprobar la contraseña 
	private boolean confirmarContrasenna() {
		JPasswordField campoContrasenna = new JPasswordField();
		
		int respuesta = JOptionPane.showConfirmDialog(
				this, 
				campoContrasenna,
				"Introduce tu contraseña",
				JOptionPane.OK_CANCEL_OPTION
		);
		
		if (respuesta != JOptionPane.OK_OPTION) {
			return false;
		}
		
		String contrasenna = new String(campoContrasenna.getPassword());
		
		if (!contrasenna.equals(jugador.getContrasenna())) {
			mostrarError("La contrasena es incorrecta.");
			return false;
		}
		
		return true;
	}
	
	//Actualizar el saldo en pantalla
	private void actualizarSaldo() {
		labelSaldo.setText(String.format("Saldo actual: %.2f €", jugador.getSaldo()));
		
	}
	
	//Mostrar mensajes error
	private void mostrarError(String mensaje) {
		JOptionPane.showMessageDialog(
				this,
				mensaje,
				"Error",
				JOptionPane.ERROR_MESSAGE
		);
	}
	
	//Volver al menu manteniendo jugador
	private void volverAlMenu() {
		new VentanaMenuJuegos(casino, jugador);
		dispose();
	} 
	

}











































