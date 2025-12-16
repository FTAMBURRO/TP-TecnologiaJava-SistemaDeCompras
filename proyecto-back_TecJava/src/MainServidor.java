import servidor.Servidor;
import servidor.ServerBuilder;

/* Main del Servidor * Punto de entrada para iniciar el servidor  */
public class MainServidor {

    public static void main(String[] args) {
        // Puerto por defecto
        int puerto = 8080;
        
        // Si se pasa un argumento, usarlo como puerto
        if (args.length > 0) {
            try {
                puerto = Integer.parseInt(args[0]);
            } catch (NumberFormatException e) {
                System.err.println("Puerto inválido. Usando puerto por defecto: 8080");
            }
        }
        
        System.out.println("\n╔════════════════════════════════════════╗");
        System.out.println("║   SISTEMA DE GESTIÓN - SERVIDOR        ║");
        System.out.println("╚════════════════════════════════════════╝\n");
        
        // Construir y configurar servidor
        Servidor servidor = new ServerBuilder()
                .setPuerto(puerto)
                .conDatosPrueba(true) // Cargar datos de prueba
                .build();
        
        // Agregar hook para detener el servidor con Ctrl+C
        Runtime.getRuntime().addShutdownHook(new Thread(() -> {
            System.out.println("\n\nDeteniendo servidor...");
            servidor.stop();
        }));
        
        // Iniciar servidor (este método bloquea)
        servidor.start();
    }
}