package controlador;

import java.util.List;
import modelo.CreadorMazosPDefecto;
import modelo.Juego;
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
        if (nombre1 == null || nombre1.trim().isEmpty() || nombre2 == null || nombre2.trim().isEmpty()) {
            vista.mostrarError("Los dos entrenadores necesitan un nombre.");
            return false;
        }
        juego = new Juego(Juego.crearJugador(mazo1, nombre1.trim()),
                          Juego.crearJugador(mazo2, nombre2.trim()));
        vista.comenzarPartida(juego);
        return true;
    }

    public void procesarAccion(Accion accion) {
        Resultado r = switch (accion) {
            default -> Resultado.error("Acción aún no migrada");
        };
        if (r == null) {
            return;
        }
        notificar(r);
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