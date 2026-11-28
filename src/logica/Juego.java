package logica;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import logica.CartasEntrenador.CartaEntrenador;
import logica.pokemones.Pokemon;
import logica.pokemones.Evo.PokemonEvo;

/**
 * Reglas y estado de una partida entre dos jugadores.
 *
 * Esta clase es el modelo del juego: valida y ejecuta cada acción del turno
 * (energía, banco, retirada, evolución, entrenadores, ataque y cambio de turno)
 * y devuelve un {@link Resultado}. No lee datos del usuario ni usa ninguna
 * clase de interfaz gráfica: la vista solo pregunta, muestra y llama a estos métodos.
 */
public class Juego {

    public static final int PUNTOS_VICTORIA = 3;
    /** Posición que devuelve {@link #posicionDe(Pokemon)} para el Pokémon activo. */
    public static final int ACTIVO = -1;
    /** Posición que devuelve {@link #posicionDe(Pokemon)} si el Pokémon no está en juego. */
    public static final int NO_EN_JUEGO = -2;

    private Jugador jugadorActual;
    private Jugador jugadorRival;
    private int turnoNumero = 1;
    private boolean soporteUsadoEsteTurno = false;
    private boolean yaAtacoEsteTurno = false;
    private boolean terminada = false;
    private Jugador ganador = null;
    private String motivoFin = "";

    public Juego(Jugador jugador1, Jugador jugador2) {
        this.jugadorActual = jugador1;
        this.jugadorRival = jugador2;
        if (jugadorActual.getEnergy() < 1) {
            jugadorActual.setEnergy(1);
        }
    }

    // ------------------------------------------------------------------
    // Estado de la partida
    // ------------------------------------------------------------------

    public Jugador getJugadorActual() {
        return jugadorActual;
    }

    public Jugador getJugadorRival() {
        return jugadorRival;
    }

    public int getTurnoNumero() {
        return turnoNumero;
    }

    public boolean isTerminada() {
        return terminada;
    }

    public Jugador getGanador() {
        return ganador;
    }

    public String getMotivoFin() {
        return motivoFin;
    }

    // ------------------------------------------------------------------
    // Consultas sobre el campo del jugador actual
    // ------------------------------------------------------------------

    /** Pokémon en juego del jugador actual: primero el activo y luego el banco. */
    public List<Pokemon> pokemonEnJuego() {
        return pokemonEnJuego(jugadorActual);
    }

    public static List<Pokemon> pokemonEnJuego(Jugador jugador) {
        List<Pokemon> lista = new ArrayList<>();
        if (jugador.getPokemonActivo() != null) {
            lista.add(jugador.getPokemonActivo());
        }
        for (Pokemon p : jugador.getBanco()) {
            if (p != null) {
                lista.add(p);
            }
        }
        return lista;
    }

    /** Devuelve ACTIVO, el índice del banco (0 o 1) o NO_EN_JUEGO, según el campo del jugador actual. */
    public int posicionDe(Pokemon pokemon) {
        return posicionEn(jugadorActual, pokemon);
    }

    /** Posición de un Pokémon en el campo de un jugador: ACTIVO, índice del banco o NO_EN_JUEGO. */
    public static int posicionEn(Jugador jugador, Pokemon pokemon) {
        if (pokemon == null) {
            return NO_EN_JUEGO;
        }
        if (pokemon == jugador.getPokemonActivo()) {
            return ACTIVO;
        }
        for (int i = 0; i < jugador.getBanco().length; i++) {
            if (jugador.getBanco()[i] == pokemon) {
                return i;
            }
        }
        return NO_EN_JUEGO;
    }

    private static boolean hayBanco(Jugador jugador) {
        for (Pokemon p : jugador.getBanco()) {
            if (p != null) {
                return true;
            }
        }
        return false;
    }

    // ------------------------------------------------------------------
    // Adjuntar energía
    // ------------------------------------------------------------------

    public Resultado verificarAdjuntarEnergia() {
        if (jugadorActual.getEnergy() < 1) {
            return Resultado.error("Ya usaste tu energía de este turno.");
        }
        if (pokemonEnJuego().isEmpty()) {
            return Resultado.error("No tienes Pokémon en el campo para adjuntar energía.");
        }
        return Resultado.ok("");
    }

    public Resultado adjuntarEnergia(Pokemon destino) {
        Resultado v = verificarAdjuntarEnergia();
        if (!v.isExito()) {
            return v;
        }
        if (posicionDe(destino) == NO_EN_JUEGO) {
            return Resultado.error("Ese Pokémon no está en tu campo.");
        }
        destino.setEnergiaAcumulada(destino.getEnergiaAcumulada() + 1);
        jugadorActual.setEnergy(jugadorActual.getEnergy() - 1);
        return Resultado.ok(jugadorActual.getNombre() + " adjuntó 1 energía a " + destino.getNombreCarta() + ".");
    }

    // ------------------------------------------------------------------
    // Poner Pokémon en el campo (activo o banco)
    // ------------------------------------------------------------------

    public Resultado ponerEnBanco(Carta carta) {
        if (carta == null) {
            return Resultado.error("Primero selecciona una carta de tu mano.");
        }
        if (!(carta instanceof Pokemon) || (carta instanceof PokemonEvo)) {
            return Resultado.error("Solo puedes bajar Pokémon básicos al campo.");
        }
        if (!jugadorActual.getMano().contains(carta)) {
            return Resultado.error("Esa carta no está en tu mano.");
        }
        Pokemon pokemon = (Pokemon) carta;

        if (jugadorActual.getPokemonActivo() == null) {
            jugadorActual.setPokemonActivo(pokemon);
            jugadorActual.getMano().remove(carta);
            pokemon.setEvolucionBloqueada(true); // entró en juego este turno
            return Resultado.ok(jugadorActual.getNombre() + " colocó a " + pokemon.getNombreCarta() + " como Activo.");
        }

        for (int i = 0; i < jugadorActual.getBanco().length; i++) {
            if (jugadorActual.getBanco()[i] == null) {
                jugadorActual.setBanco(pokemon, i);
                jugadorActual.getMano().remove(carta);
                pokemon.setEvolucionBloqueada(true); // entró en juego este turno
                return Resultado.ok(jugadorActual.getNombre() + " puso a " + pokemon.getNombreCarta()
                        + " en Banco " + (i + 1) + ".");
            }
        }
        return Resultado.error("Tu banco ya está lleno (máximo 2 Pokémon).");
    }

    // ------------------------------------------------------------------
    // Retirar al Pokémon activo
    // ------------------------------------------------------------------

    /** Comprueba (sin modificar nada) si se puede retirar al Pokémon activo. */
    public Resultado verificarRetirada() {
        Pokemon activo = jugadorActual.getPokemonActivo();
        if (activo == null) {
            return Resultado.error("No tienes un Pokémon Activo para retirar.");
        }
        if (!hayBanco(jugadorActual)) {
            return Resultado.error("No tienes Pokémon en el banco para reemplazar al Activo.");
        }
        int costo = activo.getCostoRetirada();
        if (activo.getEnergiaAcumulada() < costo) {
            return Resultado.error("Energía insuficiente para retirar a " + activo.getNombreCarta()
                    + " (requiere " + costo + " de energía).");
        }
        return Resultado.ok("");
    }

    /** Retira al activo y pone en su lugar al Pokémon del banco indicado (0 o 1). */
    public Resultado retirarActivo(int posicionBanco) {
        Resultado v = verificarRetirada();
        if (!v.isExito()) {
            return v;
        }
        if (posicionBanco < 0 || posicionBanco >= jugadorActual.getBanco().length
                || jugadorActual.getBanco()[posicionBanco] == null) {
            return Resultado.error("Ese lugar del banco está vacío.");
        }
        Pokemon activo = jugadorActual.getPokemonActivo();
        if (!activo.PuedeRetirada()) { // descuenta la energía del costo de retirada
            return Resultado.error("No tienes energía suficiente para retirar a " + activo.getNombreCarta() + ".");
        }
        Pokemon nuevoActivo = activo.retirar(jugadorActual, posicionBanco + 1, activo);
        jugadorActual.setPokemonActivo(nuevoActivo);
        return Resultado.ok(jugadorActual.getNombre() + " retiró a " + activo.getNombreCarta()
                + " y envió a " + nuevoActivo.getNombreCarta() + " como Activo.");
    }

    // ------------------------------------------------------------------
    // Evolución
    // ------------------------------------------------------------------

    /** Pokémon en juego del jugador actual sobre los que se puede colocar la carta de evolución. */
    public List<Pokemon> objetivosDeEvolucion(Carta carta) {
        List<Pokemon> objetivos = new ArrayList<>();
        if (carta instanceof PokemonEvo) {
            PokemonEvo evo = (PokemonEvo) carta;
            for (Pokemon p : pokemonEnJuego()) {
                if (evo.puedeEvolucionarSobre(p)) {
                    objetivos.add(p);
                }
            }
        }
        return objetivos;
    }

    /** Comprueba (sin modificar nada) si se puede intentar evolucionar con esa carta. */
    public Resultado verificarEvolucion(Carta carta) {
        if (carta == null) {
            return Resultado.error("Primero selecciona una carta de Evolución de tu mano.");
        }
        if (!(carta instanceof PokemonEvo)) {
            return Resultado.error("La carta seleccionada no es una Evolución.");
        }
        if (turnoNumero <= 2) {
            return Resultado.error("No puedes evolucionar en tu primer turno.");
        }
        PokemonEvo evo = (PokemonEvo) carta;
        if (objetivosDeEvolucion(carta).isEmpty()) {
            return Resultado.error("No tienes a " + evo.getEvolucionaDe() + " en el campo para evolucionarlo a "
                    + evo.getNombreCarta() + ".");
        }
        return Resultado.ok("");
    }

    public Resultado evolucionar(Carta carta, Pokemon objetivo) {
        Resultado v = verificarEvolucion(carta);
        if (!v.isExito()) {
            return v;
        }
        if (!jugadorActual.getMano().contains(carta)) {
            return Resultado.error("Esa carta no está en tu mano.");
        }
        PokemonEvo evo = (PokemonEvo) carta;
        int posicion = posicionDe(objetivo);
        if (posicion == NO_EN_JUEGO) {
            return Resultado.error("Ese Pokémon no está en tu campo.");
        }
        if (!evo.puedeEvolucionarSobre(objetivo)) {
            return Resultado.error(evo.getNombreCarta() + " no puede evolucionar a partir de "
                    + objetivo.getNombreCarta() + ".");
        }
        if (objetivo.isEvolucionBloqueada()) {
            return Resultado.error(objetivo.getNombreCarta() + " no puede evolucionar en este turno "
                    + "(entró en juego o ya evolucionó este turno).");
        }

        evo.heredarEstadoDe(objetivo); // conserva energía y daño; PS = PS de la evolución - daño
        if (posicion == ACTIVO) {
            jugadorActual.setPokemonActivo(evo);
        } else {
            jugadorActual.setBanco(evo, posicion);
        }
        jugadorActual.getMano().remove(carta);
        return Resultado.ok(jugadorActual.getNombre() + " evolucionó a " + objetivo.getNombreCarta()
                + " en " + evo.getNombreCarta() + ".");
    }

    // ------------------------------------------------------------------
    // Cartas de entrenador
    // ------------------------------------------------------------------

    public boolean requiereObjetivo(Carta carta) {
        return carta instanceof CartaEntrenador && ((CartaEntrenador) carta).requiereObjetivo();
    }

    public String getAvisoObjetivo(Carta carta) {
        return carta instanceof CartaEntrenador ? ((CartaEntrenador) carta).getAvisoObjetivo() : "";
    }

    /** Comprueba (sin modificar nada) si se puede jugar esa carta de entrenador. */
    public Resultado verificarEntrenador(Carta carta) {
        if (carta == null) {
            return Resultado.error("Primero selecciona una carta de Entrenador de tu mano.");
        }
        if (!(carta instanceof CartaEntrenador)) {
            return Resultado.error("La carta seleccionada no es una carta de Entrenador.");
        }
        CartaEntrenador entrenador = (CartaEntrenador) carta;
        if (entrenador.isSupport() && soporteUsadoEsteTurno) {
            return Resultado.error("Ya jugaste una carta de Partidario en este turno.");
        }
        if (entrenador.requiereObjetivo() && pokemonEnJuego().isEmpty()) {
            return Resultado.error("No tienes Pokémon en juego para aplicar esta carta.");
        }
        return Resultado.ok("");
    }

    public Resultado jugarEntrenador(Carta carta, Pokemon objetivo) {
        Resultado v = verificarEntrenador(carta);
        if (!v.isExito()) {
            return v;
        }
        if (!jugadorActual.getMano().contains(carta)) {
            return Resultado.error("Esa carta no está en tu mano.");
        }
        CartaEntrenador entrenador = (CartaEntrenador) carta;
        if (entrenador.requiereObjetivo() && posicionDe(objetivo) == NO_EN_JUEGO) {
            return Resultado.error("Debes elegir un Pokémon de tu campo como objetivo.");
        }
        if (!entrenador.ActivarCarta(jugadorActual, objetivo)) {
            return Resultado.error("No se pudo activar la carta en este momento.");
        }
        if (entrenador.isSupport()) {
            soporteUsadoEsteTurno = true;
        }
        jugadorActual.getMano().remove(carta);
        return Resultado.ok(jugadorActual.getNombre() + " jugó " + entrenador.getNombreCarta()
                + (objetivo != null ? " en " + objetivo.getNombreCarta() : "") + ".");
    }

    // ------------------------------------------------------------------
    // Ataque
    // ------------------------------------------------------------------

    /** Comprueba (sin modificar nada) si el Pokémon activo puede atacar. */
    public Resultado verificarAtaque() {
        if (terminada) {
            return Resultado.error("La partida ya terminó.");
        }
        Pokemon atacante = jugadorActual.getPokemonActivo();
        Pokemon defensor = jugadorRival.getPokemonActivo();
        if (atacante == null) {
            return Resultado.error("No tienes un Pokémon Activo para atacar.");
        }
        if (defensor == null) {
            return Resultado.error("El rival no tiene un Pokémon Activo.");
        }
        if (yaAtacoEsteTurno) {
            return Resultado.error("Ya atacaste en este turno. Pasa el turno.");
        }
        Ataque primero = atacante.getAtaques().get(0);
        if (atacante.getEnergiaAcumulada() < primero.getCosto()) {
            return Resultado.error("No tienes suficiente energía para atacar (necesitas " + primero.getCosto() + ").");
        }
        return Resultado.ok("");
    }

    /** Ataques que el Pokémon activo puede usar ahora (el segundo solo si es EX y alcanza la energía). */
    public List<Ataque> ataquesDisponibles() {
        List<Ataque> disponibles = new ArrayList<>();
        Pokemon atacante = jugadorActual.getPokemonActivo();
        if (atacante == null) {
            return disponibles;
        }
        ArrayList<Ataque> ataques = atacante.getAtaques();
        if (!ataques.isEmpty() && ataques.get(0).getCosto() <= atacante.getEnergiaAcumulada()) {
            disponibles.add(ataques.get(0));
            if (atacante.isEX() && ataques.size() > 1 && ataques.get(1).getCosto() <= atacante.getEnergiaAcumulada()) {
                disponibles.add(ataques.get(1));
            }
        }
        return disponibles;
    }

    public Resultado atacar(int indiceAtaque) {
        Resultado v = verificarAtaque();
        if (!v.isExito()) {
            return v;
        }
        if (indiceAtaque < 0 || indiceAtaque >= ataquesDisponibles().size()) {
            return Resultado.error("Ese ataque no está disponible.");
        }
        Pokemon atacante = jugadorActual.getPokemonActivo();
        Pokemon defensor = jugadorRival.getPokemonActivo();
        Ataque ataque = atacante.getAtaques().get(indiceAtaque);

        atacante.atacar(indiceAtaque, defensor);
        yaAtacoEsteTurno = true;

        StringBuilder log = new StringBuilder();
        log.append(atacante.getNombreCarta()).append(" usó ").append(ataque.getNombre())
                .append(" contra ").append(defensor.getNombreCarta()).append(".");

        if (defensor.getPs() <= 0) {
            log.append("\n¡").append(defensor.getNombreCarta()).append(" ha sido derrotado!");
            if (defensor.isEX()) {
                jugadorActual.setPuntos(jugadorActual.getPuntos() + 2);
                log.append("\n").append(jugadorActual.getNombre()).append(" gana 2 puntos por derrotar a un Pokémon EX.");
            } else {
                jugadorActual.setPuntos(jugadorActual.getPuntos() + 1);
                log.append("\n").append(jugadorActual.getNombre()).append(" gana 1 punto.");
            }
            jugadorRival.setPokemonActivo(null);

            if (jugadorActual.getPuntos() >= PUNTOS_VICTORIA) {
                terminar(jugadorActual, "¡" + jugadorActual.getNombre() + " gana el juego con "
                        + jugadorActual.getPuntos() + " puntos!");
            } else if (!hayBanco(jugadorRival)) {
                terminar(jugadorActual, jugadorRival.getNombre() + " se quedó sin Pokémon en juego.\n¡"
                        + jugadorActual.getNombre() + " gana la partida!");
            }
        }
        return Resultado.ok(log.toString());
    }

    /** True si el rival perdió a su activo y debe elegir uno nuevo de su banco. */
    public boolean rivalDebeReemplazarActivo() {
        return !terminada && jugadorRival.getPokemonActivo() == null && hayBanco(jugadorRival);
    }

    /** El rival (que perdió a su activo) sube al Pokémon del banco indicado (0 o 1). */
    public Resultado reemplazarActivoRival(int posicionBanco) {
        if (!rivalDebeReemplazarActivo()) {
            return Resultado.error("El rival no necesita reemplazar a su Pokémon Activo.");
        }
        if (posicionBanco < 0 || posicionBanco >= jugadorRival.getBanco().length
                || jugadorRival.getBanco()[posicionBanco] == null) {
            return Resultado.error("Ese lugar del banco está vacío.");
        }
        Pokemon nuevoActivo = jugadorRival.getBanco()[posicionBanco];
        jugadorRival.setBanco(null, posicionBanco);
        jugadorRival.setPokemonActivo(nuevoActivo);
        return Resultado.ok(nuevoActivo.getNombreCarta() + " pasa a ser el Activo de " + jugadorRival.getNombre() + ".");
    }

    // ------------------------------------------------------------------
    // Cambio de turno
    // ------------------------------------------------------------------

    public Resultado pasarTurno() {
        if (terminada) {
            return Resultado.error("La partida ya terminó.");
        }
        if (jugadorActual.getPokemonActivo() == null) {
            return Resultado.error("Debes colocar un Pokémon Activo antes de pasar el turno.");
        }

        soporteUsadoEsteTurno = false;
        yaAtacoEsteTurno = false;
        resetearTurbo(jugadorActual);

        Jugador temp = jugadorActual;
        jugadorActual = jugadorRival;
        jugadorRival = temp;
        turnoNumero++;

        StringBuilder log = new StringBuilder();
        log.append("----------------------------------\n");
        log.append("Turno ").append(turnoNumero).append(": juega ").append(jugadorActual.getNombre());

        if (turnoNumero >= 3) {
            if (!jugadorActual.getMazo().isEmpty()) {
                Carta robada = jugadorActual.getMazo().remove(0);
                jugadorActual.getMano().add(robada);
                log.append("\n").append(jugadorActual.getNombre()).append(" robó: ").append(robada.getNombreCarta());
            } else {
                terminar(jugadorRival, jugadorActual.getNombre() + " se quedó sin cartas en el mazo.\n¡"
                        + jugadorRival.getNombre() + " gana la partida!");
                return Resultado.ok(log.toString());
            }
        }

        if (jugadorActual.getEnergy() < 1) {
            jugadorActual.setEnergy(1);
        }
        return Resultado.ok(log.toString());
    }

    private void terminar(Jugador vencedor, String motivo) {
        terminada = true;
        ganador = vencedor;
        motivoFin = motivo;
    }

    private static void resetearTurbo(Jugador jugador) {
        if (jugador.getPokemonActivo() != null) {
            jugador.getPokemonActivo().setTurboVelocidadUsada(false);
            jugador.getPokemonActivo().setEvolucionBloqueada(false);
        }
        for (Pokemon p : jugador.getBanco()) {
            if (p != null) {
                p.setTurboVelocidadUsada(false);
                p.setEvolucionBloqueada(false);
            }
        }
    }

    // ------------------------------------------------------------------
    // Creación de jugadores y mano inicial
    // ------------------------------------------------------------------

    public static int valorRandom(ArrayList<Carta> mazo) {
        Random rand = new Random();
        int num = rand.nextInt(mazo.size());
        return num;
    }

    public static Jugador crearJugador(String nombreMazo, String nombre) {
        ArrayList<Carta> mazo;
        TipoElementos tipoEnergia;
        switch (nombreMazo) {
            case "Mazo Agua":
                mazo = CreadorMazosPDefecto.mazoAgua();
                tipoEnergia = TipoElementos.AGUA;
                break;
            case "Mazo Fuego":
                mazo = CreadorMazosPDefecto.mazoFuego();
                tipoEnergia = TipoElementos.FUEGO;
                break;
            case "Mazo Rayo":
                mazo = CreadorMazosPDefecto.mazoRayo();
                tipoEnergia = TipoElementos.ELECTRICO;
                break;
            default:
                throw new IllegalArgumentException("Mazo desconocido: " + nombreMazo);
        }
        ArrayList<Carta> mano = CrearManoInicial(mazo);
        Jugador jugador = new Jugador(nombre, 0, mazo, mano, 0);
        jugador.setTipoEnergia(tipoEnergia);
        return jugador;
    }

    /** Crea la mano inicial de 5 cartas con al menos un Pokémon básico (mulligan si no). */
    public static ArrayList<Carta> CrearManoInicial(ArrayList<Carta> mazo) {
        ArrayList<Carta> mano;
        do {
            mano = new ArrayList<>();
            for (int i = 0; i < 5; i++) {
                int num = valorRandom(mazo);
                Carta c = mazo.get(num);
                mano.add(c);
                mazo.remove(num);
            }
            if (!tienePokemon(mano)) {
                mazo.addAll(mano); // mulligan: la mano vuelve al mazo
            }
        } while (!tienePokemon(mano));
        return mano;
    }

    private static boolean tienePokemon(ArrayList<Carta> mano) {
        for (Carta c : mano) {
            if (c.getTipoCarta() == TipoCarta.POKEMON && !(c instanceof PokemonEvo)) {
                return true;
            }
        }
        return false;
    }
}
