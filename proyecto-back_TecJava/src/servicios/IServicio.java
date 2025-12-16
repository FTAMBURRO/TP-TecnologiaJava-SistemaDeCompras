package servicios;

import comunicacion.Solicitud;

/* Contrato que todos los servicios deben cumplir
 * Define las operaciones básicas de cada servicio del sistema*/
public interface IServicio {
    
    /** Procesa una solicitud y genera una respuesta
     * @param solicitud Pedido del cliente con acción y parámetros
     * @return Respuesta en formato string para enviar al cliente*/
    String ejecutar(Solicitud solicitud);
    
    /* Identifica qué tipo de recurso maneja este servicio
     * @return Nombre del recurso (ej: "articulos", "usuarios") */
    String obtenerNombreRecurso();
}