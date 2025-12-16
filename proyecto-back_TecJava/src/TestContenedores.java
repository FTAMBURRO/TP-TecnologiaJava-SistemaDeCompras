import modelos.*;
import contenedores.*;
import java.util.List;

public class TestContenedores {

    public static void main(String[] args) {
        System.out.println("=== PRUEBA DE CONTENEDORES ===\n");
        
        probarArticulosContainer();
        probarUsuariosContainer();
        probarComprasContainer();
    }
    
    private static void probarArticulosContainer() {
        System.out.println("--- 1. ARTÍCULOS CONTAINER ---");
        ArticulosContainer articulos = new ArticulosContainer();
        
        // Agregar artículos (IDs generados automáticamente)
        Articulo art1 = articulos.agregarArticulo("Notebook HP", "i7 16GB", 200000, 3);
        Articulo art2 = articulos.agregarArticulo("Mouse Gamer", "RGB 6 botones", 8000, 15);
        Articulo art3 = articulos.agregarArticulo("Teclado Mecánico", "Switch Blue", 25000, 8);
        Articulo art4 = articulos.agregarArticulo("Monitor LG", "24 pulgadas Full HD", 85000, 0);
        
        System.out.println("Artículos agregados: " + articulos.cantidadElementos());
        System.out.println("Artículo 1: " + art1);
        
        // Buscar artículos
        System.out.println("\nBuscando artículos con 'o' en el nombre:");
        List<Articulo> encontrados = articulos.buscarPorNombre("o");
        for (Articulo a : encontrados) {
            System.out.println("  - " + a.getNombre() + " ($" + a.getPrecio() + ")");
        }
        
        // Artículos con stock
        System.out.println("\nArtículos con stock disponible:");
        List<Articulo> conStock = articulos.obtenerConStock();
        for (Articulo a : conStock) {
            System.out.println("  - " + a.getNombre() + " (Stock: " + a.getStock() + ")");
        }
        
        // Actualizar un artículo
        System.out.println("\nActualizando precio del Notebook...");
        articulos.actualizarArticulo(1, "Notebook HP", "i7 16GB RAM 512GB SSD", 195000);
        System.out.println("Nuevo precio: $" + articulos.obtener(1).getPrecio());
        
        // Eliminar un artículo
        System.out.println("\nEliminando Monitor (sin stock)...");
        articulos.eliminar(4);
        System.out.println("Artículos restantes: " + articulos.cantidadElementos());
        
        System.out.println();
    }
    
    private static void probarUsuariosContainer() {
        System.out.println("--- 2. USUARIOS CONTAINER ---");
        UsuariosContainer usuarios = new UsuariosContainer();
        
        // Crear usuarios
        Cliente cliente1 = new Cliente(1, "maria123", "pass123");
        Cliente cliente2 = new Cliente(2, "pedro456", "mipass");
        Empleado empleado1 = new Empleado(3, "admin", "admin123");
        
        // Registrar usuarios
        System.out.println("Registrando maria123: " + usuarios.registrarUsuario(cliente1));
        System.out.println("Registrando pedro456: " + usuarios.registrarUsuario(cliente2));
        System.out.println("Registrando admin: " + usuarios.registrarUsuario(empleado1));
        
        // Intentar registrar usuario duplicado
        Cliente duplicado = new Cliente(4, "maria123", "otrapass");
        System.out.println("Intentando registrar maria123 duplicado: " + usuarios.registrarUsuario(duplicado));
        
        System.out.println("\nUsuarios registrados: " + usuarios.cantidadElementos());
        
        // Validar credenciales
        System.out.println("\nValidando credenciales:");
        Usuario validado = usuarios.validarCredenciales("maria123", "pass123");
        System.out.println("Login maria123/pass123: " + (validado != null ? "ÉXITO" : "FALLO"));
        
        Usuario fallido = usuarios.validarCredenciales("maria123", "wrongpass");
        System.out.println("Login maria123/wrongpass: " + (fallido != null ? "ÉXITO" : "FALLO"));
        
        // Buscar usuario
        System.out.println("\nBuscando usuario 'admin':");
        Usuario admin = usuarios.buscarPorNombreUsuario("admin");
        if (admin != null) {
            System.out.println("  Encontrado: " + admin.getNombreUsuario() + " - Tipo: " + admin.getTipo());
        }
        
        // Verificar existencia
        System.out.println("\n¿Existe 'pedro456'? " + usuarios.existeNombreUsuario("pedro456"));
        System.out.println("¿Existe 'juan999'? " + usuarios.existeNombreUsuario("juan999"));
        
        System.out.println();
    }
    
    private static void probarComprasContainer() {
        System.out.println("--- 3. COMPRAS CONTAINER ---");
        ComprasContainer compras = new ComprasContainer();
        
        // Crear artículos y items
        Articulo art1 = new Articulo(1, "Mouse", "Logitech", 5000, 10);
        Articulo art2 = new Articulo(2, "Teclado", "Genius", 8000, 5);
        
        CarritoItem item1 = new CarritoItem(art1, 2);
        CarritoItem item2 = new CarritoItem(art2, 1);
        
        // Crear compras de diferentes usuarios
        List<CarritoItem> items1 = new java.util.ArrayList<>();
        items1.add(item1);
        items1.add(item2);
        
        List<CarritoItem> items2 = new java.util.ArrayList<>();
        items2.add(new CarritoItem(art1, 1));
        
        Compra compra1 = new Compra(1, 1, items1); // Usuario 1
        Compra compra2 = new Compra(2, 1, items2); // Usuario 1
        Compra compra3 = new Compra(3, 2, items2); // Usuario 2
        
        // Agregar compras
        compras.agregarCompra(compra1);
        compras.agregarCompra(compra2);
        compras.agregarCompra(compra3);
        
        System.out.println("Compras registradas: " + compras.obtenerCantidadCompras());
        System.out.println("Total de ventas: $" + compras.calcularTotalVentas());
        
        // Obtener compras de un usuario
        System.out.println("\nCompras del usuario 1:");
        List<Compra> comprasUsuario1 = compras.obtenerPorUsuario(1);
        for (Compra c : comprasUsuario1) {
            System.out.println("  - Compra #" + c.getId() + ": $" + c.getTotal() + 
                             " (" + c.getItems().size() + " items)");
        }
        
        System.out.println("\nCompras del usuario 2:");
        List<Compra> comprasUsuario2 = compras.obtenerPorUsuario(2);
        for (Compra c : comprasUsuario2) {
            System.out.println("  - Compra #" + c.getId() + ": $" + c.getTotal());
        }
        
        System.out.println();
    }
}
