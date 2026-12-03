package jcasino.swing;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import javax.swing.JOptionPane;

import java.sql.SQLException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;

import jcasino.dominio.Casino;
import jcasino.dominio.Jugador;
import jcasino.dominio.Movimiento;

public class VentanaSaldo extends JFrame {

	private static final long serialVersionUID = 1L;

	// Datos del casino y del jugador
	private Casino casino;
	private Jugador jugador;

	// Colores de la ventana
	private static final Color COLOR_FONDO = new Color(30, 30, 30);
	private static final Color COLOR_BOTON = new Color(40, 120, 80);
	private static final Color COLOR_PANEL = new Color(45, 45, 45);
	private static final Color COLOR_DORADO = new Color(212, 175, 55);
	private static final Color COLOR_POSITIVO = new Color(102, 204, 136);
	private static final Color COLOR_NEGATIVO = new Color(239, 102, 102);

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
	
	// Tabla del historial
	private JTable tablaHistorial;
	private DefaultTableModel modeloHistorial;
	
	// Formato de fecha
	private static final DateTimeFormatter FORMATO_FECHA =
			DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm:ss");
	
	// Filtros del historial
	private JComboBox<String> comboTipo;
	private JComboBox<String> comboJuego;
	private JButton botonLimpiarFiltros;
	private JLabel labelMovimientos;
	
	// Movimientos de la bd
	private ArrayList<Movimiento> movimientosHistorial = new ArrayList<Movimiento>();
	
	
	// Constructor
	public VentanaSaldo(Casino casino, Jugador jugador) {

	    this.casino = casino;
	    this.jugador = jugador;

	    configurarVentana();

	    crearPanelSaldo();
	    crearPanelRecarga();
	    crearPanelSur();

	    configurarEventos();
	    actualizarSaldo();
	    actualizarHistorial();

	    setVisible(true);
	}
	
	

	// Configuracion general de la ventana
	private void configurarVentana() {

	    setTitle("JCasino - Gestión de saldo");
	    setSize(900, 720);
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
	    
	    panelHistorial.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));
	    
	    JLabel titulo = new JLabel("Historial de movimientos");
	    titulo.setForeground(Color.WHITE);
	    titulo.setFont(FUENTE_TITULO);
	    
	    //Columnas de la tabla
	    String[] columnas = {
	    		"Fecha", "Tipo", "Juego", "Importe", "Saldo posterior"
	    };
	    
	    //Modelo de la tabla
	    modeloHistorial = new DefaultTableModel(columnas, 0) {
	    	
	    	@Override
	    	public boolean isCellEditable(int fila, int columna) {
	    		return false;
	    	}
	    };
	    
	    //Crear la tabla
	    tablaHistorial = new JTable(modeloHistorial);
	    
	    tablaHistorial.setFont(FUENTE_NORMAL);
	    tablaHistorial.setRowHeight(25);
	    tablaHistorial.setBackground(COLOR_PANEL);
	    tablaHistorial.setForeground(Color.WHITE);
	    tablaHistorial.setDefaultRenderer(Object.class, new RendererHistorial());
	    
	    //Panel con barra de desplazamiento
	    JScrollPane scroll = new JScrollPane(tablaHistorial);
	    scroll.getViewport().setBackground(COLOR_PANEL);
	    
	    JPanel panelSuperior = new JPanel(new BorderLayout(0, 5));
	    panelSuperior.setBackground(COLOR_PANEL);

	    panelSuperior.add(titulo, BorderLayout.NORTH);
	    panelSuperior.add(crearPanelFiltros(), BorderLayout.CENTER);

	    labelMovimientos = new JLabel();
	    labelMovimientos.setForeground(Color.WHITE);
	    labelMovimientos.setFont(FUENTE_NORMAL);

	    panelHistorial.add(panelSuperior, BorderLayout.NORTH);
	    panelHistorial.add(scroll, BorderLayout.CENTER);
	    panelHistorial.add(labelMovimientos, BorderLayout.SOUTH);

	    return panelHistorial;
	}
	
	// Panel para filtrar los movimiento
	private JPanel crearPanelFiltros() {
		JPanel panelFiltros = new JPanel (new FlowLayout(FlowLayout.LEFT, 10, 5));
		
		panelFiltros.setBackground(COLOR_PANEL);
		
		JLabel labelTipo = new JLabel("Tipo:");
		labelTipo.setForeground(Color.WHITE);
		labelTipo.setFont(FUENTE_NORMAL);
		
		JLabel labelJuego = new JLabel("Juego:");
	    labelJuego.setForeground(Color.WHITE);
	    labelJuego.setFont(FUENTE_NORMAL);
		
		String[] tipos =  {
				"Todos", "RECARGA", "RETIRADA",
				"APUESTA", "PREMIO", "AJUSTE_ADMIN"
		};
		
		String[] juegos = {
				"Todos", "Ruleta", "Slot",
				"Blackjack", "Sin juego"
		};
		
		comboTipo = new JComboBox<String>(tipos);
		comboJuego = new JComboBox<String>(juegos);
		
		comboTipo.setFont(FUENTE_NORMAL);
		comboJuego.setFont(FUENTE_NORMAL);
		
		botonLimpiarFiltros = crearBoton("Limpiar filtros");
		
		panelFiltros.add(labelTipo);
	    panelFiltros.add(comboTipo);
	    panelFiltros.add(labelJuego);
	    panelFiltros.add(comboJuego);
	    panelFiltros.add(botonLimpiarFiltros);

	    return panelFiltros;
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

		// Eventos de los filtros
		comboTipo.addActionListener(e -> filtrarHistorial());
		comboJuego.addActionListener(e -> filtrarHistorial());

		botonLimpiarFiltros.addActionListener(e -> {

		    comboTipo.setSelectedIndex(0);
		    comboJuego.setSelectedIndex(0);
		});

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
			
			double saldoAnterior = jugador.getSaldo();

			jugador.recargarSaldo(cantidad);
			guardarOperacion("RECARGA", cantidad, saldoAnterior);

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

	        double saldoAnterior = jugador.getSaldo();

	        boolean retirado = jugador.retirarSaldo(cantidad);

	        if (retirado) {

	            guardarOperacion("RETIRADA", -cantidad, saldoAnterior);

	        } else {

	            mostrarError("No se ha podido retirar esa cantidad.");
	        }

	    } catch (IllegalArgumentException ex) {
	        mostrarError(ex.getMessage());
	    }
	}
	
	//Guardar el saldo  y registrar el movimiento
	private void guardarOperacion(String tipo, double importe, double saldoAnterior) {
		
		try {
			
			casino.guardarOperacion(jugador, tipo, null, importe, "Operacion de saldo", saldoAnterior);
			
			actualizarSaldo();
			actualizarHistorial();
			
			txtCantidad.setText("");
			
		} catch (SQLException ex) {
			actualizarSaldo();
			
			mostrarError("No se ha podido completar la operación");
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
	
	// Recuperar los movimientos de la BD y actualizar la tabla
	private void actualizarHistorial() {

	    try {

	        movimientosHistorial = casino.obtenerMovimientos(jugador);

	        filtrarHistorial();

	    } catch (SQLException ex) {

	        mostrarError("No se ha podido cargar el historial");
	    }
	}
	
	// Filtrar los movimientos que aparecen en la tabla
	private void filtrarHistorial() {

	    String tipoSeleccionado = (String) comboTipo.getSelectedItem();
	    String juegoSeleccionado = (String) comboJuego.getSelectedItem();

	    modeloHistorial.setRowCount(0);

	    for (Movimiento movimiento : movimientosHistorial) {

	        // Comprobar el filtro de tipo
	        if (!"Todos".equals(tipoSeleccionado)
	                && !tipoSeleccionado.equals(movimiento.getTipo())) {

	            continue;
	        }

	        // Comprobar el filtro de juego
	        if ("Sin juego".equals(juegoSeleccionado)) {

	            if (movimiento.getJuego() != null) {
	                continue;
	            }

	        } else if (!"Todos".equals(juegoSeleccionado)
	                && !juegoSeleccionado.equals(movimiento.getJuego())) {

	            continue;
	        }

	        Object[] fila = {
	                formatearFecha(movimiento.getFecha()),
	                movimiento.getTipo(),
	                movimiento.getJuego(),
	                String.format("%+.2f €", movimiento.getImporte()),
	                String.format("%.2f €", movimiento.getSaldoPosterior())
	        };

	        modeloHistorial.addRow(fila);
	    }

	    labelMovimientos.setText(
	            "Mostrando " + modeloHistorial.getRowCount()
	            + " de " + movimientosHistorial.size()
	            + " movimientos");
	}
	
	// Convertir la fecha de BD en legible
	private String formatearFecha(String fecha) {
		
		try {
			LocalDateTime fechaMovimiento = LocalDateTime.parse(fecha);
			
			return fechaMovimiento.format(FORMATO_FECHA);
		} catch (DateTimeParseException ex) {
			
			return fecha;
		}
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
	
	
	//Render para el historial
	private class RendererHistorial extends DefaultTableCellRenderer {
		
		private static final long serialVersionUID = 1L;
		
		@Override
		public Component getTableCellRendererComponent(
				JTable tabla, Object valor, boolean seleccionado,
				boolean foco, int fila, int columna) {
			
			super.getTableCellRendererComponent(tabla, valor, seleccionado, foco, fila, columna);
			
			setFont(FUENTE_NORMAL);
			setForeground(Color.WHITE);
			
			if (!seleccionado) {
				setBackground(COLOR_PANEL);
			}
			
			//Columna del importe
			if (columna == 3 && valor != null) {
				String importe = valor.toString();
				
				if (importe.startsWith("+")) {
					setForeground(COLOR_POSITIVO);
				} else if (importe.startsWith("-")) {
					setForeground(COLOR_NEGATIVO);
				}
			}
			
			//Columna del tipo de movimiento
			if (columna == 1 && "AJUSTE_ADMIN".equals(valor)) {
				
				setForeground(COLOR_DORADO);
			}
			
			//Alinear los importe y saldos a la derecha+
			if (columna == 3 || columna == 4) {
				setHorizontalAlignment(JLabel.RIGHT);
			} else {
				setHorizontalAlignment(JLabel.LEFT);
			}
			
			return this;
		}
	}

}
