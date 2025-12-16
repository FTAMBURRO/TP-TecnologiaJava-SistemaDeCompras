package comunicacion;

import java.util.Scanner;

/* Implementa Comunicador para consola
 * para pruebas sin necesidad de sockets */
public class ComunicadorConsola implements Comunicador {
    
    private Scanner scanner;
    private boolean conectado;
    
    public ComunicadorConsola() {
        this.scanner = new Scanner(System.in);
        this.conectado = true;
    }
    
    @Override
    public String recibir() {
        if (!conectado) {
            return null;
        }
        
        try {
            if (scanner.hasNextLine()) {
                return scanner.nextLine();
            }
        } catch (Exception e) {
            System.err.println("Error al recibir: " + e.getMessage());
        }
        
        return null;
    }
    
    @Override
    public boolean enviar(String mensaje) {
        if (!conectado) {
            return false;
        }
        
        try {
            System.out.println(mensaje);
            return true;
        } catch (Exception e) {
            System.err.println("Error al enviar: " + e.getMessage());
            return false;
        }
    }
    
    @Override
    public void cerrar() {
        conectado = false;
        if (scanner != null) {
            scanner.close();
        }
    }
    
    @Override
    public boolean estaConectado() {
        return conectado;
    }
}