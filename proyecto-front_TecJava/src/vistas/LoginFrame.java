package vistas;

import cliente.ClienteConexion;
import javax.swing.*;
import java.awt.*;

/*Ventana de Login*/
//FUNCIÓN: Conectar al servidor y autenticar usuario
//1. Usuario ingresa host, puerto, usuario, contraseña
//2. Crea ClienteConexion y se conecta al servidor  
//3. Envía comando: USUARIO:LOGIN:usuario=X,contrasena=Y
//4. Si login OK → Abre MainFrame
//5. Si login falla → Muestra erro
public class LoginFrame extends JFrame {
    
    private JTextField txtUsuario;
    private JPasswordField txtContrasena;
    private JTextField txtHost;
    private JTextField txtPuerto;
    private JButton btnConectar;
    private JLabel lblEstado;
    
    private ClienteConexion conexion;
    
    public LoginFrame() {
        setTitle("Sistema de Gestión - Login");
        setSize(400, 300);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setResizable(false);
        
        initComponents();
    }
    
    private void initComponents() {
        JPanel panel = new JPanel();
        panel.setLayout(new GridBagLayout());
        panel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(5, 5, 5, 5);
        
        // Título
        JLabel lblTitulo = new JLabel("Sistema de Gestión", SwingConstants.CENTER);
        lblTitulo.setFont(new Font("Arial", Font.BOLD, 20));
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.gridwidth = 2;
        panel.add(lblTitulo, gbc);
        
        gbc.gridwidth = 1;
        
        // Host
        gbc.gridx = 0;
        gbc.gridy = 1;
        panel.add(new JLabel("Host:"), gbc);
        
        txtHost = new JTextField("localhost");
        gbc.gridx = 1;
        panel.add(txtHost, gbc);
        
        // Puerto
        gbc.gridx = 0;
        gbc.gridy = 2;
        panel.add(new JLabel("Puerto:"), gbc);
        
        txtPuerto = new JTextField("8080");
        gbc.gridx = 1;
        panel.add(txtPuerto, gbc);
        
        // Usuario
        gbc.gridx = 0;
        gbc.gridy = 3;
        panel.add(new JLabel("Usuario:"), gbc);
        
        txtUsuario = new JTextField();
        gbc.gridx = 1;
        panel.add(txtUsuario, gbc);
        
        // Contraseña
        gbc.gridx = 0;
        gbc.gridy = 4;
        panel.add(new JLabel("Contraseña:"), gbc);
        
        txtContrasena = new JPasswordField();
        gbc.gridx = 1;
        panel.add(txtContrasena, gbc);
        
        // Botón conectar
        btnConectar = new JButton("Conectar e Iniciar Sesión");
        btnConectar.setFont(new Font("Arial", Font.BOLD, 12));
        gbc.gridx = 0;
        gbc.gridy = 5;
        gbc.gridwidth = 2;
        panel.add(btnConectar, gbc);
        
        // Estado
        lblEstado = new JLabel("", SwingConstants.CENTER);
        lblEstado.setForeground(Color.BLUE);
        gbc.gridy = 6;
        panel.add(lblEstado, gbc);
        
        // Agregar panel al frame
        add(panel);
        
        // Eventos
        btnConectar.addActionListener(e -> conectarYLogin());
        
        // Enter en campos de texto
        txtUsuario.addActionListener(e -> txtContrasena.requestFocus());
        txtContrasena.addActionListener(e -> conectarYLogin());
    }
    
    private void conectarYLogin() {
        String host = txtHost.getText().trim();
        String puertoStr = txtPuerto.getText().trim();
        String usuario = txtUsuario.getText().trim();
        String contrasena = new String(txtContrasena.getPassword());
        
        // Validaciones
        if (host.isEmpty() || puertoStr.isEmpty() || usuario.isEmpty() || contrasena.isEmpty()) {
            lblEstado.setForeground(Color.RED);
            lblEstado.setText("Todos los campos son obligatorios");
            return;
        }
        
        int puerto;
        try {
            puerto = Integer.parseInt(puertoStr);
        } catch (NumberFormatException e) {
            lblEstado.setForeground(Color.RED);
            lblEstado.setText("Puerto inválido");
            return;
        }
        
        // Deshabilitar botón
        btnConectar.setEnabled(false);
        lblEstado.setForeground(Color.BLUE);
        lblEstado.setText("Conectando...");
        
        // Conectar en un thread separado para no bloquear la UI
        SwingWorker<String, Void> worker = new SwingWorker<String, Void>() {
            @Override
            protected String doInBackground() throws Exception {
                conexion = new ClienteConexion(host, puerto);
                
                if (!conexion.conectar()) {
                    return "ERROR: No se pudo conectar al servidor";
                }
                
                return conexion.login(usuario, contrasena);
            }
            
            @Override
            protected void done() {
                try {
                    String resultado = get();
                    
                    if (resultado.startsWith("OK:")) {
                        // Login exitoso
                        lblEstado.setForeground(Color.GREEN);
                        lblEstado.setText("¡Login exitoso!");
                        
                        // Parsear datos del usuario
                        String[] partes = resultado.split("\\|");
                        final int usuarioIdFinal = parseUsuarioId(partes);
                        final String nombreUsuarioFinal = parseNombreUsuario(partes, usuario);
                        final String tipoFinal = parseTipo(partes);
                        
                        // Abrir ventana principal
                        SwingUtilities.invokeLater(() -> {
                            MainFrame mainFrame = new MainFrame(conexion, usuarioIdFinal, nombreUsuarioFinal, tipoFinal);
                            mainFrame.setVisible(true);
                            dispose();
                        });
                        
                    } else {
                        // Login fallido
                        lblEstado.setForeground(Color.RED);
                        lblEstado.setText(resultado);
                        btnConectar.setEnabled(true);
                    }
                    
                } catch (Exception e) {
                    lblEstado.setForeground(Color.RED);
                    lblEstado.setText("Error: " + e.getMessage());
                    btnConectar.setEnabled(true);
                }
            }
        };
        
        worker.execute();
    }
    
    private int parseUsuarioId(String[] partes) {
        for (String parte : partes) {
            if (parte.startsWith("ID:")) {
                return Integer.parseInt(parte.substring(3));
            }
        }
        return 0;
    }
    
    private String parseNombreUsuario(String[] partes, String usuarioPorDefecto) {
        for (String parte : partes) {
            if (parte.startsWith("Usuario:")) {
                return parte.substring(8);
            }
        }
        return usuarioPorDefecto;
    }
    
    private String parseTipo(String[] partes) {
        for (String parte : partes) {
            if (parte.startsWith("Tipo:")) {
                return parte.substring(5);
            }
        }
        return "";
    }
    
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            LoginFrame frame = new LoginFrame();
            frame.setVisible(true);
        });
    }
}
