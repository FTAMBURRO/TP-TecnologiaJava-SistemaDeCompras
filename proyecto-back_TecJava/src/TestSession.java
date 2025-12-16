import comunicacion.*;
import contenedores.*;
import servicios.*;
import servidor.Session;
import modelos.Cliente;
import modelos.Empleado;

public class TestSession {

    public static void main(String[] args) {
        System.out.println("=== PRUEBA DE SESSION CON CONSOLA ===\n");
        
        // Crear contenedores
        ArticulosContainer articulosContainer = new ArticulosContainer();
        UsuariosContainer usuariosContainer = new UsuariosContainer();
        ComprasContainer comprasContainer = new ComprasContainer();
        
        // Crear datos de prueba
        System.out.println("Creando datos de prueba...");
        
        // Crear usuarios de prueba
        Cliente cliente = new Cliente(1, "cliente1", "pass123");
        cliente.agregarSaldo(100000);
        usuariosContainer.agregar(1, cliente);
        
        Empleado empleado = new Empleado(2, "admin", "admin123");
        usuariosContainer.agregar(2, empleado);
        
        // Crear artículos de prueba
        articulosContainer.agregarArticulo("Notebook", "HP i5 8GB", 150000, 5);
        articulosContainer.agregarArticulo("Mouse", "Logitech", 5000, 20);
        articulosContainer.agregarArticulo("Teclado", "Mecánico RGB", 15000, 10);
        
        System.out.println("Usuarios creados:");
        System.out.println("  - cliente1 / pass123 (Cliente) - Saldo: $100000");
        System.out.println("  - admin / admin123 (Empleado)");
        System.out.println("\nArtículos creados: " + articulosContainer.cantidadElementos());
        
        // Crear servicios
        ArticulosService articulosService = new ArticulosService(articulosContainer);
        UsuariosService usuariosService = new UsuariosService(usuariosContainer);
        CarritoService carritoService = new CarritoService(articulosContainer, usuariosContainer, comprasContainer);
        ComprasService comprasService = new ComprasService(comprasContainer);
        
        // Configurar ServiceLocator
        ServiceLocator serviceLocator = new ServiceLocator();
        serviceLocator.registrarServicio(articulosService);
        serviceLocator.registrarServicio(usuariosService);
        serviceLocator.registrarServicio(carritoService);
        serviceLocator.registrarServicio(comprasService);
        
        System.out.println("\n======================================");
        System.out.println("Sistema iniciado. Iniciando sesión...");
        System.out.println("======================================\n");
        
        // Crear comunicador de consola
        ComunicadorConsola comunicador = new ComunicadorConsola();
        
        // Crear y ejecutar sesión
        Session session = new Session(comunicador, serviceLocator, usuariosContainer);
        session.run();
        
        System.out.println("\n======================================");
        System.out.println("Sesión finalizada. Gracias por usar el sistema.");
        System.out.println("======================================");
    }
}
