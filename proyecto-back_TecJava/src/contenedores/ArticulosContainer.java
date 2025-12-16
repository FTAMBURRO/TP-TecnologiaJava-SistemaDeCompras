package contenedores;

import modelos.Articulo;
import java.util.List;
import java.util.stream.Collectors;

/* Maneja el catálogo de artículos del sistema*/
public class ArticulosContainer extends ContenedorBase<Articulo> {
    
    /* Agrega un nuevo artículo generando su ID automáticamente*/
    public Articulo agregarArticulo(String nombre, String descripcion, double precio, int stock) {
        int nuevoId = generarNuevoId();
        Articulo articulo = new Articulo(nuevoId, nombre, descripcion, precio, stock);
        agregar(nuevoId, articulo);
        return articulo;
    }
    
    /* Busca artículos por nombre (búsqueda parcial, ignora mayúsculas)*/
    public List<Articulo> buscarPorNombre(String nombre) {
        return elementos.values().stream()
            .filter(a -> a.getNombre().toLowerCase().contains(nombre.toLowerCase()))
            .collect(Collectors.toList());
    }
    
    /* Obtiene artículos con stock disponible (mayor a 0)*/
    public List<Articulo> obtenerConStock() {
        return elementos.values().stream()
            .filter(a -> a.getStock() > 0)
            .collect(Collectors.toList());
    }
    
    /* Actualiza un artículo existente*/
    public boolean actualizarArticulo(int codigo, String nombre, String descripcion, double precio) {
        Articulo articulo = obtener(codigo);
        if (articulo != null) {
            articulo.setNombre(nombre);
            articulo.setDescripcion(descripcion);
            articulo.setPrecio(precio);
            return true;
        }
        return false;
    }
}