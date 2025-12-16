package contenedores;

import modelos.Compra;
import java.util.List;
import java.util.stream.Collectors;

/* Contenedor específico para Compras (Historial de ventas)*/
public class ComprasContainer extends ContenedorBase<Compra> {
    
    /* Obtiene todas las compras de un usuario específico
     * usuarioId ID del usuario
     * @return Lista de compras del usuario*/
    public List<Compra> obtenerPorUsuario(int usuarioId) {
        return elementos.values().stream()
            .filter(c -> c.getUsuarioId() == usuarioId)
            .collect(Collectors.toList());
    }
    
    /*Calcula el total de ventas realizadas * @return Suma de todas las ventas*/
    public double calcularTotalVentas() {
        return elementos.values().stream()
            .mapToDouble(Compra::getTotal)
            .sum();
    }
    
    /* Agrega una nueva compra al historial*/
    public Compra agregarCompra(Compra compra) {
        agregar(compra.getId(), compra);
        return compra;
    }
    
    /** Obtiene el número total de compras realizadas */
    public int obtenerCantidadCompras() {
        return cantidadElementos();
    }
}