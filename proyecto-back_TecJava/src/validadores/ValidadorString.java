package validadores;

/**
 * Validador para datos tipo String
 */
public class ValidadorString {
    
    /**
     * Valida que un string no sea null ni vacío
     */
    public static boolean validarNoVacio(String texto) {
        return texto != null && !texto.trim().isEmpty();
    }
    
    /**
     * Valida longitud mínima de un string
     */
    public static boolean validarLongitudMinima(String texto, int min) {
        return validarNoVacio(texto) && texto.length() >= min;
    }
    
    /**
     * Valida longitud máxima de un string
     */
    public static boolean validarLongitudMaxima(String texto, int max) {
        return texto != null && texto.length() <= max;
    }
    
    /**
     * Valida que el string esté dentro de un rango de longitud
     */
    public static boolean validarRangoLongitud(String texto, int min, int max) {
        return validarLongitudMinima(texto, min) && validarLongitudMaxima(texto, max);
    }
    
    /**
     * Valida que un string contenga solo letras y espacios
     */
    public static boolean validarSoloLetras(String texto) {
        if (!validarNoVacio(texto)) return false;
        return texto.matches("^[a-zA-ZáéíóúÁÉÍÓÚñÑ ]+$");
    }
    
    /**
     * Valida que un string contenga solo letras, números y espacios
     */
    public static boolean validarAlfanumerico(String texto) {
        if (!validarNoVacio(texto)) return false;
        return texto.matches("^[a-zA-Z0-9áéíóúÁÉÍÓÚñÑ ]+$");
    }
}