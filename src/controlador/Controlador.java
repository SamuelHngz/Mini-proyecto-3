package controlador;

import java.util.List;
import modelo.CreadorMazosPDefecto;
import modelo.pokemones.Pokemon;
import modelo.Juego;
import modelo.Jugador;
import modelo.Resultado;
import vista.VistaJuego;
public class Controlador {

    private final VistaJuego vista;
    private Juego juego;

    public Controlador(VistaJuego vista) {
        this.vista = vista;
        vista.setControlador(this);
    }

    public void iniciar() {
        vista.iniciar();
    }

    public List<String> getMazosDisponibles() {
        return List.of("Mazo Agua", "Mazo Fuego", "Mazo Rayo");
    }

    public String describirMazos() {
        return CreadorMazosPDefecto.describirTodos();
    }

    public boolean iniciarPartida(String nombre1, String mazo1, String nombre2, String mazo2) {
        if (nombre1 == null || nombre1.isEmpty() || nombre2 == null || nombre2.isEmpty()) {
            vista.mostrarError("Los dos entrenadores necesitan un nombre.");
            return false;
        }
        juego = new Juego(
            Juego.crearJugador(mazo1, nombre1),
            Juego.crearJugador(mazo2, nombre2)
        );
        vista.comenzarPartida(juego);
        return true;
    }

    public void procesarAccion(Accion accion) {
        Resultado r = switch (accion) {
            case ADJUNTAR_ENERGIA -> ejecutarAdjuntarEnergia();
            case PASAR_TURNO -> juego.pasarTurno();
            default -> Resultado.error("Acción aún no migrada");
        };
        if (r == null) {
            return;
        }
        if (accion == Accion.PASAR_TURNO && r.isExito() && !juego.isTerminada()) {
            vista.mostrarCambioTurno(juego.getJugadorActual());
        }
        notificar(r);
    }

    private Resultado ejecutarAdjuntarEnergia() {
        Resultado v = juego.verificarAdjuntarEnergia();
        if (!v.isExito()) {
            return v;
        }
        Jugador actual = juego.getJugadorActual();
        Pokemon elegido = vista.elegirPokemon(
                actual,
                "¿A qué Pokémon deseas adjuntar energía (" + actual.getTipoEnergia() + ")?",
                juego.pokemonEnJuego()
        );
        if (elegido == null) {
            return null; 
        }
        return juego.adjuntarEnergia(elegido);
    }
    private void notificar(Resultado r) {
        if (!r.isExito()) {
            vista.mostrarError(r.getMensaje());
            return;
        }
        vista.mostrarMensaje(r.getMensaje());
        vista.mostrarEstado(juego);
        if (juego.isTerminada()) {
            vista.anunciarGanador(juego.getGanador(), juego.getMotivoFin());
        }
    }
}