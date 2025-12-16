package servicios;

import comunicacion.Solicitud;
import contenedores.ComprasContainer;
import modelos.Compra;
import modelos.CarritoItem;

import java.text.SimpleDateFormat;
import java.util.List;

/** Servicio para gestionar historial de compras
 * Acciones: HISTORIAL, DETALLE, TOTAL_VENTAS*/

public class ComprasService implements IServicio {
    
    private ComprasContainer comprasContainer;
    
    public ComprasService(ComprasContainer comprasContainer) {
        this.comprasContainer = comprasContainer;
    }
    
    @Override
    public String obtenerNombreRecurso() {
        return "COMPRA";
    }
    
    @Override
    public String ejecutar(Solicitud solicitud) {
        String accion = solicitud.getAccion();
        
        switch (accion) {
            case "HISTORIAL":
                return historial(solicitud);
            case "DETALLE":
                return detalle(solicitud);
            case "TOTAL_VENTAS":
                return totalVentas(solicitud);
            default:
                return "ERROR: Acción no reconocida: " + accion;
        }
    }
    
 // Muestra lista de compras - si usuarioId > 0, solo sus compras
    private String historial(Solicitud solicitud) {
        int usuarioId = solicitud.obtenerParametroInt("usuarioId");
        
        List<Compra> compras;
        if (usuarioId > 0) {
            // Historial de un usuario específico
            compras = comprasContainer.obtenerPorUsuario(usuarioId);
        } else {
            // Historial completo (solo empleados)
            compras = comprasContainer.obtenerTodos();
        }
        
        if (compras.isEmpty()) {
            return "INFO: No hay compras registradas";
        }
        
        SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy HH:mm"); // Formatear fecha para mostrar
        StringBuilder sb = new StringBuilder("OK: Historial de compras:\n");
        
        for (Compra c : compras) {
            sb.append(String.format("ID:%d|Usuario:%d|Total:$%.2f|Fecha:%s|Items:%d\n",
                c.getId(), c.getUsuarioId(), c.getTotal(), 
                sdf.format(c.getFecha()), c.getItems().size()));
        }
        
        return sb.toString();
    }
    
 // Muestra detalle completo de una compra específica
    private String detalle(Solicitud solicitud) {
        int compraId = solicitud.obtenerParametroInt("compraId");
        
        Compra compra = comprasContainer.obtener(compraId);
        if (compra == null) {
            return "ERROR: Compra no encontrada";
        }
        
        SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy HH:mm");
        StringBuilder sb = new StringBuilder();
        sb.append(String.format("OK: Detalle de compra #%d\n", compra.getId()));
        sb.append(String.format("Usuario ID: %d\n", compra.getUsuarioId()));
        sb.append(String.format("Fecha: %s\n", sdf.format(compra.getFecha())));
        sb.append("Items:\n");
        
        for (CarritoItem item : compra.getItems()) {
            sb.append(String.format("  - %s|Cant:%d|Precio:$%.2f|Subtotal:$%.2f\n",
                item.getArticulo().getNombre(), item.getCantidad(),
                item.getArticulo().getPrecio(), item.calcularSubtotal()));
        }
        
        sb.append(String.format("TOTAL: $%.2f", compra.getTotal()));
        return sb.toString();
    }
    
 // Reporte de total de ventas (para empleados)
    private String totalVentas(Solicitud solicitud) {
        double total = comprasContainer.calcularTotalVentas();
        int cantidad = comprasContainer.obtenerCantidadCompras();
        
        return String.format("OK: Total de ventas: $%.2f en %d compras", total, cantidad);
    }
}