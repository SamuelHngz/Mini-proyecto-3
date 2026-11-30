
import controlador.Controlador;
import javax.swing.SwingUtilities;
import vista.VistaGUI;

public class Main {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new Controlador(new VistaGUI()).iniciar());
    }
}