package comunicacion;

/* Interfaz para comunicación entre cliente y servidor
 * Permite implementaciones diferentes (Consola, Socket, etc.) */
public interface Comunicador {
    
    /** Recibe un mensaje del cliente
     * @return Mensaje recibido o null si hay error */
    String recibir();
   
    /** Envía un mensaje al clientee*/
    boolean enviar(String mensaje);
    
    /* Cierra la comunicación*/
    void cerrar();
    
    /* Verifica si la conexión está activa*/
    boolean estaConectado();
}