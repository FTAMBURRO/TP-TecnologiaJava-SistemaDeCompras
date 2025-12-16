package comunicacion;

/**
 * Parser - Convierte comandos en formato String a objetos Solicitud
 * 
 * PROTOCOLO DE COMANDOS:
 * Formato: RECURSO:ACCION:param1=valor1,param2=valor2,param3=valor3
 */
public class Parser {
    
    /**
     * Parsea un comando y lo convierte en una Solicitud
     * @param comando Comando en formato String
     * @return Solicitud parseada o null si hay error
     */
    public static Solicitud parsear(String comando) {
        if (comando == null || comando.trim().isEmpty()) {
            return null;
        }
        
        comando = comando.trim();
        String[] partes = comando.split(":", 3); // Máximo 3 partes
        
        if (partes.length < 2) {
            return null; // Formato inválido
        }
        
        String recurso = partes[0].trim();
        String accion = partes[1].trim();
        
        Solicitud solicitud = new Solicitud(recurso, accion);
        
        // Si hay parámetros, parsearlos
        if (partes.length == 3) {
            String parametrosStr = partes[2].trim();
            parsearParametros(solicitud, parametrosStr);
        }
        
        return solicitud;
    }
    
    /* * Parsea los parámetros y los agrega a la solicitud
     * Formato: param1=valor1,param2=valor2 */
    private static void parsearParametros(Solicitud solicitud, String parametrosStr) {
        if (parametrosStr.isEmpty()) {
            return;
        }
        
        // Dividir por comas
        String[] parametros = parametrosStr.split(",");
        
        for (String parametro : parametros) {
            parametro = parametro.trim();
            
            // Dividir por el primer '='
            int indexIgual = parametro.indexOf('=');
            if (indexIgual == -1) {
                continue; // Formato inválido, saltar
            }
            
            String clave = parametro.substring(0, indexIgual).trim();
            String valor = parametro.substring(indexIgual + 1).trim();
            
            if (!clave.isEmpty() && !valor.isEmpty()) {
                solicitud.agregarParametro(clave, valor);
            }
        }
    }
    
    /**
     * Valida si un comando tiene el formato básico correcto
     * @param comando Comando a validar
     * @return true si el formato es válido
     */
    public static boolean validarFormato(String comando) {
        if (comando == null || comando.trim().isEmpty()) {
            return false;
        }
        
        String[] partes = comando.split(":", 3);
        return partes.length >= 2;
    }
}
