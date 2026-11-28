package logica;

/**
 * Resultado de una acción del juego: indica si se pudo realizar y el mensaje
 * que la vista puede mostrar (motivo del rechazo o texto para el registro).
 * No depende de ninguna clase de interfaz gráfica.
 */
public class Resultado {

    private final boolean exito;
    private final String mensaje;

    private Resultado(boolean exito, String mensaje) {
        this.exito = exito;
        this.mensaje = mensaje;
    }

    public static Resultado ok(String mensaje) {
        return new Resultado(true, mensaje);
    }

    public static Resultado error(String mensaje) {
        return new Resultado(false, mensaje);
    }

    public boolean isExito() {
        return exito;
    }

    public String getMensaje() {
        return mensaje;
    }
}
