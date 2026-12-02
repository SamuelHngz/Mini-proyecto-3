import controlador.Controlador;
import java.util.Scanner;
import javax.swing.SwingUtilities;
import vista.VistaConsola;
import vista.VistaGUI;
import vista.VistaJuego;

public class Main {
    public static void main(String[] args) {
<<<<<<< Updated upstream
        System.out.println("Selecciona modo de vista: [1] Interfaz Gráfica  [2] Consola");
        String opcion = new Scanner(System.in).nextLine();
=======
        int opcion = 0;
        while (opcion == 0) {
            System.out.println("Selecciona modo de vista: [1] Interfaz Gráfica  [2] Consola");
            String entrada = sc.nextLine();
            if (entrada.equals("1")) {
                opcion = 1;
            } else if (entrada.equals("2")) {
                opcion = 2;
            }
        }
>>>>>>> Stashed changes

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