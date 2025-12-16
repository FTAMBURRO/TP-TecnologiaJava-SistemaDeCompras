package servidor;

import comunicacion.Comunicador;
import comunicacion.Parser;
import comunicacion.Solicitud;
import servicios.IServicio;
import servicios.ServiceLocator;
import contenedores.UsuariosContainer;
import modelos.Usuario;

/**
 * Session - Maneja el ciclo de vida de una conexión cliente-servidor
 * Implementa Runnable para ejecutarse en un hilo separado
 */
public class Session implements Runnable {
    
    private Comunicador comunicador;
    private ServiceLocator serviceLocator;
    private UsuariosContainer usuariosContainer;
    private Usuario usuarioAutenticado;
    private boolean activa;
    
    public Session(Comunicador comunicador, ServiceLocator serviceLocator, 
                   UsuariosContainer usuariosContainer) {
        this.comunicador = comunicador;
        this.serviceLocator = serviceLocator;
        this.usuariosContainer = usuariosContainer;
        this.activa = true;
        this.usuarioAutenticado = null;
    }
    
    @Override
    public void run() {
        try {
            // Mensaje de bienvenida
            comunicador.enviar("=== BIENVENIDO AL SISTEMA ===");
            comunicador.enviar("Por favor, inicie sesión.");
            
            // Solicitar autenticación
            if (!autenticar()) {
                comunicador.enviar("ERROR: Autenticación fallida. Cerrando conexión.");
                cerrarSesion();
                return;
            }
            
            // Mensajes después del login exitoso
            comunicador.enviar("Tipo de usuario: " + usuarioAutenticado.getTipo());
            comunicador.enviar("Escribe 'SALIR' para cerrar la sesión o 'AYUDA' para ver comandos.");
            
            // Loop principal de la sesión
            while (activa && comunicador.estaConectado()) {
                procesarComando();
            }
            
        } catch (Exception e) {
            System.err.println("Error en sesión: " + e.getMessage());
            e.printStackTrace();
        } finally {
            cerrarSesion();
        }
    }
    
    /**
     * Proceso de autenticación del usuario
     */
    private boolean autenticar() {
        int intentos = 0;
        final int MAX_INTENTOS = 3;
        
        while (intentos < MAX_INTENTOS) {
            comunicador.enviar("\nUsuario: ");
            String usuario = comunicador.recibir();
            
            if (usuario == null || usuario.trim().isEmpty()) {
                return false;
            }
            
            comunicador.enviar("Contraseña: ");
            String contrasena = comunicador.recibir();
            
            if (contrasena == null) {
                return false;
            }
            
            // Validar credenciales
            Usuario user = usuariosContainer.validarCredenciales(usuario.trim(), contrasena);
            
            if (user != null) {
                usuarioAutenticado = user;
                
                // Respuesta en formato parseable: OK: mensaje|ID:X|Usuario:Y|Tipo:Z|Saldo:W
                String respuesta = String.format("OK: Autenticación exitosa. Bienvenido %s|ID:%d|Usuario:%s|Tipo:%s|Saldo:%.2f",
                    user.getNombreUsuario(), user.getId(), user.getNombreUsuario(), 
                    user.getTipo(), user.getSaldo());
                comunicador.enviar(respuesta);
                return true;
            }
            
            intentos++;
            if (intentos < MAX_INTENTOS) {
                comunicador.enviar("ERROR: Credenciales incorrectas. Intento " + 
                                 intentos + " de " + MAX_INTENTOS);
            }
        }
        
        return false;
    }
    
    /**
     * Procesa un comando recibido del cliente
     */
    private void procesarComando() {
        comunicador.enviar("\n> ");
        String comando = comunicador.recibir();
        
        if (comando == null) {
            activa = false;
            return;
        }
        
        comando = comando.trim();
        
        // Comandos especiales
        if (comando.equalsIgnoreCase("SALIR")) {
            comunicador.enviar("OK: Cerrando sesión. ¡Hasta pronto!");
            activa = false;
            return;
        }
        
        if (comando.equalsIgnoreCase("AYUDA")) {
            mostrarAyuda();
            return;
        }
        
        if (comando.isEmpty()) {
            return;
        }
        
        // Parsear comando
        Solicitud solicitud = Parser.parsear(comando);
        
        if (solicitud == null) {
            comunicador.enviar("ERROR: Formato de comando inválido");
            comunicador.enviar("Formato: RECURSO:ACCION:parametros");
            return;
        }
        
        // Agregar usuarioId automáticamente a las solicitudes
        if (!solicitud.tieneParametro("usuarioId") && usuarioAutenticado != null) {
            solicitud.agregarParametro("usuarioId", String.valueOf(usuarioAutenticado.getId()));
        }
        
        // Verificar permisos (Clientes no pueden hacer ciertas operaciones)
        if (!verificarPermisos(solicitud)) {
            comunicador.enviar("ERROR: No tienes permisos para realizar esta operación");
            return;
        }
        
        // Obtener servicio
        IServicio servicio = serviceLocator.obtenerServicio(solicitud.getRecurso());
        
        if (servicio == null) {
            comunicador.enviar("ERROR: Recurso no encontrado: " + solicitud.getRecurso());
            return;
        }
        
        // Ejecutar comando
        String respuesta = servicio.ejecutar(solicitud);
        comunicador.enviar(respuesta);
    }
    
    /**
     * Verifica si el usuario tiene permisos para ejecutar la solicitud
     */
    private boolean verificarPermisos(Solicitud solicitud) {
        // Los empleados tienen acceso a todo
        if (usuarioAutenticado.getTipo() == Usuario.TipoUsuario.EMPLEADO) {
            return true;
        }
        
        // Los clientes tienen restricciones
        String recurso = solicitud.getRecurso();
        String accion = solicitud.getAccion();
        
        // Clientes NO pueden hacer ABM de artículos
        if ("ARTICULO".equals(recurso)) {
            if ("CREAR".equals(accion) || "EDITAR".equals(accion) || "ELIMINAR".equals(accion)) {
                return false;
            }
            if ("STOCK".equals(accion)) {
                String operacion = solicitud.obtenerParametro("operacion");
                if ("AGREGAR".equals(operacion) || "REDUCIR".equals(operacion)) {
                    return false;
                }
            }
        }
        
        // Clientes solo pueden ver su propio historial
        if ("COMPRA".equals(recurso) && "HISTORIAL".equals(accion)) {
            solicitud.agregarParametro("usuarioId", String.valueOf(usuarioAutenticado.getId()));
        }
        
        return true;
    }
    
    /**
     * Muestra ayuda sobre comandos disponibles
     */
    private void mostrarAyuda() {
        StringBuilder ayuda = new StringBuilder();
        ayuda.append("\n=== COMANDOS DISPONIBLES ===\n");
        ayuda.append("\nARTÍCULOS:\n");
        ayuda.append("  ARTICULO:LISTAR\n");
        ayuda.append("  ARTICULO:OBTENER:codigo=X\n");
        
        if (usuarioAutenticado.getTipo() == Usuario.TipoUsuario.EMPLEADO) {
            ayuda.append("  ARTICULO:CREAR:nombre=X,descripcion=Y,precio=Z,stock=W\n");
            ayuda.append("  ARTICULO:EDITAR:codigo=X,nombre=Y,descripcion=Z,precio=W\n");
            ayuda.append("  ARTICULO:ELIMINAR:codigo=X\n");
            ayuda.append("  ARTICULO:STOCK:codigo=X,operacion=AGREGAR,cantidad=Y\n");
        }
        
        ayuda.append("\nCARRITO:\n");
        ayuda.append("  CARRITO:AGREGAR:articuloId=X,cantidad=Y\n");
        ayuda.append("  CARRITO:VER\n");
        ayuda.append("  CARRITO:VACIAR\n");
        ayuda.append("  CARRITO:FINALIZAR\n");
        
        ayuda.append("\nSALDO:\n");
        ayuda.append("  USUARIO:SALDO_CONSULTAR\n");
        ayuda.append("  USUARIO:SALDO_AGREGAR:monto=X\n");
        ayuda.append("  USUARIO:SALDO_TRANSFERIR:destinoId=X,monto=Y\n");
        
        ayuda.append("\nCOMPRAS:\n");
        ayuda.append("  COMPRA:HISTORIAL\n");
        ayuda.append("  COMPRA:DETALLE:compraId=X\n");
        
        if (usuarioAutenticado.getTipo() == Usuario.TipoUsuario.EMPLEADO) {
            ayuda.append("  COMPRA:TOTAL_VENTAS\n");
        }
        
        ayuda.append("\nOTROS:\n");
        ayuda.append("  AYUDA - Muestra esta ayuda\n");
        ayuda.append("  SALIR - Cierra la sesión\n");
        
        comunicador.enviar(ayuda.toString());
    }
    
    /**
     * Cierra la sesión y libera recursos
     */
    private void cerrarSesion() {
        activa = false;
        if (comunicador != null) {
            comunicador.cerrar();
        }
        System.out.println("Sesión finalizada: " + 
            (usuarioAutenticado != null ? usuarioAutenticado.getNombreUsuario() : "No autenticado"));
    }
}