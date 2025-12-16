package servicios;

import comunicacion.Solicitud;
import contenedores.ArticulosContainer;
import modelos.Articulo;
import validadores.ValidadorNumero;
import validadores.ValidadorString;
import java.util.List;

/* Servicio para gestionar artículos
 * Acciones: CREAR, LISTAR, OBTENER, EDITAR, ELIMINAR, STOCK */
//Implementa la interfaz IServicio
public class ArticulosService implements IServicio {
    
    private ArticulosContainer articulosContainer;
 // Constructor recibe el contenedor - así puede usarlo
    public ArticulosService(ArticulosContainer articulosContainer) {
        this.articulosContainer = articulosContainer;
    }
    
    @Override
    public String obtenerNombreRecurso() {
        return "ARTICULO"; // Identifica este servicio en el ServiceLocator
    }
    
    @Override
    public String ejecutar(Solicitud solicitud) { // acciones - dirige cada comando al método correspondiente
        String accion = solicitud.getAccion();
        
        switch (accion) {
            case "CREAR":
                return crear(solicitud);
            case "LISTAR":
                return listar(solicitud);
            case "OBTENER":
                return obtener(solicitud);
            case "EDITAR":
                return editar(solicitud);
            case "ELIMINAR":
                return eliminar(solicitud);
            case "STOCK":
                return gestionarStock(solicitud);
            default:
                return "ERROR: Acción no reconocida: " + accion;
        }
    }
    
    // Crea nuevo artículo con validaciones
    private String crear(Solicitud solicitud) {
        String nombre = solicitud.obtenerParametro("nombre");
        String descripcion = solicitud.obtenerParametro("descripcion");
        double precio = solicitud.obtenerParametroDouble("precio");
        int stock = solicitud.obtenerParametroInt("stock");
        
        // Validaciones
        if (!ValidadorString.validarNoVacio(nombre)) {
            return "ERROR: El nombre es obligatorio";
        }
        if (!ValidadorNumero.validarPrecio(precio)) {
            return "ERROR: El precio debe ser positivo";
        }
        if (!ValidadorNumero.validarStock(stock)) {
            return "ERROR: El stock no puede ser negativo";
        }
        
        Articulo articulo = articulosContainer.agregarArticulo(nombre, descripcion, precio, stock);
        return "OK: Artículo creado con código " + articulo.getCodigo();
    }
    
 // Lista todos los artículos
    private String listar(Solicitud solicitud) {
        List<Articulo> articulos = articulosContainer.obtenerTodos();
        
        if (articulos.isEmpty()) {
            return "INFO: No hay artículos registrados";
        }
        // Formatear lista para enviar al cliente
        StringBuilder sb = new StringBuilder("OK: Artículos:\n");
        for (Articulo a : articulos) {
            sb.append(String.format("ID:%d|%s|$%.2f|Stock:%d\n", 
                a.getCodigo(), a.getNombre(), a.getPrecio(), a.getStock()));
        }
        return sb.toString();
    }
    
 // Obtiene un artículo específico por ID
    private String obtener(Solicitud solicitud) {
        int codigo = solicitud.obtenerParametroInt("codigo");
        
        Articulo articulo = articulosContainer.obtener(codigo);
        if (articulo == null) {
            return "ERROR: Artículo no encontrado";
        }
        
        return String.format("OK: ID:%d|%s|%s|$%.2f|Stock:%d", 
            articulo.getCodigo(), articulo.getNombre(), articulo.getDescripcion(),
            articulo.getPrecio(), articulo.getStock());
    }
    
 // Modifica datos de artículo existente
    private String editar(Solicitud solicitud) {
        int codigo = solicitud.obtenerParametroInt("codigo");
        String nombre = solicitud.obtenerParametro("nombre");
        String descripcion = solicitud.obtenerParametro("descripcion");
        double precio = solicitud.obtenerParametroDouble("precio");
        
        Articulo articulo = articulosContainer.obtener(codigo);
        if (articulo == null) {
            return "ERROR: Artículo no encontrado";
        }
        
        // Validaciones
        if (!ValidadorString.validarNoVacio(nombre)) {
            return "ERROR: El nombre es obligatorio";
        }
        if (!ValidadorNumero.validarPrecio(precio)) {
            return "ERROR: El precio debe ser positivo";
        }
     // Actualizar artículo
        articulo.setNombre(nombre);
        articulo.setDescripcion(descripcion);
        articulo.setPrecio(precio);
        
        return "OK: Artículo actualizado";
    }
 // Elimina artículo del sistema
    private String eliminar(Solicitud solicitud) {
        int codigo = solicitud.obtenerParametroInt("codigo");
        
        boolean eliminado = articulosContainer.eliminar(codigo);
        if (!eliminado) {
            return "ERROR: Artículo no encontrado";
        }
        
        return "OK: Artículo eliminado";
    }
    
    private String gestionarStock(Solicitud solicitud) {
        int codigo = solicitud.obtenerParametroInt("codigo");
        String operacion = solicitud.obtenerParametro("operacion"); // AGREGAR o CONSULTAR
        
        Articulo articulo = articulosContainer.obtener(codigo);
        if (articulo == null) {
            return "ERROR: Artículo no encontrado";
        }
        
        if ("CONSULTAR".equals(operacion)) {
            return "OK: Stock actual: " + articulo.getStock();
        } else if ("AGREGAR".equals(operacion)) {
            int cantidad = solicitud.obtenerParametroInt("cantidad");
            articulo.agregarStock(cantidad);
            return "OK: Stock actualizado a " + articulo.getStock();
        } else if ("REDUCIR".equals(operacion)) {
            int cantidad = solicitud.obtenerParametroInt("cantidad");
            boolean reducido = articulo.reducirStock(cantidad);
            if (!reducido) {
                return "ERROR: Stock insuficiente";
            }
            return "OK: Stock actualizado a " + articulo.getStock();
        }
        
        return "ERROR: Operación de stock no reconocida";
    }
}