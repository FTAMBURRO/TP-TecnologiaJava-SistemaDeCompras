package comunicacion;

import java.util.HashMap;
import java.util.Map;

/* Representa una solicitud parseada desde un comando del cliente
 * Formato del comando: RECURSO:ACCION:param1,param2,param3
 * Ejemplo: ARTICULO:CREAR:Notebook,Lenovo i5,150000,10
 */
public class Solicitud {
    private String recurso;      // Ejemplo: ARTICULO, USUARIO, CARRITO
    private String accion;       // Ejemplo: CREAR, LISTAR, EDITAR, ELIMINAR
    private Map<String, String> parametros;
    
    public Solicitud(String recurso, String accion) {
        this.recurso = recurso.toUpperCase();
        this.accion = accion.toUpperCase();
        this.parametros = new HashMap<>();
    }
    
    // Getters
    public String getRecurso() {
        return recurso;
    }
    
    public String getAccion() {
        return accion;
    }
    
    public Map<String, String> getParametros() {
        return parametros;
    }
    
    // Métodos para agregar y obtener parámetros
    public void agregarParametro(String clave, String valor) {
        parametros.put(clave, valor);
    }
    
    public String obtenerParametro(String clave) {
        return parametros.get(clave);
    }
    
    public boolean tieneParametro(String clave) {
        return parametros.containsKey(clave);
    }
    
    // Métodos de conveniencia para tipos específicos
    public int obtenerParametroInt(String clave) {
        String valor = parametros.get(clave);
        if (valor == null) return 0;
        try {
            return Integer.parseInt(valor);
        } catch (NumberFormatException e) {
            return 0;
        }
    }
    
    public double obtenerParametroDouble(String clave) {
        String valor = parametros.get(clave);
        if (valor == null) return 0.0;
        try {
            return Double.parseDouble(valor);
        } catch (NumberFormatException e) {
            return 0.0;
        }
    }
    
    @Override
    public String toString() {
        return "Solicitud [recurso=" + recurso + ", accion=" + accion + 
               ", parametros=" + parametros + "]";
    }
}