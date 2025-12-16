package servidor;

import contenedores.*;
import servicios.*;
import modelos.Cliente;
import modelos.Empleado;

/* ServerBuilder - Patrón Builder para configurar el servidor
 * Facilita la creación y configuración del servidor
 */
public class ServerBuilder {
    
    private int puerto;
    private ArticulosContainer articulosContainer;
    private UsuariosContainer usuariosContainer;
    private ComprasContainer comprasContainer;
    private ServiceLocator serviceLocator;
    private boolean cargarDatosPrueba;
    
    public ServerBuilder() {
        this.puerto = 8080; // Puerto por defecto
        this.articulosContainer = new ArticulosContainer();
        this.usuariosContainer = new UsuariosContainer();
        this.comprasContainer = new ComprasContainer();
        this.serviceLocator = new ServiceLocator();
        this.cargarDatosPrueba = false;
    }
    
    /**
     * Establece el puerto del servidor
     */
    public ServerBuilder setPuerto(int puerto) {
        this.puerto = puerto;
        return this;
    }
    
    /**
     * Indica si se deben cargar datos de prueba
     */
    public ServerBuilder conDatosPrueba(boolean cargar) {
        this.cargarDatosPrueba = cargar;
        return this;
    }
    
    /**
     * Registra un servicio personalizado
     */
    public ServerBuilder agregarServicio(IServicio servicio) {
        this.serviceLocator.registrarServicio(servicio);
        return this;
    }
    
    /**
     * Construye y configura el servidor
     */
    public Servidor build() {
        System.out.println("Configurando servidor...");
        
        // Crear servicios estándar
        ArticulosService articulosService = new ArticulosService(articulosContainer);
        UsuariosService usuariosService = new UsuariosService(usuariosContainer);
        CarritoService carritoService = new CarritoService(articulosContainer, usuariosContainer, comprasContainer);
        ComprasService comprasService = new ComprasService(comprasContainer);
        
        // Registrar servicios
        serviceLocator.registrarServicio(articulosService);
        serviceLocator.registrarServicio(usuariosService);
        serviceLocator.registrarServicio(carritoService);
        serviceLocator.registrarServicio(comprasService);
        
        System.out.println("Servicios registrados: " + serviceLocator.cantidadServicios());
        
        // Cargar datos de prueba si se solicitó
        if (cargarDatosPrueba) {
            cargarDatosDePrueba();
        }
        
        // Crear servidor
        Servidor servidor = new Servidor(puerto, serviceLocator, usuariosContainer);
        
        System.out.println("Servidor configurado correctamente.");
        return servidor;
    }
    
    /**
     * Carga datos de prueba en el sistema
     */
    private void cargarDatosDePrueba() {
        System.out.println("\nCargando datos de prueba...");
        
        // Crear usuarios de prueba
        Cliente cliente1 = new Cliente(1, "cliente1", "pass123");
        cliente1.agregarSaldo(200000);
        usuariosContainer.agregar(1, cliente1);
        
        Cliente cliente2 = new Cliente(2, "maria", "maria123");
        cliente2.agregarSaldo(150000);
        usuariosContainer.agregar(2, cliente2);
        
        Empleado empleado = new Empleado(3, "admin", "admin123");
        usuariosContainer.agregar(3, empleado);
        
        System.out.println("  ✓ 3 usuarios creados");
        System.out.println("    - cliente1 / pass123 (Cliente, Saldo: $200000)");
        System.out.println("    - maria / maria123 (Cliente, Saldo: $150000)");
        System.out.println("    - admin / admin123 (Empleado)");
        
        // Crear artículos de prueba
        articulosContainer.agregarArticulo("Notebook HP", "Intel i5, 8GB RAM, 256GB SSD", 180000, 8);
        articulosContainer.agregarArticulo("Notebook Lenovo", "Intel i7, 16GB RAM, 512GB SSD", 250000, 5);
        articulosContainer.agregarArticulo("Mouse Logitech", "Inalámbrico, RGB", 5500, 25);
        articulosContainer.agregarArticulo("Teclado Mecánico", "Switch Blue, RGB", 18000, 12);
        articulosContainer.agregarArticulo("Monitor LG", "24 pulgadas, Full HD", 95000, 6);
        articulosContainer.agregarArticulo("Webcam Logitech", "1080p, 60fps", 15000, 10);
        articulosContainer.agregarArticulo("Auriculares HyperX", "Gaming, 7.1 Surround", 12000, 15);
        
        System.out.println("  ✓ 7 artículos creados");
        System.out.println();
    }
    
    /**
     * Obtiene el contenedor de artículos (útil para testing)
     */
    public ArticulosContainer getArticulosContainer() {
        return articulosContainer;
    }
    
    /**
     * Obtiene el contenedor de usuarios (útil para testing)
     */
    public UsuariosContainer getUsuariosContainer() {
        return usuariosContainer;
    }
}