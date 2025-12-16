package modelos;

/** Representa un item dentro del carrito de compras
 * Cada item tiene un artículo y una cantidad*/

public class CarritoItem {
    private Articulo articulo;
    private int cantidad;
    
    public CarritoItem(Articulo articulo, int cantidad) {
        this.articulo = articulo;
        this.cantidad = cantidad;
    }
    
    public Articulo getArticulo() {
        return articulo;
    }
    
    public void setArticulo(Articulo articulo) {
        this.articulo = articulo;
    }
    
    public int getCantidad() {
        return cantidad;
    }
    
    public void setCantidad(int cantidad) {
        this.cantidad = cantidad;
    }
    
    // Método para agregar más cantidad al item
    public void agregarCantidad(int cantidad) {
        this.cantidad += cantidad;
    }
    
    // Calcula el precio total del item (precio x cantidad)
    public double calcularSubtotal() {
        return articulo.getPrecio() * cantidad;
    }
    
    @Override
    public String toString() {
        return "CarritoItem [articulo=" + articulo.getNombre() + 
               ", cantidad=" + cantidad + ", subtotal=" + calcularSubtotal() + "]";
    }
}