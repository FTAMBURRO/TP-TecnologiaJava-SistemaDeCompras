package vistas;

import cliente.ClienteConexion;
import javax.swing.*;
import java.awt.*;

/**
 * Panel de Gestión de Saldo
 */
public class PanelSaldo extends JPanel {
    
    private ClienteConexion conexion;
    private int usuarioId;
    
    private JLabel lblSaldoActual;
    private JTextField txtMontoAgregar;
    private JButton btnAgregarSaldo;
    private JButton btnRefrescar;
    
    public PanelSaldo(ClienteConexion conexion, int usuarioId) {
        this.conexion = conexion;
        this.usuarioId = usuarioId;
        
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        
        initComponents();
        refrescar();
    }
    
    private void initComponents() {
        // Panel central
        JPanel panelCentral = new JPanel();
        panelCentral.setLayout(new BoxLayout(panelCentral, BoxLayout.Y_AXIS));
        panelCentral.setBorder(BorderFactory.createEmptyBorder(50, 50, 50, 50));
        
        // Título
        JLabel lblTitulo = new JLabel("Gestión de Saldo");
        lblTitulo.setFont(new Font("Arial", Font.BOLD, 24));
        lblTitulo.setAlignmentX(Component.CENTER_ALIGNMENT);
        panelCentral.add(lblTitulo);
        
        panelCentral.add(Box.createVerticalStrut(30));
        
        // Saldo actual
        JPanel panelSaldo = new JPanel();
        panelSaldo.setLayout(new BoxLayout(panelSaldo, BoxLayout.Y_AXIS));
        panelSaldo.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(52, 152, 219), 3),
                BorderFactory.createEmptyBorder(30, 30, 30, 30)
        ));
        panelSaldo.setBackground(new Color(236, 240, 241));
        
        JLabel lblTextoSaldo = new JLabel("Tu saldo actual:");
        lblTextoSaldo.setFont(new Font("Arial", Font.PLAIN, 16));
        lblTextoSaldo.setAlignmentX(Component.CENTER_ALIGNMENT);
        panelSaldo.add(lblTextoSaldo);
        
        panelSaldo.add(Box.createVerticalStrut(10));
        
        lblSaldoActual = new JLabel("$0.00");
        lblSaldoActual.setFont(new Font("Arial", Font.BOLD, 36));
        lblSaldoActual.setForeground(new Color(46, 204, 113));
        lblSaldoActual.setAlignmentX(Component.CENTER_ALIGNMENT);
        panelSaldo.add(lblSaldoActual);
        
        panelSaldo.add(Box.createVerticalStrut(15));
        
        btnRefrescar = new JButton("Actualizar Saldo");
        btnRefrescar.setAlignmentX(Component.CENTER_ALIGNMENT);
        btnRefrescar.addActionListener(e -> refrescar());
        panelSaldo.add(btnRefrescar);
        
        panelCentral.add(panelSaldo);
        
        panelCentral.add(Box.createVerticalStrut(40));
        
        // Agregar saldo
        JPanel panelAgregar = new JPanel(new GridBagLayout());
        panelAgregar.setBorder(BorderFactory.createTitledBorder(
                BorderFactory.createLineBorder(new Color(155, 89, 182), 2),
                "Agregar Saldo",
                0, 0,
                new Font("Arial", Font.BOLD, 14)
        ));
        
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(10, 10, 10, 10);
        
        gbc.gridx = 0;
        gbc.gridy = 0;
        panelAgregar.add(new JLabel("Monto a agregar:"), gbc);
        
        txtMontoAgregar = new JTextField(15);
        txtMontoAgregar.setFont(new Font("Arial", Font.PLAIN, 14));
        gbc.gridx = 1;
        panelAgregar.add(txtMontoAgregar, gbc);
        
        btnAgregarSaldo = new JButton("Agregar Saldo");
        btnAgregarSaldo.setFont(new Font("Arial", Font.BOLD, 12));
        btnAgregarSaldo.setBackground(new Color(46, 204, 113));
        btnAgregarSaldo.setForeground(Color.WHITE);
        btnAgregarSaldo.addActionListener(e -> agregarSaldo());
        gbc.gridx = 0;
        gbc.gridy = 1;
        gbc.gridwidth = 2;
        panelAgregar.add(btnAgregarSaldo, gbc);
        
        // Agregar Enter key listener
        txtMontoAgregar.addActionListener(e -> agregarSaldo());
        
        panelCentral.add(panelAgregar);
        
        // Agregar todo al panel principal
        add(panelCentral, BorderLayout.CENTER);
        
        // Información
        JPanel panelInfo = new JPanel();
        panelInfo.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        JLabel lblInfo = new JLabel("<html><i>💡 Agrega saldo para poder realizar compras en el sistema.</i></html>");
        lblInfo.setForeground(Color.GRAY);
        panelInfo.add(lblInfo);
        add(panelInfo, BorderLayout.SOUTH);
    }
    
    public void refrescar() {
        SwingWorker<String, Void> worker = new SwingWorker<String, Void>() {
            @Override
            protected String doInBackground() throws Exception {
                return conexion.enviarComando("USUARIO:SALDO_CONSULTAR");
            }
            
            @Override
            protected void done() {
                try {
                    String respuesta = get();
                    mostrarSaldo(respuesta);
                } catch (Exception e) {
                    JOptionPane.showMessageDialog(PanelSaldo.this,
                            "Error al consultar saldo: " + e.getMessage(),
                            "Error", JOptionPane.ERROR_MESSAGE);
                }
            }
        };
        worker.execute();
    }
    
    private void mostrarSaldo(String respuesta) {
        if (respuesta.startsWith("OK:")) {
            // Formato: OK: Saldo actual: $82000,00
            String saldo = respuesta.substring(respuesta.indexOf("$"));
            lblSaldoActual.setText(saldo);
        } else {
            lblSaldoActual.setText("$0.00");
            JOptionPane.showMessageDialog(this, 
                    "Error al consultar saldo:\n" + respuesta, 
                    "Error", 
                    JOptionPane.ERROR_MESSAGE);
        }
    }
    
    private void agregarSaldo() {
        String montoStr = txtMontoAgregar.getText().trim();
        
        if (montoStr.isEmpty()) {
            JOptionPane.showMessageDialog(this, 
                    "Ingresa un monto", "Aviso", JOptionPane.WARNING_MESSAGE);
            return;
        }
        
        double monto;
        try {
            monto = Double.parseDouble(montoStr.replace(",", "."));
            if (monto <= 0) {
                JOptionPane.showMessageDialog(this, 
                        "El monto debe ser positivo", "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, 
                    "Monto inválido", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }
        
        SwingWorker<String, Void> worker = new SwingWorker<String, Void>() {
            @Override
            protected String doInBackground() throws Exception {
                return conexion.enviarComando("USUARIO:SALDO_AGREGAR:monto=" + monto);
            }
            
            @Override
            protected void done() {
                try {
                    String respuesta = get();
                    if (respuesta.startsWith("OK:")) {
                        JOptionPane.showMessageDialog(PanelSaldo.this,
                                "Saldo agregado exitosamente", "Éxito", JOptionPane.INFORMATION_MESSAGE);
                        txtMontoAgregar.setText("");
                        refrescar();
                    } else {
                        JOptionPane.showMessageDialog(PanelSaldo.this,
                                respuesta, "Error", JOptionPane.ERROR_MESSAGE);
                    }
                } catch (Exception e) {
                    JOptionPane.showMessageDialog(PanelSaldo.this,
                            "Error: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
                }
            }
        };
        worker.execute();
    }
}