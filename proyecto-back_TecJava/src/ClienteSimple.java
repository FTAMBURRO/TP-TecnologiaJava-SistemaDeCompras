import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.Socket;
import java.util.Scanner;

/**
 * Cliente Simple - Conecta al servidor y permite enviar comandos
 */
public class ClienteSimple {
    
    private String host;
    private int puerto;
    private Socket socket;
    private BufferedReader entrada;
    private PrintWriter salida;
    private Scanner scanner;
    
    public ClienteSimple(String host, int puerto) {
        this.host = host;
        this.puerto = puerto;
        this.scanner = new Scanner(System.in);
    }
    
    /**
     * Conecta al servidor
     */
    public boolean conectar() {
        try {
            System.out.println("Conectando a " + host + ":" + puerto + "...");
            socket = new Socket(host, puerto);
            
            entrada = new BufferedReader(new InputStreamReader(socket.getInputStream()));
            salida = new PrintWriter(socket.getOutputStream(), true);
            
            System.out.println("✓ Conectado exitosamente\n");
            return true;
            
        } catch (IOException e) {
            System.err.println("✗ Error al conectar: " + e.getMessage());
            return false;
        }
    }
    
    /**
     * Inicia el loop de comunicación
     */
    public void iniciar() {
        try {
            // Thread para recibir mensajes del servidor
            Thread recibirThread = new Thread(() -> {
                try {
                    String mensaje;
                    while ((mensaje = entrada.readLine()) != null) {
                        System.out.println(mensaje);
                    }
                } catch (IOException e) {
                    if (!socket.isClosed()) {
                        System.err.println("\n✗ Conexión perdida con el servidor");
                    }
                }
            });
            recibirThread.start();
            
            // Loop para enviar mensajes
            String linea;
            while (scanner.hasNextLine()) {
                linea = scanner.nextLine();
                
                if (linea.trim().isEmpty()) {
                    continue;
                }
                
                salida.println(linea);
                
                // Si el usuario escribe SALIR, esperar un momento y cerrar
                if (linea.trim().equalsIgnoreCase("SALIR")) {
                    Thread.sleep(1000);
                    break;
                }
            }
            
        } catch (Exception e) {
            System.err.println("Error en comunicación: " + e.getMessage());
        } finally {
            cerrar();
        }
    }
    
    /**
     * Cierra la conexión
     */
    public void cerrar() {
        try {
            if (entrada != null) entrada.close();
            if (salida != null) salida.close();
            if (socket != null && !socket.isClosed()) socket.close();
            if (scanner != null) scanner.close();
            System.out.println("\n✓ Conexión cerrada");
        } catch (IOException e) {
            System.err.println("Error al cerrar: " + e.getMessage());
        }
    }
    
    public static void main(String[] args) {
        String host = "localhost";
        int puerto = 8080;
        
        // Permitir pasar host y puerto como argumentos
        if (args.length > 0) {
            host = args[0];
        }
        if (args.length > 1) {
            try {
                puerto = Integer.parseInt(args[1]);
            } catch (NumberFormatException e) {
                System.err.println("Puerto inválido. Usando 8080");
            }
        }
        
        System.out.println("\n╔════════════════════════════════════════╗");
        System.out.println("║   SISTEMA DE GESTIÓN - CLIENTE         ║");
        System.out.println("╚════════════════════════════════════════╝\n");
        
        ClienteSimple cliente = new ClienteSimple(host, puerto);
        
        if (cliente.conectar()) {
            cliente.iniciar();
        }
    }
}