import validadores.*;

public class TestValidadores {

    public static void main(String[] args) {
        System.out.println("=== PRUEBA DE VALIDADORES ===\n");
        
        probarValidadorString();
        probarValidadorNumero();
        probarValidadorCredenciales();
    }
    
    private static void probarValidadorString() {
        System.out.println("--- 1. VALIDADOR STRING ---");
        
        // Validar no vacío
        System.out.println("String vacío '' válido: " + 
            ValidadorString.validarNoVacio(""));
        System.out.println("String 'Hola' válido: " + 
            ValidadorString.validarNoVacio("Hola"));
        System.out.println("String null válido: " + 
            ValidadorString.validarNoVacio(null));
        System.out.println("String '   ' (espacios) válido: " + 
            ValidadorString.validarNoVacio("   "));
        
        // Validar longitud
        System.out.println("\nLongitud mínima 5 para 'Hola': " + 
            ValidadorString.validarLongitudMinima("Hola", 5));
        System.out.println("Longitud mínima 3 para 'Hola': " + 
            ValidadorString.validarLongitudMinima("Hola", 3));
        
        System.out.println("\nRango 3-10 para 'Hola': " + 
            ValidadorString.validarRangoLongitud("Hola", 3, 10));
        System.out.println("Rango 5-10 para 'Hola': " + 
            ValidadorString.validarRangoLongitud("Hola", 5, 10));
        
        // Validar solo letras
        System.out.println("\nSolo letras 'Juan Pérez': " + 
            ValidadorString.validarSoloLetras("Juan Pérez"));
        System.out.println("Solo letras 'Juan123': " + 
            ValidadorString.validarSoloLetras("Juan123"));
        
        // Validar alfanumérico
        System.out.println("\nAlfanumérico 'Producto123': " + 
            ValidadorString.validarAlfanumerico("Producto123"));
        System.out.println("Alfanumérico 'Producto@123': " + 
            ValidadorString.validarAlfanumerico("Producto@123"));
        
        System.out.println();
    }
    
    private static void probarValidadorNumero() {
        System.out.println("--- 2. VALIDADOR NÚMERO ---");
        
        // Validar positivo
        System.out.println("Número -5 positivo: " + 
            ValidadorNumero.validarPositivo(-5));
        System.out.println("Número 0 positivo: " + 
            ValidadorNumero.validarPositivo(0));
        System.out.println("Número 10 positivo: " + 
            ValidadorNumero.validarPositivo(10));
        
        // Validar no negativo
        System.out.println("\nNúmero -5 no negativo: " + 
            ValidadorNumero.validarNoNegativo(-5));
        System.out.println("Número 0 no negativo: " + 
            ValidadorNumero.validarNoNegativo(0));
        System.out.println("Número 5 no negativo: " + 
            ValidadorNumero.validarNoNegativo(5));
        
        // Validar rango
        System.out.println("\nNúmero 15 en rango [10-20]: " + 
            ValidadorNumero.validarRango(15, 10, 20));
        System.out.println("Número 25 en rango [10-20]: " + 
            ValidadorNumero.validarRango(25, 10, 20));
        
        // Validar precio
        System.out.println("\nPrecio 19.99 válido: " + 
            ValidadorNumero.validarPrecio(19.99));
        System.out.println("Precio 19.999 válido: " + 
            ValidadorNumero.validarPrecio(19.999));
        System.out.println("Precio -10 válido: " + 
            ValidadorNumero.validarPrecio(-10));
        System.out.println("Precio 100.5 válido: " + 
            ValidadorNumero.validarPrecio(100.5));
        
        // Validar stock
        System.out.println("\nStock 10 válido: " + 
            ValidadorNumero.validarStock(10));
        System.out.println("Stock 0 válido: " + 
            ValidadorNumero.validarStock(0));
        System.out.println("Stock -5 válido: " + 
            ValidadorNumero.validarStock(-5));
        
        System.out.println();
    }
    
    private static void probarValidadorCredenciales() {
        System.out.println("--- 3. VALIDADOR CREDENCIALES ---");
        
        // Validar nombre de usuario
        System.out.println("Usuario 'ab' válido: " + 
            ValidadorCredenciales.validarNombreUsuario("ab"));
        System.out.println("Usuario 'juan' válido: " + 
            ValidadorCredenciales.validarNombreUsuario("juan"));
        System.out.println("Usuario 'juan_123' válido: " + 
            ValidadorCredenciales.validarNombreUsuario("juan_123"));
        System.out.println("Usuario 'juan-123' válido: " + 
            ValidadorCredenciales.validarNombreUsuario("juan-123"));
        System.out.println("Usuario 'juan@123' válido: " + 
            ValidadorCredenciales.validarNombreUsuario("juan@123"));
        System.out.println("Usuario 'usuariodemasiadolargo123' válido: " + 
            ValidadorCredenciales.validarNombreUsuario("usuariodemasiadolargo123"));
        
        // Validar contraseña
        System.out.println("\nContraseña '123' válida: " + 
            ValidadorCredenciales.validarContrasena("123"));
        System.out.println("Contraseña 'pass' válida: " + 
            ValidadorCredenciales.validarContrasena("pass"));
        System.out.println("Contraseña 'miPass123!' válida: " + 
            ValidadorCredenciales.validarContrasena("miPass123!"));
        
        // Validar credenciales completas
        System.out.println("\nCredenciales (juan123, pass123) válidas: " + 
            ValidadorCredenciales.validarCredenciales("juan123", "pass123"));
        System.out.println("Credenciales (ju, pass123) válidas: " + 
            ValidadorCredenciales.validarCredenciales("ju", "pass123"));
        System.out.println("Credenciales (juan123, 123) válidas: " + 
            ValidadorCredenciales.validarCredenciales("juan123", "123"));
        
        // Mensajes de error
        System.out.println("\nMensaje error usuario: ");
        System.out.println("  " + ValidadorCredenciales.obtenerMensajeErrorUsuario());
        System.out.println("Mensaje error contraseña: ");
        System.out.println("  " + ValidadorCredenciales.obtenerMensajeErrorContrasena());
        
        System.out.println();
    }
}