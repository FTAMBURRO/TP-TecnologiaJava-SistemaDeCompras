package vistas;

import cliente.ClienteConexion;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;

/**
 * Panel de Administración de Artículos (solo para Empleados)
 * Permite ABM completo de artículos
 */
public class PanelAdminArticulos extends JPanel {
    
    private ClienteConexion conexion;
    
    private JTable tablaArticulos;
    private DefaultTableModel modeloTabla;
    
    // Formulario
    private JTextField txtNombre;
    private JTextField txtDescripcion;
    private JTextField txtPrecio;
    private JTextField txtStock;
    
    // Botones
    private JButton btnCrear;
    private JButton btnEditar;
    private JButton btnEliminar;
    private JButton btnRefrescar;
    private JButton btnLimpiar;
    
    public PanelAdminArticulos(ClienteConexion conexion) {
        this.conexion = conexion;
        
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        
        initComponents();
        refrescar();
    }
    
    private void initComponents() {
        // Panel izquierdo: Formulario
        JPanel panelFormulario = crearPanelFormulario();
        
        // Panel derecho: Tabla
        JPanel panelTabla = crearPanelTabla();
        
        // Split pane
        JSplitPane splitPane = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT);
        splitPane.setLeftComponent(panelFormulario);
        splitPane.setRightComponent(panelTabla);
        splitPane.setDividerLocation(350);
        
        add(splitPane, BorderLayout.CENTER);
    }
    
    private JPanel crearPanelFormulario() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBorder(BorderFactory.createTitledBorder("Gestión de Artículos"));
        
        // Formulario
        JPanel panelCampos = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(5, 5, 5, 5);
        
        // Nombre
        gbc.gridx = 0;
        gbc.gridy = 0;
        panelCampos.add(new JLabel("Nombre:"), gbc);
        
        txtNombre = new JTextField(20);
        gbc.gridx = 1;
        panelCampos.add(txtNombre, gbc);
        
        // Descripción
        gbc.gridx = 0;
        gbc.gridy = 1;
        panelCampos.add(new JLabel("Descripción:"), gbc);
        
        txtDescripcion = new JTextField(20);
        gbc.gridx = 1;
        panelCampos.add(txtDescripcion, gbc);
        
        // Precio
        gbc.gridx = 0;
        gbc.gridy = 2;
        panelCampos.add(new JLabel("Precio:"), gbc);
        
        txtPrecio = new JTextField(20);
        gbc.gridx = 1;
        panelCampos.add(txtPrecio, gbc);
        
        // Stock
        gbc.gridx = 0;
        gbc.gridy = 3;
        panelCampos.add(new JLabel("Stock:"), gbc);
        
        txtStock = new JTextField(20);
        gbc.gridx = 1;
        panelCampos.add(txtStock, gbc);
        
        panel.add(panelCampos, BorderLayout.NORTH);
        
        // Botones
        JPanel panelBotones = new JPanel(new GridLayout(5, 1, 5, 5));
        panelBotones.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        
        btnCrear = new JButton("Crear Artículo");
        btnCrear.setBackground(new Color(46, 204, 113));
        btnCrear.setForeground(Color.WHITE);
        btnCrear.setFont(new Font("Arial", Font.BOLD, 12));
        btnCrear.addActionListener(e -> crearArticulo());
        panelBotones.add(btnCrear);
        
        btnEditar = new JButton("Editar Seleccionado");
        btnEditar.setBackground(new Color(52, 152, 219));
        btnEditar.setForeground(Color.WHITE);
        btnEditar.setFont(new Font("Arial", Font.BOLD, 12));
        btnEditar.addActionListener(e -> editarArticulo());
        panelBotones.add(btnEditar);
        
        btnEliminar = new JButton("Eliminar Seleccionado");
        btnEliminar.setBackground(new Color(231, 76, 60));
        btnEliminar.setForeground(Color.WHITE);
        btnEliminar.setFont(new Font("Arial", Font.BOLD, 12));
        btnEliminar.addActionListener(e -> eliminarArticulo());
        panelBotones.add(btnEliminar);
        
        btnLimpiar = new JButton("Limpiar Formulario");
        btnLimpiar.addActionListener(e -> limpiarFormulario());
        panelBotones.add(btnLimpiar);
        
        btnRefrescar = new JButton("Refrescar Tabla");
        btnRefrescar.addActionListener(e -> refrescar());
        panelBotones.add(btnRefrescar);
        
        panel.add(panelBotones, BorderLayout.CENTER);
        
        // Info
        JPanel panelInfo = new JPanel();
        JLabel lblInfo = new JLabel("<html><i>💡 Selecciona un artículo de la tabla para editarlo</i></html>");
        lblInfo.setForeground(Color.GRAY);
        panelInfo.add(lblInfo);
        panel.add(panelInfo, BorderLayout.SOUTH);
        
        return panel;
    }
    
    private JPanel crearPanelTabla() {
        JPanel panel = new JPanel(new BorderLayout(5, 5));
        panel.setBorder(BorderFactory.createTitledBorder("Artículos en el Sistema"));
        
        // Tabla
        String[] columnas = {"ID", "Nombre", "Descripción", "Precio", "Stock"};
        modeloTabla = new DefaultTableModel(columnas, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        
        tablaArticulos = new JTable(modeloTabla);
        tablaArticulos.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        
        // Al hacer clic en una fila, cargar datos en el formulario
        tablaArticulos.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                cargarArticuloSeleccionado();
            }
        });
        
        JScrollPane scrollPane = new JScrollPane(tablaArticulos);
        panel.add(scrollPane, BorderLayout.CENTER);
        
        return panel;
    }
    
    private void crearArticulo() {
        String nombre = txtNombre.getText().trim();
        String descripcion = txtDescripcion.getText().trim();
        String precioStr = txtPrecio.getText().trim();
        String stockStr = txtStock.getText().trim();
        
        // Validaciones
        if (nombre.isEmpty()) {
            JOptionPane.showMessageDialog(this, "El nombre es obligatorio", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }
        
        double precio;
        int stock;
        try {
            precio = Double.parseDouble(precioStr.replace(",", "."));
            stock = Integer.parseInt(stockStr);
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "Precio y stock deben ser números válidos", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }
        
        if (precio <= 0 || stock < 0) {
            JOptionPane.showMessageDialog(this, "Precio debe ser positivo y stock no negativo", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }
        
        // Enviar comando
        String comando = String.format("ARTICULO:CREAR:nombre=%s,descripcion=%s,precio=%.2f,stock=%d",
                nombre, descripcion, precio, stock);
        
        SwingWorker<String, Void> worker = new SwingWorker<String, Void>() {
            @Override
            protected String doInBackground() throws Exception {
                return conexion.enviarComando(comando);
            }
            
            @Override
            protected void done() {
                try {
                    String respuesta = get();
                    if (respuesta.startsWith("OK:")) {
                        JOptionPane.showMessageDialog(PanelAdminArticulos.this,
                                "Artículo creado exitosamente", "Éxito", JOptionPane.INFORMATION_MESSAGE);
                        limpiarFormulario();
                        refrescar();
                    } else {
                        JOptionPane.showMessageDialog(PanelAdminArticulos.this,
                                respuesta, "Error", JOptionPane.ERROR_MESSAGE);
                    }
                } catch (Exception e) {
                    JOptionPane.showMessageDialog(PanelAdminArticulos.this,
                            "Error: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
                }
            }
        };
        worker.execute();
    }
    
    private void editarArticulo() {
        int filaSeleccionada = tablaArticulos.getSelectedRow();
        if (filaSeleccionada == -1) {
            JOptionPane.showMessageDialog(this, "Selecciona un artículo de la tabla", "Aviso", JOptionPane.WARNING_MESSAGE);
            return;
        }
        
        String codigo = modeloTabla.getValueAt(filaSeleccionada, 0).toString();
        String nombre = txtNombre.getText().trim();
        String descripcion = txtDescripcion.getText().trim();
        String precioStr = txtPrecio.getText().trim();
        
        if (nombre.isEmpty()) {
            JOptionPane.showMessageDialog(this, "El nombre es obligatorio", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }
        
        double precio;
        try {
            precio = Double.parseDouble(precioStr.replace(",", "."));
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "Precio debe ser un número válido", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }
        
        if (precio <= 0) {
            JOptionPane.showMessageDialog(this, "El precio debe ser positivo", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }
        
        String comando = String.format("ARTICULO:EDITAR:codigo=%s,nombre=%s,descripcion=%s,precio=%.2f",
                codigo, nombre, descripcion, precio);
        
        SwingWorker<String, Void> worker = new SwingWorker<String, Void>() {
            @Override
            protected String doInBackground() throws Exception {
                return conexion.enviarComando(comando);
            }
            
            @Override
            protected void done() {
                try {
                    String respuesta = get();
                    if (respuesta.startsWith("OK:")) {
                        JOptionPane.showMessageDialog(PanelAdminArticulos.this,
                                "Artículo editado exitosamente", "Éxito", JOptionPane.INFORMATION_MESSAGE);
                        limpiarFormulario();
                        refrescar();
                    } else {
                        JOptionPane.showMessageDialog(PanelAdminArticulos.this,
                                respuesta, "Error", JOptionPane.ERROR_MESSAGE);
                    }
                } catch (Exception e) {
                    JOptionPane.showMessageDialog(PanelAdminArticulos.this,
                            "Error: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
                }
            }
        };
        worker.execute();
    }
    
    private void eliminarArticulo() {
        int filaSeleccionada = tablaArticulos.getSelectedRow();
        if (filaSeleccionada == -1) {
            JOptionPane.showMessageDialog(this, "Selecciona un artículo de la tabla", "Aviso", JOptionPane.WARNING_MESSAGE);
            return;
        }
        
        String codigo = modeloTabla.getValueAt(filaSeleccionada, 0).toString();
        String nombre = modeloTabla.getValueAt(filaSeleccionada, 1).toString();
        
        int confirmacion = JOptionPane.showConfirmDialog(this,
                "¿Estás seguro de eliminar el artículo '" + nombre + "'?",
                "Confirmar eliminación",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.WARNING_MESSAGE);
        
        if (confirmacion != JOptionPane.YES_OPTION) {
            return;
        }
        
        String comando = "ARTICULO:ELIMINAR:codigo=" + codigo;
        
        SwingWorker<String, Void> worker = new SwingWorker<String, Void>() {
            @Override
            protected String doInBackground() throws Exception {
                return conexion.enviarComando(comando);
            }
            
            @Override
            protected void done() {
                try {
                    String respuesta = get();
                    if (respuesta.startsWith("OK:")) {
                        JOptionPane.showMessageDialog(PanelAdminArticulos.this,
                                "Artículo eliminado exitosamente", "Éxito", JOptionPane.INFORMATION_MESSAGE);
                        limpiarFormulario();
                        refrescar();
                    } else {
                        JOptionPane.showMessageDialog(PanelAdminArticulos.this,
                                respuesta, "Error", JOptionPane.ERROR_MESSAGE);
                    }
                } catch (Exception e) {
                    JOptionPane.showMessageDialog(PanelAdminArticulos.this,
                            "Error: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
                }
            }
        };
        worker.execute();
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
                    JOptionPane.showMessageDialog(PanelAdminArticulos.this,
                            "Error al cargar artículos: " + e.getMessage(),
                            "Error", JOptionPane.ERROR_MESSAGE);
                }
            }
        };
        worker.execute();
    }
    
    private void mostrarArticulos(String respuesta) {
        modeloTabla.setRowCount(0);
        
        if (!respuesta.startsWith("OK:")) {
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
                    String precio = partes[2].replace("$", "").trim();
                    String stock = partes[3].replace("Stock:", "").trim();
                    
                    // Obtener descripción con comando adicional
                    modeloTabla.addRow(new Object[]{id, nombre, "", "$" + precio, stock});
                }
            } catch (Exception e) {
                System.err.println("Error parseando línea: " + linea);
            }
        }
    }
    
    private void cargarArticuloSeleccionado() {
        int filaSeleccionada = tablaArticulos.getSelectedRow();
        if (filaSeleccionada == -1) {
            return;
        }
        
        txtNombre.setText(modeloTabla.getValueAt(filaSeleccionada, 1).toString());
        txtDescripcion.setText(modeloTabla.getValueAt(filaSeleccionada, 2).toString());
        
        String precio = modeloTabla.getValueAt(filaSeleccionada, 3).toString();
        precio = precio.replace("$", "").trim();
        txtPrecio.setText(precio);
        
        txtStock.setText(modeloTabla.getValueAt(filaSeleccionada, 4).toString());
    }
    
    private void limpiarFormulario() {
        txtNombre.setText("");
        txtDescripcion.setText("");
        txtPrecio.setText("");
        txtStock.setText("");
        tablaArticulos.clearSelection();
    }
}