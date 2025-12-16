package vistas;

import cliente.ClienteConexion;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;

/**
 * Panel de Historial de Compras
 */
public class PanelHistorial extends JPanel {
    
    private ClienteConexion conexion;
    private int usuarioId;
    private String tipoUsuario;
    
    private JTable tablaHistorial;
    private DefaultTableModel modeloTabla;
    private JButton btnRefrescar;
    private JButton btnVerDetalle;
    private JTextArea txtDetalle;
    
    public PanelHistorial(ClienteConexion conexion, int usuarioId, String tipoUsuario) {
        this.conexion = conexion;
        this.usuarioId = usuarioId;
        this.tipoUsuario = tipoUsuario;
        
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        
        initComponents();
        refrescar();
    }
    
    private void initComponents() {
        // Panel superior
        JPanel panelSuperior = new JPanel(new BorderLayout());
        
        JLabel lblTitulo = new JLabel("Historial de Compras");
        lblTitulo.setFont(new Font("Arial", Font.BOLD, 18));
        panelSuperior.add(lblTitulo, BorderLayout.WEST);
        
        JPanel panelBotones = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        btnRefrescar = new JButton("Refrescar");
        btnRefrescar.addActionListener(e -> refrescar());
        panelBotones.add(btnRefrescar);
        
        btnVerDetalle = new JButton("Ver Detalle");
        btnVerDetalle.addActionListener(e -> verDetalle());
        panelBotones.add(btnVerDetalle);
        
        panelSuperior.add(panelBotones, BorderLayout.EAST);
        add(panelSuperior, BorderLayout.NORTH);
        
        // Split pane con tabla y detalle
        JSplitPane splitPane = new JSplitPane(JSplitPane.VERTICAL_SPLIT);
        splitPane.setResizeWeight(0.6);
        
        // Tabla de compras
        String[] columnas = {"ID Compra", "Usuario ID", "Total", "Fecha", "Items"};
        modeloTabla = new DefaultTableModel(columnas, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        
        tablaHistorial = new JTable(modeloTabla);
        tablaHistorial.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        JScrollPane scrollTabla = new JScrollPane(tablaHistorial);
        scrollTabla.setBorder(BorderFactory.createTitledBorder("Compras realizadas"));
        splitPane.setTopComponent(scrollTabla);
        
        // Área de detalle
        txtDetalle = new JTextArea();
        txtDetalle.setEditable(false);
        txtDetalle.setFont(new Font("Monospaced", Font.PLAIN, 12));
        txtDetalle.setMargin(new Insets(10, 10, 10, 10));
        JScrollPane scrollDetalle = new JScrollPane(txtDetalle);
        scrollDetalle.setBorder(BorderFactory.createTitledBorder("Detalle de la compra"));
        splitPane.setBottomComponent(scrollDetalle);
        
        add(splitPane, BorderLayout.CENTER);
    }
    
    public void refrescar() {
        SwingWorker<String, Void> worker = new SwingWorker<String, Void>() {
            @Override
            protected String doInBackground() throws Exception {
                return conexion.enviarComando("COMPRA:HISTORIAL");
            }
            
            @Override
            protected void done() {
                try {
                    String respuesta = get();
                    mostrarHistorial(respuesta);
                } catch (Exception e) {
                    JOptionPane.showMessageDialog(PanelHistorial.this,
                            "Error al cargar historial: " + e.getMessage(),
                            "Error", JOptionPane.ERROR_MESSAGE);
                }
            }
        };
        worker.execute();
    }
    
    private void mostrarHistorial(String respuesta) {
        modeloTabla.setRowCount(0);
        txtDetalle.setText("");
        
        if (respuesta.startsWith("INFO:")) {
            txtDetalle.setText("No hay compras registradas.");
            return;
        }
        
        if (!respuesta.startsWith("OK:")) {
            txtDetalle.setText(respuesta);
            return;
        }
        
        // Parsear respuesta
        String[] lineas = respuesta.split("\n");
        for (int i = 1; i < lineas.length; i++) {
            String linea = lineas[i].trim();
            if (linea.isEmpty()) continue;
            
            // Formato: ID:1|Usuario:1|Total:$18000,00|Fecha:12/11/2025 21:45|Items:2
            String[] partes = linea.split("\\|");
            if (partes.length >= 5) {
                String id = partes[0].replace("ID:", "");
                String usuario = partes[1].replace("Usuario:", "");
                String total = partes[2].replace("Total:", "");
                String fecha = partes[3].replace("Fecha:", "");
                String items = partes[4].replace("Items:", "");
                
                modeloTabla.addRow(new Object[]{id, usuario, total, fecha, items});
            }
        }
    }
    
    private void verDetalle() {
        int filaSeleccionada = tablaHistorial.getSelectedRow();
        if (filaSeleccionada == -1) {
            JOptionPane.showMessageDialog(this, 
                    "Selecciona una compra", "Aviso", JOptionPane.WARNING_MESSAGE);
            return;
        }
        
        String compraId = modeloTabla.getValueAt(filaSeleccionada, 0).toString();
        
        SwingWorker<String, Void> worker = new SwingWorker<String, Void>() {
            @Override
            protected String doInBackground() throws Exception {
                return conexion.enviarComando("COMPRA:DETALLE:compraId=" + compraId);
            }
            
            @Override
            protected void done() {
                try {
                    String respuesta = get();
                    mostrarDetalle(respuesta);
                } catch (Exception e) {
                    JOptionPane.showMessageDialog(PanelHistorial.this,
                            "Error al cargar detalle: " + e.getMessage(),
                            "Error", JOptionPane.ERROR_MESSAGE);
                }
            }
        };
        worker.execute();
    }
    
    private void mostrarDetalle(String respuesta) {
        if (!respuesta.startsWith("OK:")) {
            txtDetalle.setText(respuesta);
            return;
        }
        
        // Formatear el detalle
        StringBuilder detalle = new StringBuilder();
        String[] lineas = respuesta.split("\n");
        
        for (int i = 0; i < lineas.length; i++) {
            String linea = lineas[i];
            
            if (i == 0) {
                detalle.append(linea.replace("OK: ", "")).append("\n");
                detalle.append("═".repeat(60)).append("\n");
            } else if (linea.startsWith("Items:")) {
                detalle.append("\n").append(linea).append("\n");
                detalle.append("─".repeat(60)).append("\n");
            } else if (linea.startsWith("TOTAL:")) {
                detalle.append("─".repeat(60)).append("\n");
                detalle.append(linea).append("\n");
            } else {
                detalle.append(linea).append("\n");
            }
        }
        
        txtDetalle.setText(detalle.toString());
        txtDetalle.setCaretPosition(0);
    }
}