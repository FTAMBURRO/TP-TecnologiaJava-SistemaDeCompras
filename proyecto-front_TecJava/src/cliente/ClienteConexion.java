package cliente;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.Socket;

/**
 * Gestiona la conexión con el servidor
 */
public class ClienteConexion {
    
    private String host;
    private int puerto;
    private Socket socket;
    private BufferedReader entrada;
    private PrintWriter salida;
    private boolean conectado;
    
    public ClienteConexion(String host, int puerto) {
        this.host = host;
        this.puerto = puerto;
        this.conectado = false;
    }
    
    /**
     * Conecta al servidor
     */
    public boolean conectar() {
        try {
            socket = new Socket(host, puerto);
            entrada = new BufferedReader(new InputStreamReader(socket.getInputStream()));
            salida = new PrintWriter(socket.getOutputStream(), true);
            conectado = true;
            
            // Leer mensajes de bienvenida (3 líneas)
            String linea1 = leerLinea(); // "=== BIENVENIDO AL SISTEMA ==="
            String linea2 = leerLinea(); // "Por favor, inicie sesión."
            String linea3 = leerLinea(); // Línea vacía o prompt
            
            System.out.println("Bienvenida 1: " + linea1);
            System.out.println("Bienvenida 2: " + linea2);
            System.out.println("Bienvenida 3: " + linea3);
            
            return true;
        } catch (IOException e) {
            System.err.println("Error al conectar: " + e.getMessage());
            return false;
        }
    }
    
    /**
     * Realiza el login
     */
    public String login(String usuario, String contrasena) {
        if (!conectado) return "ERROR: No conectado";
        
        try {
            // El servidor ya envió los mensajes de bienvenida al conectar
            
            // Leer prompt "Usuario:" (con salto de línea antes)
            String prompt1 = leerLinea();
            if (prompt1.trim().isEmpty()) {
                prompt1 = leerLinea(); // Leer el verdadero prompt
            }
            System.out.println("Prompt usuario: '" + prompt1 + "'");
            
            // Enviar usuario
            salida.println(usuario);
            salida.flush();
            
            // Leer prompt "Contraseña:"
            String prompt2 = leerLinea();
            System.out.println("Prompt contraseña: '" + prompt2 + "'");
            
            // Enviar contraseña
            salida.println(contrasena);
            salida.flush();
            
            // Leer respuesta del login
            String respuesta = leerLinea();
            System.out.println("Respuesta login: '" + respuesta + "'");
            
            if (respuesta == null) {
                return "ERROR: Sin respuesta del servidor";
            }
            
            if (respuesta.startsWith("OK:")) {
                // Login exitoso, leer mensajes adicionales
                String msg1 = leerLinea(); // Tipo de usuario
                String msg2 = leerLinea(); // Mensaje de ayuda
                System.out.println("Mensaje 1: " + msg1);
                System.out.println("Mensaje 2: " + msg2);
                
                // Leer línea vacía si hay
                if (entrada.ready()) {
                    String vacia = leerLinea();
                    System.out.println("Línea adicional: '" + vacia + "'");
                }
                
                return respuesta;
            } else if (respuesta.startsWith("ERROR:")) {
                // Login fallido
                desconectar();
                return respuesta;
            } else {
                return "ERROR: Respuesta inesperada: " + respuesta;
            }
            
        } catch (Exception e) {
            e.printStackTrace();
            return "ERROR: " + e.getMessage();
        }
    }
    
    /**
     * Envía un comando al servidor y retorna la respuesta
     */
    public String enviarComando(String comando) {
        if (!conectado) return "ERROR: No conectado";
        
        try {
            // Enviar el comando
            salida.println(comando);
            salida.flush();
            System.out.println(">>> Comando enviado: " + comando);
            
            // Pequeña espera para que el servidor procese
            Thread.sleep(50);
            
            // Leer el prompt ">" si está
            String primeraLinea = leerLinea();
            System.out.println("<<< Primera línea: '" + primeraLinea + "'");
            
            // Si es el prompt, leer la siguiente línea
            if (primeraLinea != null && primeraLinea.trim().equals(">")) {
                primeraLinea = leerLinea();
                System.out.println("<<< Línea después del prompt: '" + primeraLinea + "'");
            }
            
            if (primeraLinea == null) {
                conectado = false;
                return "ERROR: Conexión cerrada";
            }
            
            // Construir la respuesta
            StringBuilder respuesta = new StringBuilder(primeraLinea);
            
            // Leer líneas adicionales si están disponibles
            int lineasLeidas = 1;
            while (entrada.ready() && lineasLeidas < 100) {
                String linea = leerLinea();
                if (linea == null) break;
                
                System.out.println("<<< Línea " + lineasLeidas + ": '" + linea + "'");
                
                // Detener si encontramos el próximo prompt
                if (linea.trim().equals(">")) {
                    break;
                }
                
                respuesta.append("\n").append(linea);
                lineasLeidas++;
                
                // Pequeña espera entre lecturas
                Thread.sleep(10);
            }
            
            String result = respuesta.toString();
            System.out.println("=== Respuesta completa (" + lineasLeidas + " líneas) ===");
            return result;
            
        } catch (Exception e) {
            System.err.println("Error en enviarComando:");
            e.printStackTrace();
            conectado = false;
            return "ERROR: " + e.getMessage();
        }
    }
    
    /**
     * Lee una línea con timeout
     */
    private String leerLineaConTimeout(long timeoutMs) throws IOException {
        long inicio = System.currentTimeMillis();
        while (System.currentTimeMillis() - inicio < timeoutMs) {
            if (entrada.ready()) {
                return entrada.readLine();
            }
            try {
                Thread.sleep(10);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                return null;
            }
        }
        return null;
    }
    
    /**
     * Lee una línea del servidor
     */
    private String leerLinea() throws IOException {
        return entrada.readLine();
    }
    
    /**
     * Desconecta del servidor
     */
    public void desconectar() {
        conectado = false;
        try {
            if (salida != null) salida.close();
            if (entrada != null) entrada.close();
            if (socket != null && !socket.isClosed()) socket.close();
        } catch (IOException e) {
            System.err.println("Error al desconectar: " + e.getMessage());
        }
    }
    
    public boolean isConectado() {
        return conectado;
    }
}