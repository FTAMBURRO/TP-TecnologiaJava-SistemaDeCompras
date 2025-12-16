package comunicacion;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.Socket;

/* Comunicador usando Sockets
 * Maneja la comunicación por red con un cliente
 */
public class ComunicadorSocket implements Comunicador {
    
    private Socket socket; // Conexión con el cliente
    private BufferedReader entrada; // Para leer mensajes del cliente
    private PrintWriter salida;  // Para enviar mensajes al cliente
    private boolean conectado; // Estado de la conexión
    
    public ComunicadorSocket(Socket socket) {
        this.socket = socket;
        this.conectado = true;
        
        try {
            // Crear streams de entrada y salida
            this.entrada = new BufferedReader(
                new InputStreamReader(socket.getInputStream()) // Lee texto del socket
            );
            this.salida = new PrintWriter(socket.getOutputStream(), true); // Envía texto al socket
        } catch (IOException e) {
            System.err.println("Error al crear comunicador: " + e.getMessage());
            conectado = false;
        }
    }
    
    @Override
    public String recibir() {
        if (!conectado) {
            return null;
        }
        
        try {
            String mensaje = entrada.readLine();
            if (mensaje == null) {
                // Cliente cerró la conexión
                conectado = false;
            }
            return mensaje;
        } catch (IOException e) {
            System.err.println("Error al recibir: " + e.getMessage());
            conectado = false;
            return null;
        }
    }
    
    @Override
    public boolean enviar(String mensaje) {
        if (!conectado) {
            return false;
        }
        
        try {
            salida.println(mensaje);
            return !salida.checkError();
        } catch (Exception e) {
            System.err.println("Error al enviar: " + e.getMessage());
            conectado = false;
            return false;
        }
    }
    
    @Override
    public void cerrar() {
        conectado = false;
        
        try {
            if (entrada != null) {
                entrada.close();
            }
            if (salida != null) {
                salida.close();
            }
            if (socket != null && !socket.isClosed()) {
                socket.close();
            }
        } catch (IOException e) {
            System.err.println("Error al cerrar: " + e.getMessage());
        }
    }
    
    @Override
    public boolean estaConectado() {
        return conectado && socket != null && !socket.isClosed();
    }
}