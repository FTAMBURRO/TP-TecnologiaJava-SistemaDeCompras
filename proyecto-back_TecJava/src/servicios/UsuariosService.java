package servicios;

import comunicacion.Solicitud;
import contenedores.UsuariosContainer;
import modelos.Usuario;
import modelos.Cliente;
import modelos.Empleado;
import validadores.ValidadorCredenciales;
import validadores.ValidadorNumero;

/* Servicio para gestionar usuarios
 * Acciones: REGISTRAR, LOGIN, SALDO_CONSULTAR, SALDO_AGREGAR, SALDO_TRANSFERIR*/

public class UsuariosService implements IServicio {
    
    private UsuariosContainer usuariosContainer;
    private int contadorIdUsuarios;
    
    public UsuariosService(UsuariosContainer usuariosContainer) {
        this.usuariosContainer = usuariosContainer;
        this.contadorIdUsuarios = 1;
    }
    
    @Override
    public String obtenerNombreRecurso() {
        return "USUARIO";
    }
    
    @Override
    public String ejecutar(Solicitud solicitud) {
        String accion = solicitud.getAccion();
        
        switch (accion) {
            case "REGISTRAR":
                return registrar(solicitud);
            case "LOGIN":
                return login(solicitud);
            case "SALDO_CONSULTAR":
                return consultarSaldo(solicitud);
            case "SALDO_AGREGAR":
                return agregarSaldo(solicitud);
            case "SALDO_TRANSFERIR":
                return transferirSaldo(solicitud);
            case "LISTAR":
                return listar(solicitud);
            default:
                return "ERROR: Acción no reconocida: " + accion;
        }
    }
    
 // Crea nuevo usuario (Cliente o Empleado)
    private String registrar(Solicitud solicitud) {
        String nombreUsuario = solicitud.obtenerParametro("usuario");
        String contrasena = solicitud.obtenerParametro("contrasena");
        String tipo = solicitud.obtenerParametro("tipo"); // CLIENTE o EMPLEADO
        
        // Validaciones
        if (!ValidadorCredenciales.validarNombreUsuario(nombreUsuario)) {
            return "ERROR: " + ValidadorCredenciales.obtenerMensajeErrorUsuario();
        }
        if (!ValidadorCredenciales.validarContrasena(contrasena)) {
            return "ERROR: " + ValidadorCredenciales.obtenerMensajeErrorContrasena();
        }
        
        // Verificar si ya existe
        if (usuariosContainer.existeNombreUsuario(nombreUsuario)) {
            return "ERROR: El nombre de usuario ya está en uso";
        }
        
        // Crear usuario según tipo
        Usuario usuario;
        if ("EMPLEADO".equals(tipo)) {
            usuario = new Empleado(contadorIdUsuarios++, nombreUsuario, contrasena);
        } else {
            usuario = new Cliente(contadorIdUsuarios++, nombreUsuario, contrasena);
        }
        
        usuariosContainer.registrarUsuario(usuario);
        return "OK: Usuario registrado exitosamente con ID " + usuario.getId();
    }
    
 // Autentica usuario y devuelve sus datos
    private String login(Solicitud solicitud) {
        String nombreUsuario = solicitud.obtenerParametro("usuario");
        String contrasena = solicitud.obtenerParametro("contrasena");
        
        Usuario usuario = usuariosContainer.validarCredenciales(nombreUsuario, contrasena);
        if (usuario == null) {
            return "ERROR: Credenciales incorrectas";
        }
     // Devuelve todos los datos del usuario para la sesión
        return String.format("OK: Login exitoso|ID:%d|Usuario:%s|Tipo:%s|Saldo:%.2f", 
            usuario.getId(), usuario.getNombreUsuario(), 
            usuario.getTipo(), usuario.getSaldo());
    }
    
    private String consultarSaldo(Solicitud solicitud) {
        int usuarioId = solicitud.obtenerParametroInt("usuarioId");
        
        Usuario usuario = usuariosContainer.obtener(usuarioId);
        if (usuario == null) {
            return "ERROR: Usuario no encontrado";
        }
        
        return String.format("OK: Saldo actual: $%.2f", usuario.getSaldo());
    }
 // Agrega saldo a cuenta de usuario
    private String agregarSaldo(Solicitud solicitud) {
        int usuarioId = solicitud.obtenerParametroInt("usuarioId");
        double monto = solicitud.obtenerParametroDouble("monto");
        
        Usuario usuario = usuariosContainer.obtener(usuarioId);
        if (usuario == null) {
            return "ERROR: Usuario no encontrado";
        }
        
        if (!ValidadorNumero.validarPositivo(monto)) {
            return "ERROR: El monto debe ser positivo";
        }
        
        usuario.agregarSaldo(monto);
        return String.format("OK: Saldo agregado. Nuevo saldo: $%.2f", usuario.getSaldo());
    }
    
 // Transfiere saldo entre usuarios
    private String transferirSaldo(Solicitud solicitud) {
        int origenId = solicitud.obtenerParametroInt("origenId");
        int destinoId = solicitud.obtenerParametroInt("destinoId");
        double monto = solicitud.obtenerParametroDouble("monto");
        
        Usuario origen = usuariosContainer.obtener(origenId);
        Usuario destino = usuariosContainer.obtener(destinoId);
        
        if (origen == null || destino == null) {
            return "ERROR: Usuario no encontrado";
        }
        
        if (!ValidadorNumero.validarPositivo(monto)) {
            return "ERROR: El monto debe ser positivo";
        }
        
        if (origen.getSaldo() < monto) {
            return "ERROR: Saldo insuficiente";
        }
        
     // Realiza transferencia
        origen.descontarSaldo(monto);
        destino.agregarSaldo(monto);
        
        return String.format("OK: Transferencia exitosa. Tu saldo: $%.2f", origen.getSaldo());
    }
    
    private String listar(Solicitud solicitud) {
        if (usuariosContainer.cantidadElementos() == 0) {
            return "INFO: No hay usuarios registrados";
        }
        
        StringBuilder sb = new StringBuilder("OK: Usuarios:\n");
        for (Usuario u : usuariosContainer.obtenerTodos()) {
            sb.append(String.format("ID:%d|%s|Tipo:%s|Saldo:$%.2f\n", 
                u.getId(), u.getNombreUsuario(), u.getTipo(), u.getSaldo()));
        }
        return sb.toString();
    }
}
