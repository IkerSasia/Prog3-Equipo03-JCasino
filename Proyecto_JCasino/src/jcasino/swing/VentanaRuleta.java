package jcasino.swing;

import java.awt.BorderLayout;

import javax.swing.ImageIcon;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

import javax.swing.BorderFactory;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JTextField;
import javax.swing.SwingConstants;
import javax.swing.border.TitledBorder;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;

import jcasino.dominio.Casino;
import jcasino.dominio.Jugador;
import jcasino.dominio.Ruleta;
import javax.swing.JTable;
import javax.swing.JScrollPane;
import javax.swing.table.DefaultTableModel;
import java.awt.Component;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.sql.SQLException;

import javax.swing.table.DefaultTableCellRenderer;

public class VentanaRuleta extends JFrame {

	private static final long serialVersionUID = 1L;
	private Ruleta ruleta;
	private JTable tablaNumeros;
	// Mostrar cantidad total a apostar
	private JTextField txtCantidad;
	private JLabel labelCosteTotal;

	public VentanaRuleta(Casino casino, Jugador jugador) {
		this.ruleta = casino.getRuleta();

		setTitle("Ruleta");
		setSize(900, 780);
		setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
		setLocationRelativeTo(null);

		// Personalización de la ventana
		Color colorFondo = new Color(46, 139, 87);
		Color colorTexto = Color.WHITE;
		Font fuenteNormal = new Font("Segoe UI", Font.BOLD, 14);

		setLayout(new BorderLayout()); // Creamos el borderLayout
		getContentPane().setBackground(colorFondo); // Poner el color de arriba del marco de la ventana del mismo color
													// que el fondo

		// ---ZONA SUPERIOR: MARCADOR DEL NUMERO---
		JPanel panelMarcador = new JPanel();
		panelMarcador.setBackground(colorFondo);
		panelMarcador.setBorder(BorderFactory.createEmptyBorder(20, 0, 20, 0));
		
		// Imagen de la ruleta
		ImageIcon imagenRuleta = new ImageIcon("imag/ruleta.png");

		JLabel labelImagenRuleta = new JLabel(imagenRuleta);

		panelMarcador.add(labelImagenRuleta);

		// Etiqueta para el numero ganador
		JLabel labelNumeroGanador = new JLabel("?");
		labelNumeroGanador.setFont(new Font("Segoe UI", Font.BOLD, 48));
		labelNumeroGanador.setForeground(Color.WHITE);
		labelNumeroGanador.setOpaque(true); // Lo ponemos para que el fondo del texto se pinte7
		labelNumeroGanador.setBackground(Color.GRAY);
		labelNumeroGanador.setHorizontalAlignment(SwingConstants.CENTER);
		labelNumeroGanador.setPreferredSize(new Dimension(100, 100)); // Hacemos un cuadrado grande para mostrar el
																		// numero

		panelMarcador.add(labelNumeroGanador);

		// ---ZONA CENTRAL: PANEL DE APUESTAS---
		JPanel panelApuestas = new JPanel();
		panelApuestas.setLayout(new BoxLayout(panelApuestas, BoxLayout.Y_AXIS));
		panelApuestas.setBackground(colorFondo);

		// Creamos un borde para el titulo con la zona de apuestas
		TitledBorder bordeApuestas = BorderFactory.createTitledBorder(BorderFactory.createLineBorder(Color.black),
				"Tu Apuesta");
		bordeApuestas.setTitleColor(Color.LIGHT_GRAY);
		bordeApuestas.setTitleFont(new Font("Segoe UI", Font.BOLD, 14));
		bordeApuestas.setTitleJustification(TitledBorder.CENTER); // Centramos el borde

		panelApuestas.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createEmptyBorder(10, 40, 10, 40), // Margen
																													// Exterior
				bordeApuestas)); // Margen interior con el titulo

		// Fila 1: Cantidad a apostar
		JPanel panelCantidad = new JPanel(new FlowLayout());
		panelCantidad.setBackground(colorFondo);
		JLabel labelCantidad = new JLabel("Cantidad a apostar(€):");
		labelCantidad.setForeground(colorTexto);
		labelCantidad.setFont(fuenteNormal);
		txtCantidad = new JTextField(10);

		labelCosteTotal = new JLabel("Total apostado: 0.00 €");
		labelCosteTotal.setForeground(colorTexto);
		labelCosteTotal.setFont(fuenteNormal);

		txtCantidad.getDocument().addDocumentListener(new DocumentListener() {

			@Override
			public void insertUpdate(DocumentEvent e) {
				actualizarCosteTotal();
			}

			@Override
			public void removeUpdate(DocumentEvent e) {
				actualizarCosteTotal();
			}

			@Override
			public void changedUpdate(DocumentEvent e) {
				actualizarCosteTotal();
			}
		});
		panelCantidad.add(labelCantidad);
		panelCantidad.add(txtCantidad);
		panelCantidad.add(labelCosteTotal);

		// Fila 2: Botones de seleccion de color
		JPanel panelBotonesApuesta = new JPanel(new FlowLayout(FlowLayout.CENTER, 20, 10));
		panelBotonesApuesta.setBackground(colorFondo);

		// Boton rojo
		JButton botonApostarRojo = new JButton("ROJO");
		botonApostarRojo.setBackground(new Color(220, 20, 60)); // color rojo
		botonApostarRojo.setForeground(Color.WHITE);
		botonApostarRojo.setFont(new Font("Segoe UI", Font.BOLD, 14));
		botonApostarRojo.setFocusPainted(false);
		botonApostarRojo.setCursor(new Cursor(Cursor.HAND_CURSOR));

		botonApostarRojo.addActionListener(new ActionListener() {
			@Override
			public void actionPerformed(ActionEvent e) {
				ruleta.setColorApostado("ROJO");
				tablaNumeros.repaint(); // repintamos para que se quite lo amarillo al seleccionar color
				actualizarCosteTotal();
			}
		});

		// Boton negro
		JButton botonApostarNegro = new JButton("NEGRO");
		botonApostarNegro.setBackground(Color.BLACK);
		botonApostarNegro.setForeground(Color.WHITE);
		botonApostarNegro.setFont(new Font("Segoe UI", Font.BOLD, 14));
		botonApostarNegro.setFocusPainted(false);
		botonApostarNegro.setCursor(new Cursor(Cursor.HAND_CURSOR));

		botonApostarNegro.addActionListener(new ActionListener() {
			@Override
			public void actionPerformed(ActionEvent e) {
				ruleta.setColorApostado("NEGRO");
				tablaNumeros.repaint(); // repintamos para que se quite lo amarillo al seleccionar color
				actualizarCosteTotal();
			}
		});

		// Boton Verde
		JButton botonApostarVerde = new JButton("VERDE");
		botonApostarVerde.setBackground(new Color(0, 100, 0)); // Un verde más oscuro que el fondo
		botonApostarVerde.setForeground(Color.WHITE);
		botonApostarVerde.setFont(new Font("Segoe UI", Font.BOLD, 14));
		botonApostarVerde.setFocusPainted(false);
		botonApostarVerde.setCursor(new Cursor(Cursor.HAND_CURSOR));

		botonApostarVerde.addActionListener(new ActionListener() {
			@Override
			public void actionPerformed(ActionEvent e) {
				ruleta.setColorApostado("VERDE");
				tablaNumeros.repaint(); // repintamos para que se quite lo amarillo al seleccionar color
				actualizarCosteTotal();
			}
		});

		panelBotonesApuesta.add(botonApostarRojo);
		panelBotonesApuesta.add(botonApostarNegro);
		panelBotonesApuesta.add(botonApostarVerde);

		panelApuestas.add(panelCantidad);
		panelApuestas.add(panelBotonesApuesta);
		panelApuestas.add(crearTablaNumeros());

		// ---ZONA INFERIOR: BOTONES DE ACCIÓN---
		JPanel panelSur = new JPanel(new FlowLayout(FlowLayout.CENTER, 30, 20));
		panelSur.setBackground(colorFondo);

		JLabel labelSaldo = new JLabel(String.format("Saldo actual: %.2f €", jugador.getSaldo()));
		labelSaldo.setForeground(colorTexto);
		labelSaldo.setFont(fuenteNormal);
		
		JButton botonVolver = new JButton("SALIR");
		botonVolver.setFont(new Font("Segoe UI", Font.BOLD, 14));
		botonVolver.setBackground(new Color(180, 50, 50));
		botonVolver.setForeground(Color.WHITE);
		botonVolver.setFocusPainted(false);
		botonVolver.setCursor(new Cursor(Cursor.HAND_CURSOR));

		JButton botonGirar = new JButton("GIRAR RULETA");
		botonGirar.setFont(new Font("Segoe UI", Font.BOLD, 14));
		botonGirar.setBackground(new Color(70, 70, 70));
		botonGirar.setForeground(Color.WHITE);
		botonGirar.setFocusPainted(false);
		botonGirar.setCursor(new Cursor(Cursor.HAND_CURSOR));

		// ACCION DEL BOTON VOLVER
		botonVolver.addActionListener(new ActionListener() {

			@Override
			public void actionPerformed(ActionEvent e) {
				new VentanaMenuJuegos(casino, jugador);
				dispose();
			}
		});

		// ACCION DEL BOTON GIRAR
		botonGirar.addActionListener(new ActionListener() {

			@Override
			public void actionPerformed(ActionEvent e) {
				try {
					double apuesta = Double.parseDouble(txtCantidad.getText().trim());

					double saldoAnterior = jugador.getSaldo();
					double costeTotal = ruleta.calcularCosteTotal(apuesta);

					double premio = ruleta.jugar(apuesta, jugador);
					labelSaldo.setText(String.format("Saldo actual: %.2f €", jugador.getSaldo()));

					casino.guardarResultadoJuego(jugador, "Ruleta",
					        saldoAnterior, costeTotal, premio,
					        "Número ganador: " + ruleta.getNumeroGanador());

					labelNumeroGanador.setText(String.valueOf(ruleta.getNumeroGanador()));

					String colorGanador = ruleta.getColorGanador();
					if (colorGanador.equals("VERDE")) {
						labelNumeroGanador.setBackground(Color.GREEN);
					} else if (colorGanador.equals("ROJO")) {
						labelNumeroGanador.setBackground(Color.RED);
					} else {
						labelNumeroGanador.setBackground(Color.BLACK);
					}

					if (premio > 0) {
						JOptionPane.showMessageDialog(VentanaRuleta.this, "¡Has ganado " + premio + "€ !");
					} else {
						JOptionPane.showMessageDialog(VentanaRuleta.this, "No hubo suerte, sigue intentandolo");
					}

				} catch (NumberFormatException e2) {
					JOptionPane.showMessageDialog(VentanaRuleta.this, "Introduce una cantidad válida");
				} catch (IllegalArgumentException | IllegalStateException e2) {
					JOptionPane.showMessageDialog(VentanaRuleta.this, e2.getMessage());
				} catch (SQLException ex) {
				    JOptionPane.showMessageDialog(VentanaRuleta.this,
				            "No se ha podido guardar completamente la partida en la BD");
				}

			}
		});
		
		panelSur.add(labelSaldo);
		panelSur.add(botonGirar);
		panelSur.add(botonVolver);

		// Añadimos todo a la ventana principal
		add(panelMarcador, BorderLayout.NORTH);
		add(panelApuestas, BorderLayout.CENTER);
		add(panelSur, BorderLayout.SOUTH);
		setVisible(true);

	}

	// Contenido entrega 2
	private void actualizarCosteTotal() {
		try {
			double cantidad = Double.parseDouble(txtCantidad.getText().trim()); // Convertimos el texto a numeros

			if (!Double.isFinite(cantidad) || cantidad <= 0) { // Cantidad incorrecta, no mostramos la cantidad total
				labelCosteTotal.setText("Total apostado: —");
				return;
			}

			double total = ruleta.calcularCosteTotal(cantidad);
			labelCosteTotal.setText(String.format("Total apostado: %.2f €", total)); // Calculamos el coste

		} catch (NumberFormatException e) {
			labelCosteTotal.setText("Total apostado: —");
		}
	}

	private JScrollPane crearTablaNumeros() {
		Object[][] datos = new Object[3][13]; // 3 filas, 13columnas

		// El cero queda en la primera columna y en la fila central
		datos[1][0] = 0;

		// Las otras columnas contienen los números del 1 al 36
		for (int fila = 0; fila < 3; fila++) {
			for (int columna = 1; columna < 13; columna++) {
				datos[fila][columna] = columna * 3 - fila;
			}
		}

		DefaultTableModel modelo = new DefaultTableModel(datos, new String[13]) {

			@Override
			public boolean isCellEditable(int fila, int columna) {
				return false;
			}
		};

		tablaNumeros = new JTable(modelo);
		tablaNumeros.setTableHeader(null);
		tablaNumeros.setRowHeight(32); // 32 pixeles de alto
		tablaNumeros.setRowSelectionAllowed(false); // no se pueden seleccionar filas completas
		tablaNumeros.setFont(new Font("Segoe UI", Font.BOLD, 14));

		// Conectamos cada clic con la lista de números apostados
		tablaNumeros.addMouseListener(new MouseAdapter() {

			@Override
			public void mouseClicked(MouseEvent e) {

				// Recoger la info de que casilla se pulsa
				int fila = tablaNumeros.rowAtPoint(e.getPoint());
				int columna = tablaNumeros.columnAtPoint(e.getPoint());

				// Los huecos de al lado del 0 no cuentan
				if (fila < 0 || columna < 0) {
					return;
				}

				// Leemos el contenido de la casilla
				Object valor = tablaNumeros.getValueAt(fila, columna);

				// Los dos huecos junto al cero no contienen un número.
				if (valor != null) {
					int numero = (Integer) valor;

					// Actualizamos la tabla con las selecciones guardas
					ruleta.seleccionarNumero(numero);
					tablaNumeros.repaint();
					actualizarCosteTotal();
				}
			}
		});

		// Como se pinta cada casilla.
		tablaNumeros.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
			@Override
			public Component getTableCellRendererComponent(JTable tabla, Object valor, boolean seleccionada,
					boolean foco, int fila, int columna) {

				super.getTableCellRendererComponent(tabla, valor, seleccionada, foco, fila, columna);

				setHorizontalAlignment(SwingConstants.CENTER);
				setBorder(BorderFactory.createLineBorder(Color.WHITE));
				setForeground(Color.WHITE);

				// Devolvemos la celda vacia por los huecos de al lado del 0
				if (valor == null) {
					setText("");
					setBackground(new Color(46, 139, 87));
					return this;
				}

				int numero = (Integer) valor;

				// Comprobamos si el numero esta en la lista de apuestas
				if (ruleta.estaSeleccionado(numero)) {

					// Ponemos un color amarillo al fondo de los numeros seleccionados para la
					// apuesta
					setBackground(Color.YELLOW);
					setForeground(Color.BLACK);

				} else {

					// Si no esta seleccionado miramos el color que tiene
					String color = Ruleta.obtenerColor(numero);

					// Los numeros no seleccionados, los pintamos con su color correspondiente
					if (color.equals("ROJO")) {
						setBackground(new Color(190, 35, 45));
					} else if (color.equals("NEGRO")) {
						setBackground(Color.BLACK);
					} else {
						setBackground(new Color(0, 100, 0));
					}
				}

				return this;

			}

		});

		JScrollPane scroll = new JScrollPane(tablaNumeros); // Scrollpanel por si no cabe
		scroll.setPreferredSize(new Dimension(600, 105));
		scroll.setMaximumSize(new Dimension(2000, 105)); // maximo que se puede ampliar la ventana

		return scroll;
	}

}
