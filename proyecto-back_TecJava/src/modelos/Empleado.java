package modelos;

/* Usuario tipo Empleado
 * Los empleados tienen acceso completo al sistema:
  - ABM de artículos
  - Gestión de stock
  - Ver historial de todas las ventas
  - Todas las funciones de Cliente*/


public class Empleado extends Usuario {
    
    public Empleado(int id, String nombreUsuario, String contrasena) {
        super(id, nombreUsuario, contrasena, TipoUsuario.EMPLEADO);
    }
}
