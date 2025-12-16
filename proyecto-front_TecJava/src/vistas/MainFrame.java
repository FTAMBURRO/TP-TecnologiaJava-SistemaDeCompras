package vistas;

import cliente.ClienteConexion;
import javax.swing.*;
import java.awt.*;

/* Ventana Principal con navegación por pestañas*/ 
public class MainFrame extends JFrame {
    
    private ClienteConexion conexion;
    private int usuarioId;
    private String nombreUsuario;
    private String tipoUsuario;
    
    private JTabbedPane tabbedPane;
    private PanelArticulos panelArticulos;
    private PanelCarrito panelCarrito;
    private PanelHistorial panelHistorial;
    private PanelSaldo panelSaldo;
    private PanelAdminArticulos panelAdmin;
    
    public MainFrame(ClienteConexion conexion, int usuarioId, String nombreUsuario, String tipoUsuario) {
        this.conexion = conexion;
        this.usuarioId = usuarioId;
        this.nombreUsuario = nombreUsuario;
        this.tipoUsuario = tipoUsuario;
        
        setTitle("Sistema de Gestión - " + nombreUsuario + " (" + tipoUsuario + ")");
        setSize(900, 600);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        
        initComponents();
        
        // Al cerrar, desconectar
        addWindowListener(new java.awt.event.WindowAdapter() {
            @Override
            public void windowClosing(java.awt.event.WindowEvent e) {
                conexion.enviarComando("SALIR");
                conexion.desconectar();
            }
        });
    }
    
    private void initComponents() {
        // Panel superior con info del usuario
        JPanel panelSuperior = new JPanel(new BorderLayout());
        panelSuperior.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        panelSuperior.setBackground(new Color(52, 73, 94));
        
        JLabel lblBienvenida = new JLabel("Bienvenido, " + nombreUsuario + " (" + tipoUsuario + ")");
        lblBienvenida.setFont(new Font("Arial", Font.BOLD, 16));
        lblBienvenida.setForeground(Color.WHITE);
        panelSuperior.add(lblBienvenida, BorderLayout.WEST);
        
        JButton btnSalir = new JButton("Cerrar Sesión");
        btnSalir.addActionListener(e -> cerrarSesion());
        panelSuperior.add(btnSalir, BorderLayout.EAST);
        
        add(panelSuperior, BorderLayout.NORTH);
        
        // Debug: imprimir tipo de usuario
        System.out.println("DEBUG - Tipo usuario recibido: '" + tipoUsuario + "'");
        System.out.println("DEBUG - ¿Es EMPLEADO?: " + "EMPLEADO".equals(tipoUsuario));
        
        // Pestañas
        tabbedPane = new JTabbedPane();
        
        // Panel de Artículos
        panelArticulos = new PanelArticulos(conexion, usuarioId, tipoUsuario);
        tabbedPane.addTab("Artículos", new ImageIcon(), panelArticulos, "Ver y gestionar artículos");
        
        // Panel de Carrito
        panelCarrito = new PanelCarrito(conexion, usuarioId);
        tabbedPane.addTab("Carrito", new ImageIcon(), panelCarrito, "Tu carrito de compras");
        
        // Panel de Historial
        panelHistorial = new PanelHistorial(conexion, usuarioId, tipoUsuario);
        tabbedPane.addTab("Historial", new ImageIcon(), panelHistorial, "Historial de compras");
        
        // Panel de Saldo
        panelSaldo = new PanelSaldo(conexion, usuarioId);
        tabbedPane.addTab("Saldo", new ImageIcon(), panelSaldo, "Gestionar tu saldo");
        
        // Panel de Administración (solo para empleados)
        if ("EMPLEADO".equals(tipoUsuario)) {
            panelAdmin = new PanelAdminArticulos(conexion);
            tabbedPane.addTab("⚙️ Administración", new ImageIcon(), panelAdmin, "ABM de artículos (Solo empleados)");
        }
        
        add(tabbedPane, BorderLayout.CENTER);
        
        // Listener para refrescar al cambiar de pestaña
        tabbedPane.addChangeListener(e -> {
            Component comp = tabbedPane.getSelectedComponent();
            if (comp == panelArticulos) {
                panelArticulos.refrescar();
            } else if (comp == panelCarrito) {
                panelCarrito.refrescar();
            } else if (comp == panelHistorial) {
                panelHistorial.refrescar();
            } else if (comp == panelSaldo) {
                panelSaldo.refrescar();
            } else if (panelAdmin != null && comp == panelAdmin) {
                panelAdmin.refrescar();
            }
        });
    }
    
    private void cerrarSesion() {
        int opcion = JOptionPane.showConfirmDialog(this,
                "¿Estás seguro de cerrar sesión?",
                "Confirmar",
                JOptionPane.YES_NO_OPTION);
        
        if (opcion == JOptionPane.YES_OPTION) {
            conexion.enviarComando("SALIR");
            conexion.desconectar();
            
            // Volver al login
            SwingUtilities.invokeLater(() -> {
                LoginFrame loginFrame = new LoginFrame();
                loginFrame.setVisible(true);
                dispose();
            });
        }
    }
}
