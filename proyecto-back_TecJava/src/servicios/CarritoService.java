package servicios;

import comunicacion.Solicitud;
import contenedores.ArticulosContainer;
import contenedores.UsuariosContainer;
import contenedores.ComprasContainer;
import modelos.Articulo;
import modelos.CarritoItem;
import modelos.Usuario;
import modelos.Compra;
import validadores.ValidadorNumero;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/* Servicio para gestionar carritos de compra
 * Cada sesión tiene su propio carrito asociado
 * Acciones: AGREGAR, VER, VACIAR, FINALIZAR*/
public class CarritoService implements IServicio {
	// Dependencias de otros contenedores
    private ArticulosContainer articulosContainer;
    private UsuariosContainer usuariosContainer;
    private ComprasContainer comprasContainer;
    
 // Mapa que asocia cada usuario con su carrito - CARRITO POR SESIÓN
    private Map<Integer, List<CarritoItem>> carritosPorUsuario;
    private int contadorIdCompras;
    
    public CarritoService(ArticulosContainer articulosContainer, 
                          UsuariosContainer usuariosContainer,
                          ComprasContainer comprasContainer) {
        this.articulosContainer = articulosContainer;
        this.usuariosContainer = usuariosContainer;
        this.comprasContainer = comprasContainer;
        this.carritosPorUsuario = new HashMap<>();
        this.contadorIdCompras = 1;
    }
    
    @Override
    public String obtenerNombreRecurso() {
        return "CARRITO";
    }
    
    @Override
    public String ejecutar(Solicitud solicitud) {
        String accion = solicitud.getAccion();
        
        switch (accion) {
            case "AGREGAR":
                return agregar(solicitud);
            case "VER":
                return ver(solicitud);
            case "VACIAR":
                return vaciar(solicitud);
            case "FINALIZAR":
                return finalizar(solicitud);
            default:
                return "ERROR: Acción no reconocida: " + accion;
        }
    }
    
 // Agrega artículo al carrito del usuario
    private String agregar(Solicitud solicitud) {
        int usuarioId = solicitud.obtenerParametroInt("usuarioId");
        int articuloId = solicitud.obtenerParametroInt("articuloId");
        int cantidad = solicitud.obtenerParametroInt("cantidad");
        
        // Validaciones
        if (!ValidadorNumero.validarPositivo(cantidad)) {
            return "ERROR: La cantidad debe ser positiva";
        }
        
     // Verificar que el artículo existe
        Articulo articulo = articulosContainer.obtener(articuloId);
        if (articulo == null) {
            return "ERROR: Artículo no encontrado";
        }
        
        if (articulo.getStock() < cantidad) {
            return "ERROR: Stock insuficiente. Disponible: " + articulo.getStock();
        }
        
        // Obtener o crear carrito del usuario
        List<CarritoItem> carrito = carritosPorUsuario.get(usuarioId);
        if (carrito == null) {
            carrito = new ArrayList<>();
            carritosPorUsuario.put(usuarioId, carrito);
        }
        
        // Verificar si el artículo ya está en el carrito
        boolean encontrado = false;
        for (CarritoItem item : carrito) {
            if (item.getArticulo().getCodigo() == articuloId) {
                item.agregarCantidad(cantidad);
                encontrado = true;
                break;
            }
        }
        
        if (!encontrado) {
            CarritoItem nuevoItem = new CarritoItem(articulo, cantidad);
            carrito.add(nuevoItem);
        }
        
        return "OK: Artículo agregado al carrito";
    }
    
 // Muestra contenido del carrito con total
    private String ver(Solicitud solicitud) {
        int usuarioId = solicitud.obtenerParametroInt("usuarioId");
        
        List<CarritoItem> carrito = carritosPorUsuario.get(usuarioId);
        if (carrito == null || carrito.isEmpty()) {
            return "INFO: El carrito está vacío";
        }
        
        StringBuilder sb = new StringBuilder("OK: Carrito:\n"); //StringBuilder es armador de textos eficiente
        double total = 0;
        
        // Listar cada item con su subtotal
        for (CarritoItem item : carrito) {
            double subtotal = item.calcularSubtotal();
            total += subtotal;
            sb.append(String.format("%s|Cant:%d|Precio:$%.2f|Subtotal:$%.2f\n",
                item.getArticulo().getNombre(), item.getCantidad(),
                item.getArticulo().getPrecio(), subtotal));
        }
        
        sb.append(String.format("TOTAL: $%.2f", total));
        return sb.toString();
    }
    
    private String vaciar(Solicitud solicitud) {
        int usuarioId = solicitud.obtenerParametroInt("usuarioId");
        
        List<CarritoItem> carrito = carritosPorUsuario.get(usuarioId);
        if (carrito != null) {
            carrito.clear();
        }
        
        return "OK: Carrito vaciado";
    }
    
 // Finaliza compra: verifica stock, descuenta saldo, reduce stock, crea compra
    private String finalizar(Solicitud solicitud) {
        int usuarioId = solicitud.obtenerParametroInt("usuarioId");
        
        List<CarritoItem> carrito = carritosPorUsuario.get(usuarioId);
        if (carrito == null || carrito.isEmpty()) {
            return "ERROR: El carrito está vacío";
        }
        
        Usuario usuario = usuariosContainer.obtener(usuarioId);
        if (usuario == null) {
            return "ERROR: Usuario no encontrado";
        }
        
        // Calcular total
        double total = 0;
        for (CarritoItem item : carrito) {
            total += item.calcularSubtotal();
        }
        
        // Verificar saldo
        if (usuario.getSaldo() < total) {
            return String.format("ERROR: Saldo insuficiente. Necesitas: $%.2f, Tienes: $%.2f", 
                total, usuario.getSaldo());
        }
        
        // Verificar stock de todos los items
        for (CarritoItem item : carrito) {
            Articulo articulo = item.getArticulo();
            if (articulo.getStock() < item.getCantidad()) {
                return "ERROR: Stock insuficiente para " + articulo.getNombre();
            }
        }
        
        // Realizar la compra
        // 1. Descontar saldo
        usuario.descontarSaldo(total);
        
        // 2. Reducir stock
        for (CarritoItem item : carrito) {
            item.getArticulo().reducirStock(item.getCantidad());
        }
        
        // 3. Crear compra
        Compra compra = new Compra(contadorIdCompras++, usuarioId, carrito);
        comprasContainer.agregarCompra(compra);
        
        // 4. Vaciar carrito
        carrito.clear();
        
        return String.format("OK: Compra finalizada. Total: $%.2f - Saldo restante: $%.2f", 
            total, usuario.getSaldo());
    }
}