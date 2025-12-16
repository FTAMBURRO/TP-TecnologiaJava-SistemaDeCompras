package vistas;

import cliente.ClienteConexion;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;

//FUNCIÓN: Mostrar artículos disponibles para comprar
//ACCIONES:
//- Ver lista de productos con precios y stock
//- Seleccionar cantidad y agregar al carrito
//- COMANDO: ARTICULO:LISTAR, CARRITO:AGREGAR
public class PanelArticulos extends JPanel {
    
    private ClienteConexion conexion;
    private int usuarioId;
    private String tipoUsuario;
    
    private JTable tablaArticulos;
    private DefaultTableModel modeloTabla;
    private JButton btnRefrescar;
    private JButton btnAgregarCarrito;
    private JSpinner spinnerCantidad;
    
    public PanelArticulos(ClienteConexion conexion, int usuarioId, String tipoUsuario) {
        this.conexion = conexion;
        this.usuarioId = usuarioId;
        this.tipoUsuario = tipoUsuario;
        
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        
        initComponents();
        refrescar();
    }
    
    private void initComponents() {
        // Panel superior con botones
        JPanel panelSuperior = new JPanel(new FlowLayout(FlowLayout.LEFT));
        
        btnRefrescar = new JButton("Refrescar");
        btnRefrescar.addActionListener(e -> refrescar());
        panelSuperior.add(btnRefrescar);
        
        panelSuperior.add(new JLabel("  |  Cantidad:"));
        spinnerCantidad = new JSpinner(new SpinnerNumberModel(1, 1, 100, 1));
        spinnerCantidad.setPreferredSize(new Dimension(60, 25));
        panelSuperior.add(spinnerCantidad);
        
        btnAgregarCarrito = new JButton("Agregar al Carrito");
        btnAgregarCarrito.addActionListener(e -> agregarAlCarrito());
        panelSuperior.add(btnAgregarCarrito);
        
        add(panelSuperior, BorderLayout.NORTH);
        
        // Tabla de artículos
        String[] columnas = {"ID", "Nombre", "Descripción", "Precio", "Stock"};
        modeloTabla = new DefaultTableModel(columnas, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        
        tablaArticulos = new JTable(modeloTabla);
        tablaArticulos.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tablaArticulos.getColumnModel().getColumn(0).setPreferredWidth(50);
        tablaArticulos.getColumnModel().getColumn(1).setPreferredWidth(150);
        tablaArticulos.getColumnModel().getColumn(2).setPreferredWidth(250);
        tablaArticulos.getColumnModel().getColumn(3).setPreferredWidth(100);
        tablaArticulos.getColumnModel().getColumn(4).setPreferredWidth(80);
        
        JScrollPane scrollPane = new JScrollPane(tablaArticulos);
        add(scrollPane, BorderLayout.CENTER);
    }
    
    public void refrescar() {
        SwingWorker<String, Void> worker = new SwingWorker<String, Void>() {
            @Override
            protected String doInBackground() throws Exception {
                return conexion.enviarComando("ARTICULO:LISTAR");
            }
            
            @Override
            protected void done() {
                try {
                    String respuesta = get();
                    mostrarArticulos(respuesta);
                } catch (Exception e) {
                    JOptionPane.showMessageDialog(PanelArticulos.this,
                            "Error al cargar artículos: " + e.getMessage(),
                            "Error", JOptionPane.ERROR_MESSAGE);
                }
            }
        };
        worker.execute();
    }
    
    private void mostrarArticulos(String respuesta) {
        modeloTabla.setRowCount(0);
        
        if (respuesta.startsWith("INFO:")) {
            JOptionPane.showMessageDialog(this, 
                    "No hay artículos registrados", 
                    "Información", 
                    JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        
        if (!respuesta.startsWith("OK:")) {
            JOptionPane.showMessageDialog(this, 
                    "Error al cargar artículos:\n" + respuesta, 
                    "Error", 
                    JOptionPane.ERROR_MESSAGE);
            return;
        }
        
        String[] lineas = respuesta.split("\n");
        for (int i = 1; i < lineas.length; i++) {
            String linea = lineas[i].trim();
            if (linea.isEmpty() || linea.equals(">")) continue;
            
            try {
                // Formato: ID:1|Nombre|$5000,00|Stock:10
                String[] partes = linea.split("\\|");
                if (partes.length >= 4) {
                    String id = partes[0].replace("ID:", "").trim();
                    String nombre = partes[1].trim();
                    String precio = partes[2].replace("$", "").replace(",", ".").trim();
                    String stock = partes[3].replace("Stock:", "").trim();
                    
                    modeloTabla.addRow(new Object[]{id, nombre, "", "$" + precio, stock});
                }
            } catch (Exception e) {
                System.err.println("Error parseando línea: " + linea);
                e.printStackTrace();
            }
        }
    }
    
    private void agregarAlCarrito() {
        int filaSeleccionada = tablaArticulos.getSelectedRow();
        if (filaSeleccionada == -1) {
            JOptionPane.showMessageDialog(this, "Selecciona un artículo", "Aviso", JOptionPane.WARNING_MESSAGE);
            return;
        }
        
        String articuloId = modeloTabla.getValueAt(filaSeleccionada, 0).toString();
        int cantidad = (Integer) spinnerCantidad.getValue();
        
        SwingWorker<String, Void> worker = new SwingWorker<String, Void>() {
            @Override
            protected String doInBackground() throws Exception {
                return conexion.enviarComando("CARRITO:AGREGAR:articuloId=" + articuloId + ",cantidad=" + cantidad);
            }
            
            @Override
            protected void done() {
                try {
                    String respuesta = get();
                    if (respuesta.startsWith("OK:")) {
                        JOptionPane.showMessageDialog(PanelArticulos.this,
                                "Artículo agregado al carrito", "Éxito", JOptionPane.INFORMATION_MESSAGE);
                    } else {
                        JOptionPane.showMessageDialog(PanelArticulos.this,
                                respuesta, "Error", JOptionPane.ERROR_MESSAGE);
                    }
                } catch (Exception e) {
                    JOptionPane.showMessageDialog(PanelArticulos.this,
                            "Error: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
                }
            }
        };
        worker.execute();
    }
}
