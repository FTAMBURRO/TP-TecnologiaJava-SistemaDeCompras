package servidor;

import comunicacion.ComunicadorSocket;
import servicios.ServiceLocator;
import contenedores.UsuariosContainer;

import java.io.IOException;
import java.net.ServerSocket;
import java.net.Socket;

/**
 * Servidor - Gestiona el ServerSocket y acepta conexiones de clientes
 * Cada cliente se ejecuta en un hilo separado (Session)
 */
public class Servidor {
    
    private int puerto;
    private ServiceLocator serviceLocator;
    private UsuariosContainer usuariosContainer;
    private ServerSocket serverSocket;
    private boolean ejecutando;
    private int contadorSesiones;
    
    public Servidor(int puerto, ServiceLocator serviceLocator, UsuariosContainer usuariosContainer) {
        this.puerto = puerto;
        this.serviceLocator = serviceLocator;
        this.usuariosContainer = usuariosContainer;
        this.ejecutando = false;
        this.contadorSesiones = 0;
    }
    
    /**
     * Inicia el servidor y comienza a escuchar conexiones
     */
    public void start() {
        try {
            serverSocket = new ServerSocket(puerto);
            ejecutando = true;
            
            System.out.println("===========================================");
            System.out.println("    SERVIDOR INICIADO");
            System.out.println("===========================================");
            System.out.println("Puerto: " + puerto);
            System.out.println("Esperando conexiones de clientes...");
            System.out.println("Presiona Ctrl+C para detener el servidor");
            System.out.println("===========================================\n");
            
            // Loop principal - acepta conexiones
            while (ejecutando) {
                try {
                    // Bloquea hasta que llegue una conexión
                    Socket clienteSocket = serverSocket.accept();
                    contadorSesiones++;
                    
                    System.out.println("[" + contadorSesiones + "] Nueva conexión desde: " + 
                                     clienteSocket.getInetAddress().getHostAddress() + 
                                     ":" + clienteSocket.getPort());
                    
                    // Crear comunicador para este cliente
                    ComunicadorSocket comunicador = new ComunicadorSocket(clienteSocket);
                    
                    // Crear sesión
                    Session session = new Session(comunicador, serviceLocator, usuariosContainer);
                    
                    // Ejecutar sesión en un nuevo hilo
                    Thread hiloSesion = new Thread(session, "Session-" + contadorSesiones);
                    hiloSesion.start();
                    
                } catch (IOException e) {
                    if (ejecutando) {
                        System.err.println("Error al aceptar conexión: " + e.getMessage());
                    }
                }
            }
            
        } catch (IOException e) {
            System.err.println("Error al iniciar servidor: " + e.getMessage());
            e.printStackTrace();
        } finally {
            stop();
        }
    }
    
    /**
     * Detiene el servidor
     */
    public void stop() {
        ejecutando = false;
        
        try {
            if (serverSocket != null && !serverSocket.isClosed()) {
                serverSocket.close();
                System.out.println("\nServidor detenido.");
            }
        } catch (IOException e) {
            System.err.println("Error al detener servidor: " + e.getMessage());
        }
    }
    
    /**
     * Verifica si el servidor está ejecutándose
     */
    public boolean isEjecutando() {
        return ejecutando;
    }
    
    /**
     * Obtiene el puerto en el que está escuchando
     */
    public int getPuerto() {
        return puerto;
    }
    
    /**
     * Obtiene la cantidad de sesiones que se han creado
     */
    public int getContadorSesiones() {
        return contadorSesiones;
    }
}