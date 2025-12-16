package servicios;

import java.util.HashMap;
import java.util.Map;

/** Centraliza y gestiona todos los servicios del sistema
 * Funciona como un directorio que encuentra servicios por nombre*/
public class ServiceLocator {
    
    // Mapa que asocia nombre de recurso con su servicio
    private Map<String, IServicio> servicios;
    
    public ServiceLocator() {
        this.servicios = new HashMap<>();
    }
    
    /* Agrega un servicio al directorio
     * @param servicio Servicio a registrar*/
    public void registrarServicio(IServicio servicio) {
        String nombreRecurso = servicio.obtenerNombreRecurso();
        servicios.put(nombreRecurso, servicio);
    }
    
    /* Busca servicio por tipo de recurso
     * @param nombreRecurso Tipo de recurso ("ARTICULOS", "USUARIOS")
     * @return Servicio correspondiente o null si no existe
     */
    public IServicio obtenerServicio(String nombreRecurso) {
        return servicios.get(nombreRecurso.toUpperCase());
    }
    
    /** Verifica si existe servicio para un recurso
     * @param nombreRecurso Recurso a verificar
     * @return true si existe servicio */
    public boolean existeServicio(String nombreRecurso) {
        return servicios.containsKey(nombreRecurso.toUpperCase());
    }
    
    /** Cantidad de servicios registrados
     * @return Número de servicios disponibles*/
    public int cantidadServicios() {
        return servicios.size();
    }
    
    /** Lista todos los recursos con servicio disponible
     * @return Array con nombres de recursos */
    public String[] listarRecursos() {
        return servicios.keySet().toArray(new String[0]);
    }
}