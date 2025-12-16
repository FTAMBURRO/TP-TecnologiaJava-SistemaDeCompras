package validadores;

/**
 * Validador para datos numéricos
 */
public class ValidadorNumero {
    
    /**
     * Valida que un número entero sea positivo (mayor a 0)
     */
    public static boolean validarPositivo(int numero) {
        return numero > 0;
    }
    
    /**
     * Valida que un número double sea positivo (mayor a 0)
     */
    public static boolean validarPositivo(double numero) {
        return numero > 0;
    }
    
    /**
     * Valida que un número entero esté en un rango específico (inclusive)
     */
    public static boolean validarRango(int numero, int min, int max) {
        return numero >= min && numero <= max;
    }
    
    /**
     * Valida que un número double esté en un rango específico (inclusive)
     */
    public static boolean validarRango(double numero, double min, double max) {
        return numero >= min && numero <= max;
    }
    
    /**
     * Valida que un número entero sea mayor o igual a cero
     */
    public static boolean validarNoNegativo(int numero) {
        return numero >= 0;
    }
    
    /**
     * Valida que un número double sea mayor o igual a cero
     */
    public static boolean validarNoNegativo(double numero) {
        return numero >= 0;
    }
    
    /**
     * Valida formato de precio (debe ser positivo y máximo 2 decimales)
     */
    public static boolean validarPrecio(double precio) {
        if (precio <= 0) return false;
        
        // Verificar que tenga máximo 2 decimales
        String precioStr = String.format("%.10f", precio);
        int puntoIndex = precioStr.indexOf('.');
        if (puntoIndex == -1) return true;
        
        String decimales = precioStr.substring(puntoIndex + 1).replaceAll("0+$", "");
        return decimales.length() <= 2;
    }
    
    /**
     * Valida que un stock sea válido (mayor o igual a 0)
     */
    public static boolean validarStock(int stock) {
        return validarNoNegativo(stock);
    }
}