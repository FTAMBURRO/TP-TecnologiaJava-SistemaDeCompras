package validadores;

/* * Validador para credenciales de usuario */
public class ValidadorCredenciales {
    
    // Constantes de configuración
    private static final int MIN_LONGITUD_USUARIO = 3;
    private static final int MAX_LONGITUD_USUARIO = 20;
    private static final int MIN_LONGITUD_CONTRASENA = 4;
    private static final int MAX_LONGITUD_CONTRASENA = 50;
    
    /**
     * Valida formato de nombre de usuario
     * Debe tener entre 3 y 20 caracteres
     * Solo puede contener letras, números y guión bajo
     */
    public static boolean validarNombreUsuario(String nombreUsuario) {
        if (!ValidadorString.validarRangoLongitud(nombreUsuario, 
            MIN_LONGITUD_USUARIO, MAX_LONGITUD_USUARIO)) {
            return false;
        }
        // Solo letras, números y guión bajo
        return nombreUsuario.matches("^[a-zA-Z0-9_]+$");
    }
    
    /**
     * Valida formato de contraseña
     * Debe tener entre 4 y 50 caracteres
     */
    public static boolean validarContrasena(String contrasena) {
        return ValidadorString.validarRangoLongitud(contrasena, 
                MIN_LONGITUD_CONTRASENA, MAX_LONGITUD_CONTRASENA);
    }
    
    /**
     * Valida ambas credenciales (usuario y contraseña)
     */
    public static boolean validarCredenciales(String nombreUsuario, String contrasena) {
        return validarNombreUsuario(nombreUsuario) && validarContrasena(contrasena);
    }
    
    /**
     * Obtiene mensaje de error para nombre de usuario inválido
     */
    public static String obtenerMensajeErrorUsuario() {
        return "El nombre de usuario debe tener entre " + MIN_LONGITUD_USUARIO + 
               " y " + MAX_LONGITUD_USUARIO + " caracteres y solo contener letras, números y guión bajo";
    }
    
    /**
     * Obtiene mensaje de error para contraseña inválida
     */
    public static String obtenerMensajeErrorContrasena() {
        return "La contraseña debe tener entre " + MIN_LONGITUD_CONTRASENA + 
               " y " + MAX_LONGITUD_CONTRASENA + " caracteres";
    }
    
    /**
     * Obtiene la longitud mínima permitida para usuario
     */
    public static int getMinLongitudUsuario() {
        return MIN_LONGITUD_USUARIO;
    }
    
    /**
     * Obtiene la longitud máxima permitida para usuario
     */
    public static int getMaxLongitudUsuario() {
        return MAX_LONGITUD_USUARIO;
    }
    
    /**
     * Obtiene la longitud mínima permitida para contraseña
     */
    public static int getMinLongitudContrasena() {
        return MIN_LONGITUD_CONTRASENA;
    }
}
