package vistas;

import cliente.ClienteConexion;
import javax.swing.*;
import java.awt.*;

/**
 * Panel del Carrito de Compras
 */
public class PanelCarrito extends JPanel {
    
    private ClienteConexion conexion;
    private int usuarioId;
    
    private JTextArea txtCarrito;
    private JLabel lblTotal;
    private JButton btnRefrescar;
    private JButton btnVaciar;
    private JButton btnFinalizar;
    
    public PanelCarrito(ClienteConexion conexion, int usuarioId) {
        this.conexion = conexion;
        this.usuarioId = usuarioId;
        
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        
        initComponents();
        refrescar();
    }
    
    private void initComponents() {
        // Panel superior con título
        JPanel panelSuperior = new JPanel(new BorderLayout());
        JLabel lblTitulo = new JLabel("Tu Carrito de Compras");
        lblTitulo.setFont(new Font("Arial", Font.BOLD, 18));
        panelSuperior.add(lblTitulo, BorderLayout.WEST);
        
        btnRefrescar = new JButton("Refrescar");
        btnRefrescar.addActionListener(e -> refrescar());
        panelSuperior.add(btnRefrescar, BorderLayout.EAST);
        
        add(panelSuperior, BorderLayout.NORTH);
        
        // Área de texto con el contenido del carrito
        txtCarrito = new JTextArea();
        txtCarrito.setEditable(false);
        txtCarrito.setFont(new Font("Monospaced", Font.PLAIN, 12));
        txtCarrito.setMargin(new Insets(10, 10, 10, 10));
        
        JScrollPane scrollPane = new JScrollPane(txtCarrito);
        scrollPane.setBorder(BorderFactory.createTitledBorder("Items en el carrito"));
        add(scrollPane, BorderLayout.CENTER);
        
        // Panel inferior con total y botones
        JPanel panelInferior = new JPanel(new BorderLayout(10, 10));
        
        // Total
        lblTotal = new JLabel("TOTAL: $0.00");
        lblTotal.setFont(new Font("Arial", Font.BOLD, 16));
        lblTotal.setHorizontalAlignment(SwingConstants.RIGHT);
        panelInferior.add(lblTotal, BorderLayout.NORTH);
        
        // Botones
        JPanel panelBotones = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        
        btnVaciar = new JButton("Vaciar Carrito");
        btnVaciar.addActionListener(e -> vaciarCarrito());
        panelBotones.add(btnVaciar);
        
        btnFinalizar = new JButton("Finalizar Compra");
        btnFinalizar.setBackground(new Color(46, 204, 113));
        btnFinalizar.setForeground(Color.WHITE);
        btnFinalizar.setFont(new Font("Arial", Font.BOLD, 12));
        btnFinalizar.addActionListener(e -> finalizarCompra());
        panelBotones.add(btnFinalizar);
        
        panelInferior.add(panelBotones, BorderLayout.SOUTH);
        
        add(panelInferior, BorderLayout.SOUTH);
    }
    
    public void refrescar() {
        SwingWorker<String, Void> worker = new SwingWorker<String, Void>() {
            @Override
            protected String doInBackground() throws Exception {
                return conexion.enviarComando("CARRITO:VER");
            }
            
            @Override
            protected void done() {
                try {
                    String respuesta = get();
                    mostrarCarrito(respuesta);
                } catch (Exception e) {
                    JOptionPane.showMessageDialog(PanelCarrito.this,
                            "Error al cargar carrito: " + e.getMessage(),
                            "Error", JOptionPane.ERROR_MESSAGE);
                }
            }
        };
        worker.execute();
    }
    
    private void mostrarCarrito(String respuesta) {
        if (respuesta.startsWith("INFO:")) {
            txtCarrito.setText("El carrito está vacío.\n\nVe a la pestaña 'Artículos' para agregar productos.");
            lblTotal.setText("TOTAL: $0.00");
            btnVaciar.setEnabled(false);
            btnFinalizar.setEnabled(false);
            return;
        }
        
        if (!respuesta.startsWith("OK:")) {
            txtCarrito.setText(respuesta);
            lblTotal.setText("TOTAL: $0.00");
            btnVaciar.setEnabled(false);
            btnFinalizar.setEnabled(false);
            return;
        }
        
        // Parsear respuesta
        String[] lineas = respuesta.split("\n");
        StringBuilder contenido = new StringBuilder();
        String total = "$0.00";
        
        for (int i = 1; i < lineas.length; i++) {
            String linea = lineas[i].trim();
            if (linea.startsWith("TOTAL:")) {
                total = linea.substring(7).trim();
            } else if (!linea.isEmpty()) {
                // Formato: Mouse|Cant:2|Precio:$5000,00|Subtotal:$10000,00
                String[] partes = linea.split("\\|");
                if (partes.length >= 4) {
                    String nombre = partes[0];
                    String cantidad = partes[1].replace("Cant:", "");
                    String precio = partes[2].replace("Precio:", "");
                    String subtotal = partes[3].replace("Subtotal:", "");
                    
                    contenido.append(String.format("%-30s x%3s  %12s  =  %12s\n",
                            nombre, cantidad, precio, subtotal));
                }
            }
        }
        
        txtCarrito.setText(contenido.toString());
        lblTotal.setText("TOTAL: " + total);
        btnVaciar.setEnabled(true);
        btnFinalizar.setEnabled(true);
    }
    
    private void vaciarCarrito() {
        int opcion = JOptionPane.showConfirmDialog(this,
                "¿Estás seguro de vaciar el carrito?",
                "Confirmar",
                JOptionPane.YES_NO_OPTION);
        
        if (opcion == JOptionPane.YES_OPTION) {
            SwingWorker<String, Void> worker = new SwingWorker<String, Void>() {
                @Override
                protected String doInBackground() throws Exception {
                    return conexion.enviarComando("CARRITO:VACIAR");
                }
                
                @Override
                protected void done() {
                    try {
                        String respuesta = get();
                        if (respuesta.startsWith("OK:")) {
                            JOptionPane.showMessageDialog(PanelCarrito.this,
                                    "Carrito vaciado", "Éxito", JOptionPane.INFORMATION_MESSAGE);
                            refrescar();
                        } else {
                            JOptionPane.showMessageDialog(PanelCarrito.this,
                                    respuesta, "Error", JOptionPane.ERROR_MESSAGE);
                        }
                    } catch (Exception e) {
                        JOptionPane.showMessageDialog(PanelCarrito.this,
                                "Error: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
                    }
                }
            };
            worker.execute();
        }
    }
    
    private void finalizarCompra() {
        int opcion = JOptionPane.showConfirmDialog(this,
                "¿Confirmas la compra?\n\nSe descontará el monto de tu saldo.",
                "Confirmar Compra",
                JOptionPane.YES_NO_OPTION);
        
        if (opcion == JOptionPane.YES_OPTION) {
            SwingWorker<String, Void> worker = new SwingWorker<String, Void>() {
                @Override
                protected String doInBackground() throws Exception {
                    return conexion.enviarComando("CARRITO:FINALIZAR");
                }
                
                @Override
                protected void done() {
                    try {
                        String respuesta = get();
                        if (respuesta.startsWith("OK:")) {
                            JOptionPane.showMessageDialog(PanelCarrito.this,
                                    "¡Compra realizada con éxito!\n\n" + respuesta,
                                    "Éxito", JOptionPane.INFORMATION_MESSAGE);
                            refrescar();
                        } else {
                            JOptionPane.showMessageDialog(PanelCarrito.this,
                                    respuesta, "Error", JOptionPane.ERROR_MESSAGE);
                        }
                    } catch (Exception e) {
                        JOptionPane.showMessageDialog(PanelCarrito.this,
                                "Error: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
                    }
                }
            };
            worker.execute();
        }
    }
}