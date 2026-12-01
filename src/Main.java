import controlador.Controlador;
import java.util.Scanner;
import javax.swing.SwingUtilities;
import vista.VistaConsola;
import vista.VistaGUI;
import vista.VistaJuego;

public class Main {
    public static void main(String[] args) {
        System.out.println("Selecciona modo de vista: [1] Interfaz Gráfica  [2] Consola");
        String opcion = new Scanner(System.in).nextLine();

        if ("2".equals(opcion)) {
            VistaJuego vista = new VistaConsola();
            new Controlador(vista).iniciar();
        } else {
            SwingUtilities.invokeLater(() -> {
                VistaJuego vista = new VistaGUI();
                new Controlador(vista).iniciar();
            });
        }
    }
}