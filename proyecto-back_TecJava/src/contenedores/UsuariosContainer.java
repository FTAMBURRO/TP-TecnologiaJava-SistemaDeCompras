package contenedores;

import modelos.Usuario;

/* Contenedor específico para Usuarios
 * Gestiona tanto Clientes como Empleados*/
public class UsuariosContainer extends ContenedorBase<Usuario> {
    
    /*** Busca un usuario por nombre de usuario
     * @return El usuario encontrado o null*/
    public Usuario buscarPorNombreUsuario(String nombreUsuario) {
        return elementos.values().stream()
            .filter(u -> u.getNombreUsuario().equals(nombreUsuario))
            .findFirst()
            .orElse(null);
    }
    
    /* Valida credenciales de usuario
     * @return El usuario si las credenciales son correctas, null si no */
    public Usuario validarCredenciales(String nombreUsuario, String contrasena) {
        Usuario usuario = buscarPorNombreUsuario(nombreUsuario);
        if (usuario != null && usuario.verificarContrasena(contrasena)) {
            return usuario;
        }
        return null;
    }
    
    /* Verifica si un nombre de usuario ya existe
     * @return true si ya existe */
    public boolean existeNombreUsuario(String nombreUsuario) {
        return buscarPorNombreUsuario(nombreUsuario) != null;
    }
    
    /* Registra un nuevo usuari
     * @return true si se registró exitosamente, false si el nombre ya existe */
    public boolean registrarUsuario(Usuario usuario) {
        if (existeNombreUsuario(usuario.getNombreUsuario())) {
            return false; // Nombre de usuario ya existe
        }
        return agregar(usuario.getId(), usuario);
    }
}