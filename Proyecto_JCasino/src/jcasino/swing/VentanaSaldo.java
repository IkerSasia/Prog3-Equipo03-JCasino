package jcasino.swing;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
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

public class VentanaSaldo extends JFrame {

	private static final long serialVersionUID = 1L;

	// Datos del casino y del jugador
	private Casino casino;
	private Jugador jugador;

	// Colores de la ventana
	// Colores de la ventana
	private static final Color COLOR_FONDO = new Color(30, 30, 30);
	private static final Color COLOR_BOTON = new Color(40, 120, 80);
	private static final Color COLOR_PANEL = new Color(45, 45, 45);
	private static final Color COLOR_DORADO = new Color(212, 175, 55);

	// Fuentes de la ventana
	private static final Font FUENTE_NORMAL = new Font("Segoe UI", Font.PLAIN, 14);
	private static final Font FUENTE_TITULO = new Font("Segoe UI", Font.BOLD, 24);
	private static final Font FUENTE_SALDO = new Font("Segoe UI", Font.BOLD, 32);

	// Etiquetas
	private JLabel labelSaldo;

	// Campos de texto
	private JTextField txtCantidad;

	// Botones
	private JButton botonRecargar;
	private JButton botonRetirar;
	private JButton botonVolver;

	public VentanaSaldo(Casino casino, Jugador jugador) {
<<<<<<< HEAD
		this.casino = casino;
		this.jugador = jugador;

		configurarVentana();

		crearPanelSaldo();
		crearPanelRecarga();
		crearPanelSur();

		configurarEventos();
		actualizarSaldo();

=======
		setTitle("Gestión de saldo");
		setSize(450, 350);
		setLocationRelativeTo(null);
		setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
		
		Color colorFondo = new Color(30, 30, 30);
		Color colorBoton = new Color(40, 120, 80);
		
		
		//Aqui escribimos cuanto queremos meter
		JPanel panelRecarga = new JPanel(new FlowLayout());
		panelRecarga.setBackground(colorFondo);
		
		JLabel labelCantidad = new JLabel("Cantidad");
		labelCantidad.setForeground(Color.WHITE);
		
		JTextField txtCantidad = new JTextField(10);
		
		JButton botonRecargar = new JButton("Recargar");
		botonRecargar.setBackground(colorBoton);
		botonRecargar.setForeground(Color.WHITE);
		botonRecargar.setFont(new Font("Segoe UI", Font.BOLD, 14));
		botonRecargar.setFocusPainted(false);
		
		JButton botonRetirar = new JButton("Retirar");
		botonRetirar.setBackground(colorBoton);
		botonRetirar.setForeground(Color.WHITE);
		botonRetirar.setFont(new Font("Segoe UI", Font.BOLD, 14));
		botonRetirar.setFocusPainted(false);
		
		panelRecarga.add(labelCantidad);
		panelRecarga.add(txtCantidad);
		panelRecarga.add(botonRecargar);
		panelRecarga.add(botonRetirar);
		
		
		
		add(panelRecarga, BorderLayout.CENTER);
		
		
		
		getContentPane().setBackground(colorFondo);
		
		JPanel panelSaldo = new JPanel();
		panelSaldo.setBackground(colorFondo);
		panelSaldo.setBorder(
				BorderFactory.createEmptyBorder(30, 0, 0, 0)
		);
		
		JLabel labelSaldo = new JLabel("Saldo actual: " + jugador.getSaldo() +  " €");
		labelSaldo.setForeground(Color.WHITE);
		labelSaldo.setFont(new Font("Segoe UI", Font.BOLD, 20));
		
		panelSaldo.add(labelSaldo);
		add(panelSaldo, BorderLayout.NORTH);
		
		
		//Botones
		JButton botonVolver = new JButton("Volver al menú");
		botonVolver.setBackground(new Color(70, 70, 70));
		botonVolver.setForeground(Color.WHITE);
		botonVolver.setFont(new Font("Segoe UI", Font.BOLD, 14));
		botonVolver.setFocusPainted(false);
		
		JPanel panelSur = new JPanel();
		panelSur.setBackground(colorFondo);
		panelSur.add(botonVolver);
		add(panelSur, BorderLayout.SOUTH);
		
		botonRecargar.addActionListener(new ActionListener() {
			
			@Override
			public void actionPerformed(ActionEvent e) {
				
				//Cogemos la cantidad que ha escrito
				String texto = txtCantidad.getText().trim();
				
				if (texto.isEmpty()) {
					
					JOptionPane.showMessageDialog(VentanaSaldo.this, "Escribe una cantidad");
				} else {
					
					try {
						double cantidad = Double.parseDouble(texto);
						
						if (cantidad <= 0) {
							JOptionPane.showMessageDialog(VentanaSaldo.this, "Introduce una cantidad valida mayor que cero");
						} else {
							//Sumamos el dinero al saldo
							jugador.recargarSaldo(cantidad);
							
							labelSaldo.setText("Saldo actual: " + jugador.getSaldo() + " €");
							txtCantidad.setText("");
						}
					} catch (NumberFormatException ex) {
						
						JOptionPane.showMessageDialog(VentanaSaldo.this, "Escribe un numero. Para los decimales usa punto");
					}
				}
			}
		});
		
		botonRetirar.addActionListener(new ActionListener() {
			
			@Override
			public void actionPerformed(ActionEvent e) {
				
				String texto = txtCantidad.getText().trim();
				
				if (texto.isEmpty()) {
					JOptionPane.showMessageDialog(VentanaSaldo.this, "Escribe cuanto quieres retirar");
					
				}else {
					
					try {
						double cantidad = Double.parseDouble(texto);
						
						if (cantidad <= 0) {
							JOptionPane.showMessageDialog(VentanaSaldo.this, "Introduce una cantidad valida mayor que cero");
						} else if (cantidad > jugador.getSaldo()) {
							JOptionPane.showMessageDialog(VentanaSaldo.this, "No tienes saldo suficiente");
						} else {
							JPasswordField campoContrasenna = new JPasswordField();
							
							int respuesta = JOptionPane.showConfirmDialog(VentanaSaldo.this, campoContrasenna, "Introduce tu contraseña", JOptionPane.OK_CANCEL_OPTION);
							
							if (respuesta == JOptionPane.OK_OPTION) {
								String contrasenna = new String(campoContrasenna.getPassword());
								
								if (contrasenna.equals(jugador.getContrasenna())) {
									boolean retirado = jugador.retirarSaldo(cantidad);
									
									if (retirado) {
										labelSaldo.setText("Saldo actual: " + jugador.getSaldo() + " €");
										txtCantidad.setText("");
										
										JOptionPane.showMessageDialog(VentanaSaldo.this, "Has retirado " + cantidad + " €");
										
									} else {
										JOptionPane.showMessageDialog(VentanaSaldo.this, "No se ha podido retirar esa cantidad");
									}
								} else {
									JOptionPane.showMessageDialog(VentanaSaldo.this, "La contraseña es incorrecta");
								}
							}
						}
						
			
						
					} catch (NumberFormatException ex) {
						JOptionPane.showMessageDialog(VentanaSaldo.this, "Escribe un numero. Para los decimales usa punto");
					}
				}
			}
		});
		
		
		botonVolver.addActionListener(new ActionListener() {
			
			@Override
			public void actionPerformed(ActionEvent e) {
				new VentanaMenuJuegos(casino, jugador);
				dispose();
			}
		});
		
>>>>>>> branch 'master' of https://github.com/IkerSasia/Prog3-Equipo03-JCasino.git
		setVisible(true);
	}

	// Configuracion general de la ventana
	private void configurarVentana() {

	    setTitle("JCasino - Gestión de saldo");
	    setSize(850, 600);
	    setLocationRelativeTo(null);
	    setDefaultCloseOperation(JFrame.DO_NOTHING_ON_CLOSE);

	    JPanel panelPrincipal = new JPanel(new BorderLayout(15, 15));

	    panelPrincipal.setBackground(COLOR_FONDO);

	    panelPrincipal.setBorder(
	        BorderFactory.createEmptyBorder(20, 20, 20, 20)
	    );

	    setContentPane(panelPrincipal);
	}

	// Panel superior con el saldo del jugador
	private void crearPanelSaldo() {

	    JPanel panelSaldo = new JPanel(new GridLayout(3, 1, 0, 8));

	    panelSaldo.setBackground(COLOR_PANEL);

	    panelSaldo.setBorder(
	        BorderFactory.createEmptyBorder(20, 20, 20, 20)
	    );

	    JLabel titulo = new JLabel("GESTIÓN DE SALDO");
	    titulo.setForeground(COLOR_DORADO);
	    titulo.setFont(FUENTE_TITULO);
	    titulo.setHorizontalAlignment(JLabel.CENTER);

	    JLabel textoSaldo = new JLabel("Saldo disponible");
	    textoSaldo.setForeground(Color.WHITE);
	    textoSaldo.setFont(FUENTE_NORMAL);
	    textoSaldo.setHorizontalAlignment(JLabel.CENTER);

	    labelSaldo = new JLabel();
	    labelSaldo.setForeground(Color.WHITE);
	    labelSaldo.setFont(FUENTE_SALDO);
	    labelSaldo.setHorizontalAlignment(JLabel.CENTER);

	    panelSaldo.add(titulo);
	    panelSaldo.add(textoSaldo);
	    panelSaldo.add(labelSaldo);

	    add(panelSaldo, BorderLayout.NORTH);
	}

	// Panel central con las operaciones de saldo
	private void crearPanelRecarga() {

	    JPanel panelRecarga = new JPanel(new BorderLayout(10, 10));

	    panelRecarga.setBackground(COLOR_PANEL);

	    panelRecarga.setBorder(
	        BorderFactory.createEmptyBorder(15, 15, 15, 15)
	    );

	    JLabel titulo = new JLabel("Operaciones de saldo");
	    titulo.setForeground(Color.WHITE);
	    titulo.setFont(FUENTE_TITULO);

	    // Panel con el campo de texto y los botones
	    JPanel panelOperaciones = new JPanel(
	        new FlowLayout(FlowLayout.LEFT, 10, 10)
	    );

	    panelOperaciones.setBackground(COLOR_PANEL);

	    JLabel labelCantidad = new JLabel("Cantidad (€):");
	    labelCantidad.setForeground(Color.WHITE);
	    labelCantidad.setFont(FUENTE_NORMAL);

	    txtCantidad = new JTextField(10);
	    txtCantidad.setFont(FUENTE_NORMAL);

	    botonRecargar = crearBoton("Recargar");
	    botonRetirar = crearBoton("Retirar");

	    botonRecargar.setPreferredSize(new Dimension(100, 35));
	    botonRetirar.setPreferredSize(new Dimension(100, 35));

	    panelOperaciones.add(labelCantidad);
	    panelOperaciones.add(txtCantidad);
	    panelOperaciones.add(botonRecargar);
	    panelOperaciones.add(botonRetirar);

	    panelRecarga.add(titulo, BorderLayout.NORTH);
	    panelRecarga.add(panelOperaciones, BorderLayout.CENTER);

	    // Panel central con las operaciones y el historial
	    JPanel panelCentral = new JPanel(new BorderLayout(0, 15));

	    panelCentral.setBackground(COLOR_FONDO);

	    panelCentral.add(panelRecarga, BorderLayout.NORTH);
	    panelCentral.add(crearPanelHistorial(), BorderLayout.CENTER);

	    add(panelCentral, BorderLayout.CENTER);
	}
	
	// Panel donde mostraremos las recargas y retiradas
	private JPanel crearPanelHistorial() {

	    JPanel panelHistorial = new JPanel(new BorderLayout(10, 10));

	    panelHistorial.setBackground(COLOR_PANEL);

	    panelHistorial.setBorder(
	        BorderFactory.createEmptyBorder(15, 15, 15, 15)
	    );

	    JLabel titulo = new JLabel("Historial de movimientos");
	    titulo.setForeground(Color.WHITE);
	    titulo.setFont(FUENTE_TITULO);

	    JLabel mensaje = new JLabel("Historial pendiente de incorporar");
	    mensaje.setForeground(Color.WHITE);
	    mensaje.setFont(FUENTE_NORMAL);
	    mensaje.setHorizontalAlignment(JLabel.CENTER);

	    panelHistorial.add(titulo, BorderLayout.NORTH);
	    panelHistorial.add(mensaje, BorderLayout.CENTER);

	    return panelHistorial;
	}

	// Panel inferior para volver al menú
	private void crearPanelSur() {

	    JPanel panelSur = new JPanel(
	        new FlowLayout(FlowLayout.RIGHT)
	    );

	    panelSur.setBackground(COLOR_FONDO);

	    botonVolver = crearBoton("Volver al menú");

	    botonVolver.setPreferredSize(new Dimension(150, 35));

	    panelSur.add(botonVolver);

	    add(panelSur, BorderLayout.SOUTH);
	}

	// Configuracion de los botones
	private JButton crearBoton(String texto) {

	    JButton boton = new JButton(texto);

	    boton.setBackground(COLOR_BOTON);
	    boton.setForeground(Color.WHITE);
	    boton.setFont(FUENTE_NORMAL);
	    boton.setFocusPainted(false);

	    return boton;
	}

	// Eventos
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

	// Recargar salgo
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

	// Retirar saldo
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

				JOptionPane.showMessageDialog(this, String.format("Has retirado %.2f €", cantidad));

			} else {
				mostrarError("No se ha podido retirar esa cantidad.");
			}
		} catch (IllegalArgumentException ex) {
			mostrarError(ex.getMessage());
		}
	}

	// Obtener y validad cantidad
	private double obtenerCantidad() {
		String texto = txtCantidad.getText().trim();

		if (texto.isEmpty()) {
			throw new IllegalArgumentException("Escribe una cantidad");
		}

		double cantidad;

		try {

			cantidad = Double.parseDouble(texto);
		} catch (NumberFormatException ex) {
			throw new IllegalArgumentException("Escribe un numero. Para los decimales usa punto");
		}

		if (!Double.isFinite(cantidad) || cantidad <= 0) {
			throw new IllegalArgumentException("Introduce una cantidad válida mayor que cero");
		}

		return cantidad;
	}

	// Comprobar la contraseña
	private boolean confirmarContrasenna() {
		JPasswordField campoContrasenna = new JPasswordField();

		int respuesta = JOptionPane.showConfirmDialog(this, campoContrasenna, "Introduce tu contraseña",
				JOptionPane.OK_CANCEL_OPTION);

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

	// Actualizar el saldo en pantalla
	private void actualizarSaldo() {

	    labelSaldo.setText(
	        String.format("%.2f €", jugador.getSaldo())
	    );
	}

	// Mostrar mensajes error
	private void mostrarError(String mensaje) {
		JOptionPane.showMessageDialog(this, mensaje, "Error", JOptionPane.ERROR_MESSAGE);
	}

	// Volver al menu manteniendo jugador
	private void volverAlMenu() {
		new VentanaMenuJuegos(casino, jugador);
		dispose();
	}

}
