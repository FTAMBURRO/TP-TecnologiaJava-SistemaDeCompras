package contenedores;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/* Clase base para crear y administrar objetos en memoria
 Funciona como  almacén temporal que:
 * - Guarda objetos (artículos, usuarios, compras) asignándoles un ID único
 * - Permite buscar, agregar, eliminar y listar estos objetos
 * param <T> Tipo de objetos que almacena (Ej: Articulo, Usuario, Compra)
 */

public abstract class ContenedorBase<T> {
	
    protected Map<Integer, T> elementos; // HashMap que funciona como tabla: ID -> Objeto
    protected int contadorId; // Contador para generar IDs únicos automáticament
    
    public ContenedorBase() {
        this.elementos = new HashMap<>();
        this.contadorId = 1;
    }
    
    /* Agrega un elemento al contenedor 
     *  id ID del elemento
     * elemento Elemento a agregar
     *  true si se agregó exitosamente */
    public boolean agregar(int id, T elemento) {
        if (!elementos.containsKey(id)) {
            elementos.put(id, elemento);
            return true;
        }
        return false;
    }
    
    /*** Obtiene un elemento por su ID
     * @param id ID del elemento
     * @return El elemento o null si no existe*/
    public T obtener(int id) {
        return elementos.get(id);
    }
    
    /* * Elimina un elemento por su ID
     * @param id ID del elemento a eliminar * @return true si se eliminó exitosamente */
    public boolean eliminar(int id) {
        return elementos.remove(id) != null;
    }
    
    /* Verifica si existe un elemento con el ID dado*/
    public boolean existe(int id) {
        return elementos.containsKey(id);
    }
    
    /* Obtiene todos los elementos como lista* @return Lista con todos los elementos*/
    public List<T> obtenerTodos() {
        return new ArrayList<>(elementos.values());
    }
    
    /* Obtiene la cantidad de elementos */
    public int cantidadElementos() {
        return elementos.size();
    }
    
    /*** Genera un nuevo ID único
     * @return Nuevo ID*/
    protected int generarNuevoId() {
        return contadorId++;
    }
    
    /* Limpia todos los elementos del contenedor*/
    public void limpiar() {
        elementos.clear();
    }
}