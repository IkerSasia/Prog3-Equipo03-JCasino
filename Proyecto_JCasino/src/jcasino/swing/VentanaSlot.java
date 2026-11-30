package jcasino.swing;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridLayout;
import java.awt.Image;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.sql.SQLException;
import java.util.Random;

import javax.swing.BorderFactory;
import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.SwingUtilities;
import javax.swing.table.DefaultTableModel;
import java.awt.FlowLayout;

import jcasino.dominio.Casino;
import jcasino.dominio.Jugador;
import jcasino.dominio.Slot;

public class VentanaSlot extends JFrame {
	
	private static final long serialVersionUID = 1L;
	private Slot slot;
	private boolean girando = false; // Evita iniciar otro hilo mientras esta girando
	private Random random = new Random(); // Para ir cambiando las imagenes durante la tirada
	
	//3 JLabel independientes (uno para cada rodillo), en vez del texto
		private JLabel labelRanura1;
		private JLabel labelRanura2;
		private JLabel labelRanura3;
	
	// Array que asocia cada número del 1 al 7 que genera Slot con su archivo de imagen correspondiente
	private static final String[] ARCHIVOS_IMAGENES = {
				"bar.png",      // Posición 0 -> valor 1
				"sandia.png",   // Posición 1 -> valor 2
				"uva.png",      // Posición 2 -> valor 3
				"toro.png",     // Posición 3 -> valor 4
				"diamante.png", // Posición 4 -> valor 5
				"corazon.png",  // Posición 5 -> valor 6
				"siete.png"     // Posición 6 -> valor 7 (Jackpot)
	};
	
	public VentanaSlot (Casino casino, Jugador jugador) {
		this.slot = casino.getSlot();
		
		setTitle("Slot");
		setSize(650, 500);
		setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
		setLocationRelativeTo(null);
		
		Color colorFondo = new Color(40, 120, 80);
		Color colorTexto = Color.WHITE;
		Font fuenteTitulo = new Font("Segoe UI", Font.BOLD, 20);

		//Borramos la fuente slot pq ya no hay numeros, ahora son imagenes
		Font fuenteBotones = new Font("Segoe UI", Font.BOLD, 14);

		
		
		// PANEL SUPERIOR - TITULO:
		JPanel panelSuperior = new JPanel();
		panelSuperior.setBackground(colorFondo);
		panelSuperior.setBorder(BorderFactory.createEmptyBorder(10, 0, 0, 0));
		
		JLabel labelTitulo = new JLabel("SLOT");
		labelTitulo.setFont(fuenteTitulo);
		labelTitulo.setForeground(colorTexto);
		
		JLabel labelSaldo = new JLabel("Saldo actual: " + jugador.getSaldo() + " €", JLabel.CENTER);
		labelSaldo.setFont(fuenteBotones);
		labelSaldo.setForeground(Color.YELLOW);
		
		panelSuperior.add(labelTitulo);
		panelSuperior.add(labelSaldo);
		add(panelSuperior, BorderLayout.NORTH);
			
		
		//PANEL CENTRAL - RODILLOS 
		JPanel panelCentro = new JPanel();
		panelCentro.setBackground(colorFondo);
		panelCentro.setBorder(BorderFactory.createEmptyBorder(70,20,20,20));
		panelCentro.setLayout(new BorderLayout());
		
		//Creamos un panel con GridLayout (1 fila, 3 columnas, 15 de separación) para contener las 3 imágenes
		JPanel panelRodillos = new JPanel(new GridLayout(1, 3, 15, 0));
		panelRodillos.setPreferredSize(new Dimension(370, 100));		
		panelRodillos.setBackground(colorFondo);
		panelRodillos.setBorder(BorderFactory.createLineBorder(Color.WHITE, 2));
		
		
		
		
		// Inicializamos los 3 JLabel usando el método auxiliar crearLabelRanura() y los añadimos al panel
		labelRanura1 = crearLabelRanura();
		labelRanura2 = crearLabelRanura();
		labelRanura3 = crearLabelRanura();
				
		panelRodillos.add(labelRanura1);
		panelRodillos.add(labelRanura2);
		panelRodillos.add(labelRanura3);
		
		
		JPanel contenedorRodillos = new JPanel(new FlowLayout(FlowLayout.CENTER, 0, 25));
		contenedorRodillos.setBackground(colorFondo);
		contenedorRodillos.add(panelRodillos);

		panelCentro.add(contenedorRodillos, BorderLayout.CENTER);
		add(panelCentro, BorderLayout.CENTER);
		
	
		
		
		
		//Creacion de una jtable para añadir las combinaciones y sus premios posibles
		
		String[] columnas = {"Combinacion", "Tipo", "Premio"};
		Object [][] filas = {
				{"7-7-7", "Jackpot", "x50 apuesta"},
				{"Diamante x3", "Triple", "x20 apuesta"},
				{"Corazon x3", "Triple", "x15 apuesta"},
				{"Toro x3", "Triple", "x10 apuesta"},
				{"Uva x3", "Triple", "x8 apuesta"},
				{"Sandia x3", "Triple", "x6 apuesta"},
				{"BAR x3", "Triple", "x5 apuesta"},
				{"Pareja igual", "Doble", "x2 apuesta"}
		};
		
		// Creamos el modelo de datos de la tabla pasándole las filas y las columnas
		DefaultTableModel modeloTabla = new DefaultTableModel(filas,columnas) {

			@Override
			public boolean isCellEditable(int row, int column) {
				
				return false; //Evita que el jugador edite las celdas de premios al hacer doble click
			}
			
			
		};
		
		//Jtable para visualizar la tabla en la ventana slot
		JTable tablaPremios = new JTable(modeloTabla);
		tablaPremios.setRowHeight(24); // Fijamos la altura de cada fila en 24
		tablaPremios.setBackground(new Color(35,35,35)); //color de fondo gris oscuro a las celdas de la tabla
		tablaPremios.setForeground(Color.WHITE); //texto de las celdas en color blanco
		tablaPremios.setFont(new Font("Segoe UI", Font.PLAIN, 12)); 
		tablaPremios.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 12));
		tablaPremios.getTableHeader().setBackground(new Color(25, 25, 25)); //color de fondo de la cabecera de columnas, tono aún más oscuro
		tablaPremios.getTableHeader().setForeground(Color.YELLOW); //texto de las cabeceras en amarillo para destacar los títulos de columna
		tablaPremios.getTableHeader().setReorderingAllowed(false); // Impedimos que el usuario arrastre y cambie el orden de las columnas
	
		JScrollPane scrollTabla = new JScrollPane(tablaPremios);
		int altoFilas = tablaPremios.getRowHeight() * modeloTabla.getRowCount();
		int altoCabecera = tablaPremios.getTableHeader().getPreferredSize().height;
		scrollTabla.setPreferredSize(new Dimension(235, altoFilas + altoCabecera + 4));
		scrollTabla.setBorder(BorderFactory.createLineBorder(new Color(80, 80, 80), 1));
		scrollTabla.setBackground(colorFondo);
		scrollTabla.getViewport().setBackground(colorFondo);

		JPanel panelDerecha = new JPanel(new FlowLayout(FlowLayout.CENTER, 0, 70));
		panelDerecha.setBackground(colorFondo);
		panelDerecha.setBorder(BorderFactory.createEmptyBorder(0, 0, 0, 20));
		panelDerecha.add(scrollTabla);

		// Añadimos el contenedor con la tabla al lado derecho de la ventana (BorderLayout.EAST)
		add(panelDerecha, BorderLayout.EAST);
		
		
		
		//Sub-panel para introducir la cantidad de apuesta
		
		JPanel panelApuesta = new  JPanel();
		panelApuesta.setBackground(colorFondo);
		JLabel labelApuesta = new JLabel("Cantidad a apostar (€):");
		labelApuesta.setForeground(colorTexto);
		labelApuesta.setFont(fuenteBotones);
		
		//Creamos un jtext para introducir la cantidad de apuesta deseada
		JTextField txtApuesta = new JTextField("10.0", 6);
		txtApuesta.setFont(fuenteBotones);
		
		//Añadimos todo al panel
		panelApuesta.add(labelApuesta);
		panelApuesta.add(txtApuesta);
		panelCentro.add(panelApuesta, BorderLayout.NORTH);
		
		
		
		//PANEL INFERIOR - BOTON DE GIRAR Y BOTON DE VOLVER
		JPanel panelInferior = new JPanel();
		panelInferior.setBackground(colorFondo);
		panelInferior.setBorder(BorderFactory.createEmptyBorder(0, 0, 15, 0));
		
		JButton botonGirar = new JButton("GIRAR SLOT");
		JButton botonVolver = new JButton("SALIR");
		
		//Aplicamos el mismo diseño de colores a los botones
		botonGirar.setBackground(new Color(70, 70, 70));
		botonGirar.setForeground(colorTexto);
		botonGirar.setFont(fuenteBotones);
		botonGirar.setFocusPainted(false);

		botonVolver.setBackground(new Color(180, 50, 50));
		botonVolver.setForeground(colorTexto);
		botonVolver.setFont(fuenteBotones);
		botonVolver.setFocusPainted(false);
		
		panelInferior.add(botonGirar);
		panelInferior.add(botonVolver);
		add(panelInferior, BorderLayout.SOUTH);
		
		//Cargamos 3 imágenes iniciales (1=bar, 2=sandia, 3=uva) nada más abrir la ventana
		actualizarImagenes(1, 2, 3);

		
		// ACCIONES DE LOS BOTONES
		
		botonVolver.addActionListener(new ActionListener() { // el boton "volver" vuelve a la ventana de menu de juegos
			
			@Override
			public void actionPerformed(ActionEvent e) {
				new VentanaMenuJuegos(casino, jugador);
				dispose();
			}
		} );
		
		//Programamos la funcionalidad del boton Girar
		
		botonGirar.addActionListener(new ActionListener() {
			
			@Override
			//Colocamos el valor aleatorio a las 3 ranuras de la Slot
			public void actionPerformed(ActionEvent e) {
				
					if (girando) { // Si ya está girando, salimos del método sin abrir el menú ni cerrar la ventana
						return;
					}
				
				try {
					double apuesta = Double.parseDouble(txtApuesta.getText().trim());

				    double saldoAnterior = jugador.getSaldo();

				    double premio = slot.jugar(apuesta, jugador);

				    casino.guardarResultadoJuego(jugador, "Slot",
				            saldoAnterior, apuesta, premio,
				            "Combinación: " + slot.getRanura1() + " - "
				            + slot.getRanura2() + " - " + slot.getRanura3());
					
					girando = true; // Marcamos que empieza el giro
					botonGirar.setEnabled(false); // Deshabilitamos el botón de girar para que no se pulse mientras dura la animación
					botonVolver.setEnabled(false); // Deshabilitamos el botón de volver para que no se pulse mientras dura la animación
					
					
					Thread hiloGiro = new Thread(new Runnable() {
						
						@Override
						public void run() {
							try {
								final int r1 = random.nextInt(7) +1; //símbolo temporal aleatorio del 1 al 7 para la primera ranura
								final int r2 =random.nextInt(7) +1;//símbolo temporal aleatorio del 1 al 7 para la segunda ranura
								final int r3 = random.nextInt(7) +1; //símbolo temporal aleatorio del 1 al 7 para la tercera ranura
								
								
								SwingUtilities.invokeLater(new Runnable() {
									
									@Override
									public void run() {
										// Cambiamos las 3 imágenes de la ventana por los valores aleatorios de este paso
										actualizarImagenes(r1, r2, r3);
									}
								});
								
								Thread.sleep(90);
								
							// Si otro hilo interrumpe a hiloGiro durante Thread.sleep:
							} catch (InterruptedException ex) {
								Thread.currentThread().interrupt();
							}
							// Una vez acabado el bucle de giro, volvemos al EDT para mostrar el resultado definitivo
							SwingUtilities.invokeLater(new Runnable() {
								
								@Override
								public void run() {
									// En vez de cambiar el texto con setText("[1] - [1] - [1]"), actualizamos los 3 iconos con los números que salieron
									actualizarImagenes(slot.getRanura1(), slot.getRanura2(), slot.getRanura3());
									labelSaldo.setText("Saldo actual: " + jugador.getSaldo() + " €");
									
									if (slot.esJackpot()) {
										JOptionPane.showMessageDialog(VentanaSlot.this, "¡JACKPOT! Has ganado "+premio+"€");
									}else if(premio > 0) {
										JOptionPane.showMessageDialog(VentanaSlot.this, "¡PREMIO! Has ganado "+premio+"€");
									}
									girando = false;
									botonGirar.setEnabled(true); // Volvemos a habilitar el botón de girar para permitir nuevas tiradas
									botonVolver.setEnabled(true);// Volvemos a habilitar el botón de volver para permitir nuevas tiradas
									
								}
							});
							
						}
					});
					hiloGiro.start();
					
			
					
				} catch (NumberFormatException e2) {
					JOptionPane.showMessageDialog(VentanaSlot.this, "Introduce una cantidad valida");
				} catch (IllegalArgumentException | IllegalStateException e2) {
					JOptionPane.showMessageDialog(VentanaSlot.this, e2.getMessage());
				} catch (SQLException ex) {
				    labelSaldo.setText("Saldo actual: " + jugador.getSaldo() + " €");

				    JOptionPane.showMessageDialog(VentanaSlot.this,
				            "No se ha podido guardar completamente la partida en la BD");
				}
				
			}
			
		});
		setVisible(true);
	}
	// Creamos cada casilla del rodillo centrada y con fondo oscuro para que resalten las imagenes
		private JLabel crearLabelRanura() {
			JLabel label = new JLabel("", JLabel.CENTER);
			Dimension tamCasilla = new Dimension(120, 90);
			label.setPreferredSize(tamCasilla);
			label.setMinimumSize(tamCasilla);
			label.setMaximumSize(tamCasilla);
			label.setOpaque(true);
			label.setBackground(Color.WHITE);
	
			return label;
		}
		
		// Recibe los 3 números de la tirada (1..7) y actualiza el icono de cada JLabel
		private void actualizarImagenes(int r1, int r2, int r3) {
			labelRanura1.setIcon(cargarIcono(r1));
			labelRanura2.setIcon(cargarIcono(r2));
			labelRanura3.setIcon(cargarIcono(r3));	
		}
		
		// Busca la imagen en "img/slot/", comprueba que exista 
		private ImageIcon cargarIcono(int valor) {
			ImageIcon original = new ImageIcon("imag/" + ARCHIVOS_IMAGENES[valor - 1]);
			Image escalada = original.getImage().getScaledInstance(75, 65, Image.SCALE_SMOOTH);
			return new ImageIcon(escalada);
		}
}
	

