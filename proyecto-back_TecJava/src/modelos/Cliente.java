package modelos;

/**
 * Usuario tipo Cliente
 Los clientes pueden:
  - Ver artículos
  - Agregar al carrito
  - Realizar compras
  - Ver su historial de compras
  - Gestionar su saldo*/


public class Cliente extends Usuario {
    
    public Cliente(int id, String nombreUsuario, String contrasena) {
    	// Llama al constructor padre estableciendo el tipo como CLIENTE
        super(id, nombreUsuario, contrasena, TipoUsuario.CLIENTE);
    }
}
