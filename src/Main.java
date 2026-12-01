import controlador.Controlador;
import java.util.Scanner;
import vista.VistaConsola;
import vista.VistaGUI;
import vista.VistaJuego;

public class Main {
    private static final Scanner sc = new Scanner(System.in);

    public static void main(String[] args) {
        int opcion = 0;
        while (opcion == 0) {
            System.out.println("Selecciona modo de vista: [1] Interfaz Gráfica  [2] Consola");
            try {
                int n = Integer.parseInt(sc.nextLine());
                opcion = (n == 1 || n == 2) ? n : 0;
            } catch (NumberFormatException e) {
                opcion = 0;
            }
        }

        VistaJuego vista = (opcion == 2) ? new VistaConsola() : new VistaGUI();
        new Controlador(vista).iniciar();
    }
}