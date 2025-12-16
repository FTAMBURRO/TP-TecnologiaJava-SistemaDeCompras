package modelos;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

/*Representa una compra finalizada (venta)
 *  Guarda el historial de compras realizadas*/

public class Compra {
    private int id;
    private int usuarioId;
    private List<CarritoItem> items;
    private double total;
    private Date fecha;
    
    public Compra(int id, int usuarioId, List<CarritoItem> items) {
        this.id = id;
        this.usuarioId = usuarioId;
        this.items = new ArrayList<>(items); // Copia de los items
        this.total = calcularTotal();
        this.fecha = new Date(); // Fecha actual
    }
    
    // el total de la compra sumando todos los subtotales
    private double calcularTotal() {
        double suma = 0;
        for (CarritoItem item : items) {
            suma += item.calcularSubtotal();
        }
        return suma;
    }
    
    // Getters (no hay setters porque una compra no se modifica)
    public int getId() {
        return id;
    }
    
    public int getUsuarioId() {
        return usuarioId;
    }
    
    public List<CarritoItem> getItems() {
        return new ArrayList<>(items); // Retorna una copia
    }
    
    public double getTotal() {
        return total;
    }
    
    public Date getFecha() {
        return fecha;
    }
    
    @Override
    public String toString() {
        return "Compra [id=" + id + ", usuarioId=" + usuarioId + 
               ", total=" + total + ", fecha=" + fecha + ", items=" + items.size() + "]";
    }
}
