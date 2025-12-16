package modelos;

/** Clase base abstracta para usuarios del sistema Los usuarios pueden ser CLIENTE o EMPLEADO
 * Gestiona autenticación, saldo y información básica */

public abstract class Usuario {
	
    protected int id;
    protected String nombreUsuario;
    protected String contrasena;
    protected double saldo;
    protected TipoUsuario tipo; // Rol: CLIENTE o EMPLEADO
    
    // Enum para los tipos de usuario
    public enum TipoUsuario {
        CLIENTE, EMPLEADO
    }
    
    public Usuario(int id, String nombreUsuario, String contrasena, TipoUsuario tipo) {
        this.id = id;
        this.nombreUsuario = nombreUsuario;
        this.contrasena = contrasena;
        this.saldo = 0.0;
        this.tipo = tipo;
    }
    
    // Getters y Setters
    public int getId() {
        return id;
    }
    
    public String getNombreUsuario() {
        return nombreUsuario;
    }
    
    public void setNombreUsuario(String nombreUsuario) {
        this.nombreUsuario = nombreUsuario;
    }
    
    public String getContrasena() {
        return contrasena;
    }
    
    public void setContrasena(String contrasena) {
        this.contrasena = contrasena;
    }
    
    public double getSaldo() {
        return saldo;
    }
    
    public void setSaldo(double saldo) {
        this.saldo = saldo;
    }
    
    public TipoUsuario getTipo() {
        return tipo;
    }
    
    // Métodos para gestionar el saldo
    public boolean agregarSaldo(double monto) {
        if (monto > 0) {
            this.saldo += monto;
            return true;
        }
        return false;
    }
    
    public boolean descontarSaldo(double monto) {
        if (this.saldo >= monto && monto > 0) {
            this.saldo -= monto;
            return true;
        }
        return false; // No hay suficiente saldo
    }
    
    // metodo para verificar la contraseña
    public boolean verificarContrasena(String contrasena) {
        return this.contrasena.equals(contrasena);
    }
    
    @Override
    public String toString() {
        return "Usuario [id=" + id + ", nombreUsuario=" + nombreUsuario + 
               ", tipo=" + tipo + ", saldo=" + saldo + "]";
    }
}