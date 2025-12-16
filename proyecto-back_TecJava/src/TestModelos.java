import modelos.*;
import java.util.ArrayList;
import java.util.List;

public class TestModelos {

    public static void main(String[] args) {
        System.out.println("=== PRUEBA DE MODELOS ===\n");
        
        // 1. PROBAR ARTÍCULOS
        System.out.println("--- 1. ARTÍCULOS ---");
        Articulo notebook = new Articulo(1, "Notebook Lenovo", "i5 8GB RAM", 150000, 5);
        Articulo mouse = new Articulo(2, "Mouse Logitech", "Inalámbrico", 5000, 20);
        
        System.out.println(notebook);
        System.out.println(mouse);
        
        // Reducir stock
        System.out.println("\nReduciendo 2 unidades de notebook...");
        boolean reducido = notebook.reducirStock(2);
        System.out.println("¿Se pudo reducir? " + reducido);
        System.out.println("Stock actual: " + notebook.getStock());
        
        // Intentar reducir más de lo disponible
        System.out.println("\nIntentando reducir 10 unidades (solo hay " + notebook.getStock() + ")...");
        boolean noReducido = notebook.reducirStock(10);
        System.out.println("¿Se pudo reducir? " + noReducido);
        
        System.out.println("\n");
        
        // 2. PROBAR USUARIOS
        System.out.println("--- 2. USUARIOS ---");
        Cliente cliente1 = new Cliente(1, "juan123", "mipass");
        Empleado empleado1 = new Empleado(2, "admin", "admin123");
        
        System.out.println(cliente1);
        System.out.println("Tipo: " + cliente1.getTipo());
        System.out.println("\n" + empleado1);
        System.out.println("Tipo: " + empleado1.getTipo());
        
        // Agregar saldo
        System.out.println("\nAgregando $50000 a cliente1...");
        cliente1.agregarSaldo(50000);
        System.out.println("Saldo actual: $" + cliente1.getSaldo());
        
        // Verificar contraseña
        System.out.println("\nVerificando contraseña 'mipass': " + cliente1.verificarContrasena("mipass"));
        System.out.println("Verificando contraseña incorrecta 'otra': " + cliente1.verificarContrasena("otra"));
        
        System.out.println("\n");
        
        // 3. PROBAR CARRITO
        System.out.println("--- 3. CARRITO ---");
        CarritoItem item1 = new CarritoItem(notebook, 1);
        CarritoItem item2 = new CarritoItem(mouse, 3);
        
        System.out.println(item1);
        System.out.println("Subtotal item1: $" + item1.calcularSubtotal());
        
        System.out.println("\n" + item2);
        System.out.println("Subtotal item2: $" + item2.calcularSubtotal());
        
        System.out.println("\n");
        
        // 4. PROBAR COMPRA
        System.out.println("--- 4. COMPRA ---");
        List<CarritoItem> items = new ArrayList<>();
        items.add(item1);
        items.add(item2);
        
        Compra compra = new Compra(1, cliente1.getId(), items);
        
        System.out.println(compra);
        System.out.println("Total de la compra: $" + compra.getTotal());
        System.out.println("Cantidad de items: " + compra.getItems().size());
        
        // Descontar del saldo del cliente
        System.out.println("\nSaldo antes de la compra: $" + cliente1.getSaldo());
        boolean pagado = cliente1.descontarSaldo(compra.getTotal());
        System.out.println("¿Pudo pagar? " + pagado);
        System.out.println("Saldo después de la compra: $" + cliente1.getSaldo());
        
        System.out.println("\n=== FIN DE PRUEBAS ===");
    }

}
