package vista;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Image;
import java.awt.Insets;
import java.net.URL;
import java.text.Normalizer;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Function;
import javax.swing.BorderFactory;
import javax.swing.BoxLayout;
import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JProgressBar;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.ScrollPaneConstants;
import javax.swing.SwingConstants;
import javax.swing.UIManager;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;
import javax.swing.border.TitledBorder;

import controlador.Controlador;
import modelo.Ataque;
import modelo.Carta;
import modelo.Juego;
import modelo.Jugador;
import modelo.Resultado;
import modelo.pokemones.Pokemon;


public class VistaGUI extends JFrame implements VistaJuego{

    private Juego juego;
    private Controlador controlador;
    private Carta cartaSeleccionada = null;
    private JLabel lblPuntos;
    private JLabel puntosActual;
    private JLabel puntosRival;
    private JLabel lblTurno;
    private JLabel lblJugadorActual;

    private JLabel activoActual;
    private JLabel banco1Actual;
    private JLabel banco2Actual;
    private JLabel activoRival;
    private JLabel banco1Rival;
    private JLabel banco2Rival;

    private JLabel energiaActivoActual;
    private JLabel psActivoActual;
    private JProgressBar barPsActivoActual;
    private JLabel energiaActivoRival;
    private JLabel psActivoRival;
    private JProgressBar barPsActivoRival;

    private JLabel lblRegistro;
    private JTextArea txtRegistro;

    private JButton btnEnergia;
    private JButton btnEntrenador;
    private JButton btnBanco;
    private JButton btnActivo;
    private JButton btnEvolucionar;
    private JButton btnAtacar;
    private JButton btnTurno;

    private JPanel panelCartasMano;

    /** Etiqueta con fondo translúcido que pinta su fondo ella misma (evita residuos al repintar). */
    private static class EtiquetaTranslucida extends JLabel {

        EtiquetaTranslucida() {
            setOpaque(false);
        }

        @Override
        protected void paintComponent(java.awt.Graphics g) {
            g.setColor(getBackground());
            g.fillRect(0, 0, getWidth(), getHeight());
            super.paintComponent(g);
        }
    }

    public VistaGUI(Jugador j1, Jugador j2) {
        this.juego = new Juego(j1, j2);
        construirInterfaz();
        aplicarEstiloPokemonTCG();
        actualizarTablero();
        pack();
        setLocationRelativeTo(null);
    }

    // ------------------------------------------------------------------
    // Construcción de la interfaz
    // ------------------------------------------------------------------

    private void construirInterfaz() {
        setTitle("Pokémon TCG - Univalle");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        PanelConFondo fondo = new PanelConFondo("/Imagenes/fondo.jpg");
        fondo.setLayout(new BorderLayout(0, 8));
        fondo.setBorder(new EmptyBorder(10, 16, 12, 16));
        fondo.add(crearBarraSuperior(), BorderLayout.NORTH);
        fondo.add(crearTablero(), BorderLayout.CENTER);
        fondo.add(crearZonaInferior(), BorderLayout.SOUTH);
        setContentPane(fondo);
    }

    private JPanel crearBarraSuperior() {
        lblPuntos = new JLabel("PUNTOS:");
        puntosActual = new EtiquetaTranslucida();
        puntosRival = new EtiquetaTranslucida();
        lblTurno = new EtiquetaTranslucida();
        lblJugadorActual = new EtiquetaTranslucida();

        JPanel izquierda = new JPanel(new FlowLayout(FlowLayout.LEFT, 14, 0));
        izquierda.setOpaque(false);
        izquierda.add(lblPuntos);
        izquierda.add(puntosActual);
        izquierda.add(puntosRival);

        JPanel derecha = new JPanel(new FlowLayout(FlowLayout.RIGHT, 14, 0));
        derecha.setOpaque(false);
        derecha.add(lblTurno);
        derecha.add(lblJugadorActual);

        JPanel barra = new JPanel(new BorderLayout());
        barra.setOpaque(false);
        barra.add(izquierda, BorderLayout.WEST);
        barra.add(derecha, BorderLayout.EAST);
        return barra;
    }

    private JPanel crearTablero() {
        lblRegistro = new JLabel("REGISTRO DE EVENTOS");
        txtRegistro = new JTextArea(12, 28);
        JScrollPane scroll = new JScrollPane(txtRegistro);

        JPanel panelRegistro = new JPanel(new BorderLayout(0, 6));
        panelRegistro.setOpaque(false);
        panelRegistro.add(lblRegistro, BorderLayout.NORTH);
        panelRegistro.add(scroll, BorderLayout.CENTER);

        banco1Rival = crearSlot();
        activoRival = crearSlot();
        banco2Rival = crearSlot();
        banco1Actual = crearSlot();
        activoActual = crearSlot();
        banco2Actual = crearSlot();

        energiaActivoRival = new EtiquetaTranslucida();
        psActivoRival = new EtiquetaTranslucida();
        barPsActivoRival = new JProgressBar();
        energiaActivoActual = new EtiquetaTranslucida();
        psActivoActual = new EtiquetaTranslucida();
        barPsActivoActual = new JProgressBar();

        JPanel filaRival = crearFila(banco1Rival, activoRival, banco2Rival,
                energiaActivoRival, psActivoRival, barPsActivoRival);
        JPanel filaActual = crearFila(banco1Actual, activoActual, banco2Actual,
                energiaActivoActual, psActivoActual, barPsActivoActual);

        JPanel tablero = new JPanel(new GridBagLayout());
        tablero.setOpaque(false);
        GridBagConstraints c = new GridBagConstraints();

        c.gridx = 0;
        c.gridy = 0;
        c.gridheight = 2;
        c.anchor = GridBagConstraints.NORTHWEST;
        c.insets = new Insets(4, 4, 4, 30);
        tablero.add(panelRegistro, c);

        c.gridx = 1;
        c.gridheight = 1;
        c.weightx = 1;
        c.fill = GridBagConstraints.HORIZONTAL;
        c.anchor = GridBagConstraints.CENTER;
        c.insets = new Insets(4, 0, 8, 0);
        c.gridy = 0;
        tablero.add(filaRival, c);
        c.gridy = 1;
        tablero.add(filaActual, c);
        return tablero;
    }

    private JLabel crearSlot() {
        return new EtiquetaTranslucida();
    }

    private JPanel envolverSlot(JLabel slot, int ancho, int alto) {
        Dimension d = new Dimension(ancho, alto);
        slot.setPreferredSize(d);
        slot.setMinimumSize(d);
        slot.setMaximumSize(d);
        slot.setHorizontalAlignment(SwingConstants.CENTER);

        JPanel marco = new JPanel(new BorderLayout());
        marco.setOpaque(false);
        marco.setBorder(new LineBorder(Color.BLACK, 2, true));
        marco.add(slot, BorderLayout.CENTER);
        return marco;
    }

    private JPanel crearFila(JLabel banco1, JLabel activo, JLabel banco2,
            JLabel energia, JLabel ps, JProgressBar barra) {
        JPanel estadisticas = new JPanel();
        estadisticas.setOpaque(false);
        estadisticas.setLayout(new BoxLayout(estadisticas, BoxLayout.Y_AXIS));
        energia.setAlignmentX(LEFT_ALIGNMENT);
        ps.setAlignmentX(LEFT_ALIGNMENT);
        barra.setAlignmentX(LEFT_ALIGNMENT);
        barra.setMaximumSize(new Dimension(170, 16));
        barra.setPreferredSize(new Dimension(170, 16));
        estadisticas.add(energia);
        estadisticas.add(javax.swing.Box.createVerticalStrut(8));
        estadisticas.add(ps);
        estadisticas.add(javax.swing.Box.createVerticalStrut(10));
        estadisticas.add(barra);

        JPanel fila = new JPanel(new FlowLayout(FlowLayout.CENTER, 36, 0));
        fila.setOpaque(false);
        fila.add(envolverSlot(banco1, 130, 160));
        fila.add(envolverSlot(activo, 140, 190));
        fila.add(envolverSlot(banco2, 130, 160));
        fila.add(estadisticas);
        return fila;
    }

    private JPanel crearZonaInferior() {
        btnEnergia = new JButton("ADJUNTAR ENERGIA");
        btnEntrenador = new JButton("JUGAR ENTRENADOR");
        btnBanco = new JButton("PONER EN BANCO");
        btnActivo = new JButton("RETIRAR ACTIVO");
        btnEvolucionar = new JButton("EVOLUCIONAR");
        btnAtacar = new JButton("ATACAR");
        btnTurno = new JButton("PASAR TURNO");

        btnEnergia.addActionListener(e -> accionAdjuntarEnergia());
        btnEntrenador.addActionListener(e -> accionJugarEntrenador());
        btnBanco.addActionListener(e -> accionPonerEnBanco());
        btnActivo.addActionListener(e -> accionRetirarActivo());
        btnEvolucionar.addActionListener(e -> accionEvolucionar());
        btnAtacar.addActionListener(e -> accionAtacar());
        btnTurno.addActionListener(e -> accionPasarTurno());

        JPanel botones = new JPanel(new GridBagLayout());
        botones.setOpaque(false);
        GridBagConstraints c = new GridBagConstraints();
        c.fill = GridBagConstraints.HORIZONTAL;
        c.insets = new Insets(7, 7, 7, 7);
        c.ipadx = 6;
        c.ipady = 6;
        c.weightx = 1;

        c.gridy = 0;
        c.gridx = 0;
        botones.add(btnEnergia, c);
        c.gridx = 1;
        botones.add(btnEntrenador, c);
        c.gridy = 1;
        c.gridx = 0;
        botones.add(btnBanco, c);
        c.gridx = 1;
        botones.add(btnActivo, c);
        c.gridy = 2;
        c.gridx = 0;
        botones.add(btnEvolucionar, c);
        c.gridx = 1;
        botones.add(btnAtacar, c);
        c.gridy = 3;
        c.gridx = 0;
        c.gridwidth = 2;
        c.fill = GridBagConstraints.NONE;
        c.anchor = GridBagConstraints.CENTER;
        botones.add(btnTurno, c);

        panelCartasMano = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 10));
        JScrollPane scrollMano = new JScrollPane(panelCartasMano,
                ScrollPaneConstants.VERTICAL_SCROLLBAR_AS_NEEDED,
                ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);
        scrollMano.setBorder(null);
        scrollMano.setPreferredSize(new Dimension(860, 200));

        JPanel zona = new JPanel(new BorderLayout(24, 0));
        zona.setOpaque(false);
        zona.add(botones, BorderLayout.WEST);
        zona.add(scrollMano, BorderLayout.CENTER);
        return zona;
    }

    // ------------------------------------------------------------------
    // Estilo
    // ------------------------------------------------------------------

    private void aplicarEstiloPokemonTCG() {
        Font fuenteTitulo = new Font("Segoe UI", Font.BOLD, 15);
        Font fuenteBadge = new Font("Segoe UI", Font.BOLD, 13);
        Font fuenteBoton = new Font("Segoe UI", Font.BOLD, 12);

        lblPuntos.setFont(fuenteBadge);
        lblPuntos.setForeground(Color.WHITE);
        lblRegistro.setFont(new Font("Segoe UI", Font.BOLD, 18));
        lblRegistro.setForeground(Color.WHITE);

        estilizarBadge(lblTurno, new Color(20, 25, 40, 220), new Color(255, 215, 0), fuenteTitulo);
        estilizarBadge(lblJugadorActual, new Color(20, 25, 40, 220), Color.WHITE, fuenteTitulo);
        estilizarBadge(puntosActual, new Color(16, 85, 45, 230), new Color(120, 255, 170), fuenteBadge);
        estilizarBadge(puntosRival, new Color(120, 25, 35, 230), new Color(255, 150, 150), fuenteBadge);

        estilizarBadge(psActivoActual, new Color(22, 110, 50, 230), Color.WHITE, fuenteBadge);
        estilizarBadge(psActivoRival, new Color(150, 30, 40, 230), Color.WHITE, fuenteBadge);
        estilizarBadge(energiaActivoActual, new Color(20, 90, 160, 230), new Color(180, 235, 255), fuenteBadge);
        estilizarBadge(energiaActivoRival, new Color(20, 90, 160, 230), new Color(180, 235, 255), fuenteBadge);

        JLabel[] slots = {activoActual, activoRival, banco1Actual, banco2Actual, banco1Rival, banco2Rival};
        for (JLabel slot : slots) {
            slot.setBackground(new Color(15, 20, 35, 145)); // cristal oscuro semitransparente
            slot.setForeground(new Color(210, 225, 245));
            slot.setFont(new Font("Segoe UI", Font.BOLD, 12));
            slot.setHorizontalAlignment(SwingConstants.CENTER);
            slot.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createLineBorder(new Color(255, 215, 0, 180), 2, true),
                    BorderFactory.createEmptyBorder(2, 2, 2, 2)));
        }

        estilizarBoton(btnAtacar, new Color(211, 47, 47), Color.WHITE, fuenteBoton);       // rojo combate
        estilizarBoton(btnEnergia, new Color(2, 136, 209), Color.WHITE, fuenteBoton);      // azul energía
        estilizarBoton(btnBanco, new Color(56, 142, 60), Color.WHITE, fuenteBoton);        // verde campo
        estilizarBoton(btnEvolucionar, new Color(0, 150, 136), Color.WHITE, fuenteBoton);  // turquesa evolución
        estilizarBoton(btnActivo, new Color(245, 124, 0), Color.WHITE, fuenteBoton);       // naranja retirada
        estilizarBoton(btnEntrenador, new Color(123, 31, 162), Color.WHITE, fuenteBoton);  // morado partidario
        estilizarBoton(btnTurno, new Color(255, 193, 7), new Color(25, 25, 25), fuenteBoton); // dorado fin de turno

        panelCartasMano.setOpaque(true);
        panelCartasMano.setBackground(new Color(12, 16, 28));
        panelCartasMano.setBorder(BorderFactory.createTitledBorder(
                BorderFactory.createLineBorder(new Color(100, 181, 246), 2),
                " TU MANO (Haz clic en una carta para seleccionarla) ",
                TitledBorder.LEFT,
                TitledBorder.TOP,
                new Font("Segoe UI", Font.BOLD, 12),
                new Color(144, 202, 249)));

        txtRegistro.setBackground(new Color(15, 20, 32));
        txtRegistro.setForeground(new Color(230, 240, 255));
        txtRegistro.setFont(new Font("Consolas", Font.PLAIN, 12));
        txtRegistro.setEditable(false);
        txtRegistro.setLineWrap(true);
        txtRegistro.setWrapStyleWord(true);
    }

    private void estilizarBadge(JLabel lbl, Color fondo, Color texto, Font fuente) {
        lbl.setBackground(fondo);
        lbl.setForeground(texto);
        lbl.setFont(fuente);
        lbl.setHorizontalAlignment(SwingConstants.CENTER);
        lbl.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(255, 255, 255, 90), 1, true),
                BorderFactory.createEmptyBorder(4, 10, 4, 10)));
    }

    private void estilizarBoton(JButton btn, Color fondo, Color texto, Font fuente) {
        btn.setBackground(fondo);
        btn.setForeground(texto);
        btn.setFont(fuente);
        btn.setFocusPainted(false);
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btn.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(255, 255, 255, 140), 1, true),
                BorderFactory.createEmptyBorder(8, 14, 8, 14)));
    }

    // ------------------------------------------------------------------
    // Imágenes
    // ------------------------------------------------------------------

    private void mostrarImagen(JLabel label, String archivo, int ancho, int alto) {
        ImageIcon icono = cargarIcono(archivo, ancho, alto);
        if (icono == null) {
            label.setIcon(null);
            label.setText(archivo);
            return;
        }
        label.setIcon(icono);
        label.setText("");
    }

    private ImageIcon cargarIcono(String archivo, int ancho, int alto) {
        URL url = getClass().getResource("/Imagenes/" + archivo);
        if (url == null) {
            return null;
        }
        Image img = new ImageIcon(url).getImage().getScaledInstance(ancho, alto, Image.SCALE_SMOOTH);
        return new ImageIcon(img);
    }

    private String nombreArchivo(String nombreCarta) {
        String n = Normalizer.normalize(nombreCarta, Normalizer.Form.NFD)
                .replaceAll("\\p{M}", "")
                .toLowerCase()
                .replace(" ", "");
        return n + ".jpg";
    }

    // ------------------------------------------------------------------
    // Mostrar el estado del modelo
    // ------------------------------------------------------------------

    private void actualizarTablero() {
        Jugador actual = juego.getJugadorActual();
        Jugador rival = juego.getJugadorRival();

        lblTurno.setText("TURNO: " + juego.getTurnoNumero());
        lblJugadorActual.setText("JUEGA " + actual.getNombre().toUpperCase());
        puntosActual.setText(actual.getNombre() + " " + actual.getPuntos() + "/" + Juego.PUNTOS_VICTORIA);
        puntosRival.setText(rival.getNombre() + " " + rival.getPuntos() + "/" + Juego.PUNTOS_VICTORIA);

        mostrarActivo(activoActual, psActivoActual, energiaActivoActual, actual.getPokemonActivo());
        mostrarActivo(activoRival, psActivoRival, energiaActivoRival, rival.getPokemonActivo());

        mostrarEspacioBanco(banco1Actual, actual.getBanco()[0], "BANCO 1");
        mostrarEspacioBanco(banco2Actual, actual.getBanco()[1], "BANCO 2");
        mostrarEspacioBanco(banco1Rival, rival.getBanco()[0], "BANCO 1");
        mostrarEspacioBanco(banco2Rival, rival.getBanco()[1], "BANCO 2");

        cargarMano();
    }

    private void mostrarActivo(JLabel imagen, JLabel ps, JLabel energia, Pokemon activo) {
        if (activo != null) {
            mostrarImagen(imagen, nombreArchivo(activo.getNombreCarta()), 140, 190);
            ps.setText("PS " + activo.getPs());
            energia.setText("ENERGIA: " + activo.getEnergiaAcumulada());
        } else {
            imagen.setIcon(null);
            imagen.setText("SIN ACTIVO");
            ps.setText("PS 0");
            energia.setText("ENERGIA: 0");
        }
    }

    private void mostrarEspacioBanco(JLabel label, Pokemon pokemon, String textoVacio) {
        if (pokemon != null) {
            mostrarImagen(label, nombreArchivo(pokemon.getNombreCarta()), 130, 160);
        } else {
            label.setIcon(null);
            label.setText(textoVacio);
        }
    }

    private void cargarMano() {
        panelCartasMano.removeAll();
        cartaSeleccionada = null;
        for (Carta carta : juego.getJugadorActual().getMano()) {
            JButton boton = new JButton();
            boton.setPreferredSize(new Dimension(96, 132));
            boton.setIcon(cargarIcono(nombreArchivo(carta.getNombreCarta()), 90, 126));
            if (boton.getIcon() == null) {
                boton.setText(carta.getNombreCarta());
            }
            boton.addActionListener(e -> seleccionarCarta(carta, boton));
            panelCartasMano.add(boton);
        }
        panelCartasMano.revalidate();
        panelCartasMano.repaint();
    }

    private void seleccionarCarta(Carta carta, JButton boton) {
        for (java.awt.Component c : panelCartasMano.getComponents()) {
            ((JButton) c).setBorder(UIManager.getBorder("Button.border"));
        }
        cartaSeleccionada = carta;
        boton.setBorder(BorderFactory.createLineBorder(Color.RED, 3));
    }

    // ------------------------------------------------------------------
    // Utilidades de diálogo
    // ------------------------------------------------------------------

    private void avisar(String mensaje) {
        JOptionPane.showMessageDialog(this, mensaje, "Acción no disponible", JOptionPane.WARNING_MESSAGE);
    }

    private void registrar(String mensaje) {
        if (mensaje != null && !mensaje.isEmpty()) {
            txtRegistro.append(mensaje + "\n");
            txtRegistro.setCaretPosition(txtRegistro.getDocument().getLength());
        }
    }

    private String etiquetaPosicion(Jugador dueno, Pokemon p) {
        int pos = Juego.posicionEn(dueno, p);
        return pos == Juego.ACTIVO ? "Activo" : "Banco " + (pos + 1);
    }

    /** Muestra la lista de Pokémon y devuelve el elegido (null si se cancela). */
    private Pokemon elegirPokemon(Jugador dueno, String mensaje, String titulo,
            List<Pokemon> candidatos, Function<Pokemon, String> detalle) {
        String[] etiquetas = new String[candidatos.size()];
        for (int i = 0; i < candidatos.size(); i++) {
            Pokemon p = candidatos.get(i);
            etiquetas[i] = etiquetaPosicion(dueno, p) + ": " + p.getNombreCarta() + detalle.apply(p);
        }
        Object seleccion = JOptionPane.showInputDialog(this, mensaje, titulo,
                JOptionPane.QUESTION_MESSAGE, null, etiquetas, etiquetas[0]);
        if (seleccion == null) {
            return null;
        }
        for (int i = 0; i < etiquetas.length; i++) {
            if (etiquetas[i].equals(seleccion.toString())) {
                return candidatos.get(i);
            }
        }
        return null;
    }

    private static List<Pokemon> pokemonDelBanco(Jugador jugador) {
        List<Pokemon> banco = new ArrayList<>();
        for (Pokemon p : jugador.getBanco()) {
            if (p != null) {
                banco.add(p);
            }
        }
        return banco;
    }

    // ------------------------------------------------------------------
    // Acciones (eventos de los botones): preguntan, llaman al modelo y muestran
    // ------------------------------------------------------------------

    private void accionAdjuntarEnergia() {
        Resultado v = juego.verificarAdjuntarEnergia();
        if (!v.isExito()) {
            avisar(v.getMensaje());
            return;
        }
        Jugador actual = juego.getJugadorActual();
        Pokemon elegido = elegirPokemon(actual,
                "¿A qué Pokémon deseas adjuntar energía (" + actual.getTipoEnergia() + ")?",
                "Adjuntar Energía", juego.pokemonEnJuego(),
                p -> " (Energía: " + p.getEnergiaAcumulada() + ")");
        if (elegido == null) {
            return;
        }
        Resultado r = juego.adjuntarEnergia(elegido);
        if (!r.isExito()) {
            avisar(r.getMensaje());
            return;
        }
        registrar(r.getMensaje());
        actualizarTablero();
    }

    private void accionPonerEnBanco() {
        Resultado r = juego.ponerEnBanco(cartaSeleccionada);
        if (!r.isExito()) {
            avisar(r.getMensaje());
            return;
        }
        registrar(r.getMensaje());
        actualizarTablero();
    }

    private void accionRetirarActivo() {
        Resultado v = juego.verificarRetirada();
        if (!v.isExito()) {
            avisar(v.getMensaje());
            return;
        }
        Jugador actual = juego.getJugadorActual();
        Pokemon activo = actual.getPokemonActivo();
        Pokemon nuevoActivo = elegirPokemon(actual,
                "¿Qué Pokémon del banco pasará a ser el nuevo Activo?\n(Costo de retirada: "
                + activo.getCostoRetirada() + " energía)",
                "Retirar Pokémon Activo", pokemonDelBanco(actual), p -> "");
        if (nuevoActivo == null) {
            return;
        }
        Resultado r = juego.retirarActivo(juego.posicionDe(nuevoActivo));
        if (!r.isExito()) {
            avisar(r.getMensaje());
            return;
        }
        registrar(r.getMensaje());
        actualizarTablero();
    }

    private void accionEvolucionar() {
        Resultado v = juego.verificarEvolucion(cartaSeleccionada);
        if (!v.isExito()) {
            avisar(v.getMensaje());
            return;
        }
        List<Pokemon> objetivos = juego.objetivosDeEvolucion(cartaSeleccionada);
        Pokemon base = objetivos.get(0);
        if (objetivos.size() > 1) {
            base = elegirPokemon(juego.getJugadorActual(),
                    "¿Cuál " + base.getNombreCarta() + " deseas evolucionar a "
                    + cartaSeleccionada.getNombreCarta() + "?",
                    "Elegir Pokémon a Evolucionar", objetivos,
                    p -> " (PS: " + p.getPs() + ")");
            if (base == null) {
                return;
            }
        }
        Resultado r = juego.evolucionar(cartaSeleccionada, base);
        if (!r.isExito()) {
            avisar(r.getMensaje());
            return;
        }
        registrar(r.getMensaje());
        actualizarTablero();
    }

    private void accionJugarEntrenador() {
        Resultado v = juego.verificarEntrenador(cartaSeleccionada);
        if (!v.isExito()) {
            avisar(v.getMensaje());
            return;
        }
        Pokemon objetivo = null;
        if (juego.requiereObjetivo(cartaSeleccionada)) {
            String aviso = juego.getAvisoObjetivo(cartaSeleccionada);
            String mensaje = aviso.isEmpty()
                    ? "Elige el Pokémon objetivo para " + cartaSeleccionada.getNombreCarta() + ":"
                    : aviso;
            objetivo = elegirPokemon(juego.getJugadorActual(), mensaje, "Seleccionar Objetivo",
                    juego.pokemonEnJuego(), p -> " (PS: " + p.getPs() + ")");
            if (objetivo == null) {
                return;
            }
        }
        Resultado r = juego.jugarEntrenador(cartaSeleccionada, objetivo);
        if (!r.isExito()) {
            avisar(r.getMensaje());
            return;
        }
        registrar(r.getMensaje());
        actualizarTablero();
    }

    private void accionAtacar() {
        Resultado v = juego.verificarAtaque();
        if (!v.isExito()) {
            avisar(v.getMensaje());
            return;
        }
        List<Ataque> disponibles = juego.ataquesDisponibles();
        int indiceAtaque = 0;
        if (disponibles.size() > 1) {
            String[] opciones = new String[disponibles.size()];
            for (int i = 0; i < opciones.length; i++) {
                opciones[i] = (i + 1) + ". " + disponibles.get(i).getNombre()
                        + " (Costo: " + disponibles.get(i).getCosto() + ")";
            }
            int eleccion = JOptionPane.showOptionDialog(this,
                    "¿Qué ataque deseas usar con " + juego.getJugadorActual().getPokemonActivo().getNombreCarta() + "?",
                    "Elegir Ataque", JOptionPane.DEFAULT_OPTION, JOptionPane.QUESTION_MESSAGE,
                    null, opciones, opciones[0]);
            if (eleccion == JOptionPane.CLOSED_OPTION) {
                return;
            }
            indiceAtaque = eleccion;
        }

        Resultado r = juego.atacar(indiceAtaque);
        if (!r.isExito()) {
            avisar(r.getMensaje());
            return;
        }
        registrar(r.getMensaje());
        actualizarTablero();

        if (juego.isTerminada()) {
            mostrarFinDePartida();
            return;
        }
        if (juego.rivalDebeReemplazarActivo()) {
            Jugador rival = juego.getJugadorRival();
            List<Pokemon> banco = pokemonDelBanco(rival);
            Pokemon nuevoActivo = elegirPokemon(rival,
                    rival.getNombre() + ", elige tu nuevo Pokémon Activo del banco:",
                    "Reemplazar Pokémon Activo", banco, p -> "");
            if (nuevoActivo == null) {
                nuevoActivo = banco.get(0); // si cierra el diálogo, pasa el primero del banco
            }
            Resultado reemplazo = juego.reemplazarActivoRival(Juego.posicionEn(rival, nuevoActivo));
            registrar(reemplazo.getMensaje());
            actualizarTablero();
        }
    }

    private void accionPasarTurno() {
        Resultado r = juego.pasarTurno();
        if (!r.isExito()) {
            avisar(r.getMensaje());
            return;
        }
        if (juego.isTerminada()) {
            registrar(r.getMensaje());
            mostrarFinDePartida();
            return;
        }

        // Pantalla de transición: se oculta la mano para que el otro jugador no la vea
        cartaSeleccionada = null;
        panelCartasMano.removeAll();
        panelCartasMano.revalidate();
        panelCartasMano.repaint();
        Object[] continuar = {"Continuar"};
        JOptionPane.showOptionDialog(this,
                "Turno de " + juego.getJugadorActual().getNombre() + "\nPresiona Continuar cuando estés listo.",
                "Cambio de turno", JOptionPane.DEFAULT_OPTION, JOptionPane.INFORMATION_MESSAGE,
                null, continuar, continuar[0]);

        registrar(r.getMensaje());
        actualizarTablero();
    }

    private void mostrarFinDePartida() {
        Object[] opciones = {"Jugar otra partida", "Salir"};
        int eleccion = JOptionPane.showOptionDialog(this,
                juego.getMotivoFin(),
                "¡Victoria de " + juego.getGanador().getNombre() + "!",
                JOptionPane.DEFAULT_OPTION, JOptionPane.INFORMATION_MESSAGE,
                null, opciones, opciones[0]);
        dispose();
        if (eleccion == 0) {
            new VentanaInicioPokemon().setVisible(true);
        } else {
            System.exit(0);
        }
    }


@Override
public void setControlador(Controlador controlador) {
    this.controlador = controlador;
}

@Override
public void iniciar() {
    new VentanaInicioPokemon().setVisible(true);
}

@Override
public void comenzarPartida(Juego j) {
    txtRegistro.setText("");
    mostrarEstado(j);
    pack();
    setLocationRelativeTo(null);
    setVisible(true);
}

@Override
public void mostrarEstado(Juego j) {
    this.juego = j;
    actualizarTablero();
}

@Override
public void mostrarMensaje(String texto) {
    registrar(texto);
}

@Override
public void mostrarError(String texto) {
    avisar(texto);
}

@Override
public Carta elegirCartaDeMano(Jugador jugador) {
    return cartaSeleccionada;
}

@Override
public Pokemon elegirPokemon(Jugador dueno, String mensaje, List<Pokemon> candidatos) {
    return elegirPokemon(dueno, mensaje, "Elegir Pokémon", candidatos,
            p -> " (PS: " + p.getPs() + ", Energía: " + p.getEnergiaAcumulada() + ")");
}

@Override
public int elegirAtaque(Pokemon atacante, List<Ataque> ataques) {
    String[] opciones = new String[ataques.size()];
    for (int i = 0; i < opciones.length; i++) {
        opciones[i] = (i + 1) + ". " + ataques.get(i).getNombre()
                + " (Costo: " + ataques.get(i).getCosto() + ")";
    }
    return JOptionPane.showOptionDialog(this,
            "¿Qué ataque deseas usar con " + atacante.getNombreCarta() + "?",
            "Elegir Ataque", JOptionPane.DEFAULT_OPTION, JOptionPane.QUESTION_MESSAGE,
            null, opciones, opciones[0]);
}

@Override
public void mostrarCambioTurno(Jugador siguiente) {
    cartaSeleccionada = null;
    panelCartasMano.removeAll();
    panelCartasMano.revalidate();
    panelCartasMano.repaint();
    Object[] continuar = {"Continuar"};
    JOptionPane.showOptionDialog(this,
            "Turno de " + siguiente.getNombre() + "\nPresiona Continuar cuando estés listo.",
            "Cambio de turno", JOptionPane.DEFAULT_OPTION, JOptionPane.INFORMATION_MESSAGE,
            null, continuar, continuar[0]);
}

@Override
public void anunciarGanador(Jugador ganador, String motivo) {
    Object[] opciones = {"Jugar otra partida", "Salir"};
    int eleccion = JOptionPane.showOptionDialog(this, motivo,
            "¡Victoria de " + ganador.getNombre() + "!",
            JOptionPane.DEFAULT_OPTION, JOptionPane.INFORMATION_MESSAGE,
            null, opciones, opciones[0]);
    setVisible(false);
    if (eleccion == 0) {
        controlador.iniciar();
    } else {
        System.exit(0);
    }
}
}
