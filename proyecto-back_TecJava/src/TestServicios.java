import comunicacion.*;
import contenedores.*;
import servicios.*;

public class TestServicios {

    public static void main(String[] args) {
        System.out.println("=== PRUEBA DE SERVICIOS Y PARSER ===\n");
        
        // Crear contenedores
        ArticulosContainer articulosContainer = new ArticulosContainer();
        UsuariosContainer usuariosContainer = new UsuariosContainer();
        ComprasContainer comprasContainer = new ComprasContainer();
        
        // Crear servicios
        ArticulosService articulosService = new ArticulosService(articulosContainer);
        UsuariosService usuariosService = new UsuariosService(usuariosContainer);
        CarritoService carritoService = new CarritoService(articulosContainer, usuariosContainer, comprasContainer);
        ComprasService comprasService = new ComprasService(comprasContainer);
        
        // Crear y configurar ServiceLocator
        ServiceLocator serviceLocator = new ServiceLocator();
        serviceLocator.registrarServicio(articulosService);
        serviceLocator.registrarServicio(usuariosService);
        serviceLocator.registrarServicio(carritoService);
        serviceLocator.registrarServicio(comprasService);
        
        System.out.println("Servicios registrados: " + serviceLocator.cantidadServicios());
        System.out.println();
        
        // Probar Parser y Servicios
        probarParser();
        probarFlujoCompleto(serviceLocator);
    }
    
    private static void probarParser() {
        System.out.println("--- PRUEBA DEL PARSER ---");
        
        // Comando simple sin parámetros
        String cmd1 = "ARTICULO:LISTAR";
        Solicitud sol1 = Parser.parsear(cmd1);
        System.out.println("Comando: " + cmd1);
        System.out.println("  Recurso: " + sol1.getRecurso());
        System.out.println("  Acción: " + sol1.getAccion());
        
        // Comando con parámetros
        String cmd2 = "ARTICULO:CREAR:nombre=Notebook,descripcion=HP i5,precio=150000,stock=5";
        Solicitud sol2 = Parser.parsear(cmd2);
        System.out.println("\nComando: " + cmd2);
        System.out.println("  Recurso: " + sol2.getRecurso());
        System.out.println("  Acción: " + sol2.getAccion());
        System.out.println("  Parámetros: " + sol2.getParametros());
        
        // Comando de login
        String cmd3 = "USUARIO:LOGIN:usuario=juan123,contrasena=mipass";
        Solicitud sol3 = Parser.parsear(cmd3);
        System.out.println("\nComando: " + cmd3);
        System.out.println("  " + sol3);
        
        System.out.println();
    }
    
    private static void probarFlujoCompleto(ServiceLocator serviceLocator) {
        System.out.println("--- FLUJO COMPLETO: USUARIO COMPRANDO ---\n");
        
        // 1. Crear artículos
        System.out.println("1. Creando artículos...");
        ejecutarComando(serviceLocator, "ARTICULO:CREAR:nombre=Mouse,descripcion=Logitech,precio=5000,stock=10");
        ejecutarComando(serviceLocator, "ARTICULO:CREAR:nombre=Teclado,descripcion=Genius,precio=8000,stock=5");
        ejecutarComando(serviceLocator, "ARTICULO:CREAR:nombre=Monitor,descripcion=LG 24,precio=85000,stock=3");
        
        // 2. Registrar usuario
        System.out.println("\n2. Registrando usuario...");
        ejecutarComando(serviceLocator, "USUARIO:REGISTRAR:usuario=maria123,contrasena=pass123,tipo=CLIENTE");
        
        // 3. Login
        System.out.println("\n3. Haciendo login...");
        ejecutarComando(serviceLocator, "USUARIO:LOGIN:usuario=maria123,contrasena=pass123");
        
        // 4. Agregar saldo
        System.out.println("\n4. Agregando saldo...");
        ejecutarComando(serviceLocator, "USUARIO:SALDO_AGREGAR:usuarioId=1,monto=100000");
        ejecutarComando(serviceLocator, "USUARIO:SALDO_CONSULTAR:usuarioId=1");
        
        // 5. Listar artículos
        System.out.println("\n5. Listando artículos disponibles...");
        ejecutarComando(serviceLocator, "ARTICULO:LISTAR");
        
        // 6. Agregar al carrito
        System.out.println("\n6. Agregando artículos al carrito...");
        ejecutarComando(serviceLocator, "CARRITO:AGREGAR:usuarioId=1,articuloId=1,cantidad=2");
        ejecutarComando(serviceLocator, "CARRITO:AGREGAR:usuarioId=1,articuloId=2,cantidad=1");
        
        // 7. Ver carrito
        System.out.println("\n7. Viendo carrito...");
        ejecutarComando(serviceLocator, "CARRITO:VER:usuarioId=1");
        
        // 8. Finalizar compra
        System.out.println("\n8. Finalizando compra...");
        ejecutarComando(serviceLocator, "CARRITO:FINALIZAR:usuarioId=1");
        
        // 9. Ver historial
        System.out.println("\n9. Viendo historial de compras...");
        ejecutarComando(serviceLocator, "COMPRA:HISTORIAL:usuarioId=1");
        
        // 10. Ver detalle de compra
        System.out.println("\n10. Viendo detalle de la compra...");
        ejecutarComando(serviceLocator, "COMPRA:DETALLE:compraId=1");
        
        // 11. Ver saldo final
        System.out.println("\n11. Consultando saldo final...");
        ejecutarComando(serviceLocator, "USUARIO:SALDO_CONSULTAR:usuarioId=1");
        
        // 12. Ver stock actualizado
        System.out.println("\n12. Verificando stock actualizado...");
        ejecutarComando(serviceLocator, "ARTICULO:LISTAR");
    }
    
    private static void ejecutarComando(ServiceLocator serviceLocator, String comando) {
        System.out.println("  > " + comando);
        
        // Parsear comando
        Solicitud solicitud = Parser.parsear(comando);
        if (solicitud == null) {
            System.out.println("    ERROR: Formato de comando inválido");
            return;
        }
        
        // Obtener servicio
        IServicio servicio = serviceLocator.obtenerServicio(solicitud.getRecurso());
        if (servicio == null) {
            System.out.println("    ERROR: Recurso no encontrado: " + solicitud.getRecurso());
            return;
        }
        
        // Ejecutar
        String respuesta = servicio.ejecutar(solicitud);
        System.out.println("    " + respuesta.replace("\n", "\n    "));
    }
}
