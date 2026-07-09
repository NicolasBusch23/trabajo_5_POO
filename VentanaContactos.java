import java.awt.*;
import java.io.IOException;
import java.util.List;
import javax.swing.*;

public class VentanaContactos extends JFrame {
    private JTextField txtNombre, txtTelefono;
    private JTextArea txtAreaListado;
    private JButton btnCrear, btnLeer, btnActualizar, btnEliminar, btnLimpiar, btnSalir;
    private final GestorContactos gestor;

    public VentanaContactos() {
        gestor = new GestorContactos();
        configurarVentana();
    }

    private void configurarVentana() {
        setTitle("Gestión de Contactos (CRUD Completo)");
        // Ajustamos la altura para que quepa todo el cuadro de texto y las dos filas de botones
        setSize(550, 480); 
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(10, 10));

        // --- Formulario Superior (Campos) ---
        JPanel panelCampos = new JPanel(new GridLayout(2, 2, 5, 5));
        panelCampos.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        panelCampos.add(new JLabel("Nombre Completo:"));
        txtNombre = new JTextField();
        panelCampos.add(txtNombre);

        panelCampos.add(new JLabel("Número de Teléfono:"));
        txtTelefono = new JTextField();
        panelCampos.add(txtTelefono);
        
        add(panelCampos, BorderLayout.NORTH);

        // --- Área Central de Visualización (Regresa el cuadro grande) ---
        txtAreaListado = new JTextArea();
        txtAreaListado.setEditable(false);
        txtAreaListado.setFont(new Font("Monospaced", Font.PLAIN, 13));
        JScrollPane scrollPanel = new JScrollPane(txtAreaListado);
        scrollPanel.setBorder(BorderFactory.createTitledBorder("Lista de Contactos Registrados"));
        add(scrollPanel, BorderLayout.CENTER);

        // --- Panel de Botones Inferiores (Doble Fila) ---
        JPanel panelContenedorBotones = new JPanel();
        panelContenedorBotones.setLayout(new BoxLayout(panelContenedorBotones, BoxLayout.Y_AXIS));
        panelContenedorBotones.setBorder(BorderFactory.createEmptyBorder(5, 10, 15, 10));

        // Fila 1: Botones CRUD (Crear, Leer, Actualizar, Eliminar)
        JPanel filaCRUD = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 5));
        btnCrear = new JButton("Crear");
        btnLeer = new JButton("Leer");
        btnActualizar = new JButton("Actualizar");
        btnEliminar = new JButton("Eliminar");

        // Fila 2: Botones Auxiliares (Limpiar, Salir)
        JPanel filaAuxiliar = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 5));
        btnLimpiar = new JButton("Limpiar");
        btnSalir = new JButton("Salir");

        // --- Controladores de Eventos (Acciones de Botones) - PRIMERO ANTES DE AGREGAR A PANELES ---
        
        // CREAR
        btnCrear.addActionListener(e -> {
            try {
                String nombre = txtNombre.getText().trim();
                String telTexto = txtTelefono.getText().trim();
                if (nombre.isEmpty() || telTexto.isEmpty()) {
                    JOptionPane.showMessageDialog(this, "Por favor complete todos los campos.", "Aviso", JOptionPane.WARNING_MESSAGE);
                    return;
                }
                long telefono = Long.parseLong(telTexto);
                String respuesta = gestor.agregarContacto(nombre, telefono);
                JOptionPane.showMessageDialog(this, respuesta, "Información", JOptionPane.INFORMATION_MESSAGE);
                limpiarCampos();
                actualizarPantalla(); // Refresca la caja grande automáticamente
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(this, "El número telefónico debe contener únicamente dígitos.", "Error de Formato", JOptionPane.ERROR_MESSAGE);
            } catch (IOException ex) {
                JOptionPane.showMessageDialog(this, "Error de escritura/lectura: " + ex.getMessage(), "Error de Archivo", JOptionPane.ERROR_MESSAGE);
            }
        });

        // LEER (Muestra la lista central y busca si hay un nombre escrito)
        btnLeer.addActionListener(e -> {
            actualizarPantalla(); // Siempre refresca la vista del cuadro de texto central
            
            try {
                String nombreBuscar = txtNombre.getText().trim();
                if (!nombreBuscar.isEmpty()) {
                    // Si el usuario escribió un nombre, lo buscamos para el cuadro emergente
                    List<String> contactos = gestor.obtenerContactos();
                    boolean encontrado = false;
                    
                    for (String c : contactos) {
                        // Comprobamos si el nombre existe en la cadena (ignorando mayúsculas/minúsculas)
                        if (c.toLowerCase().contains("nombre: " + nombreBuscar.toLowerCase() + " |")) {
                            // Muestra el cuadro emergente con el nombre y teléfono
                            JOptionPane.showMessageDialog(this, "¡Contacto Encontrado!\n\n" + c, "Resultado de la Búsqueda", JOptionPane.INFORMATION_MESSAGE);
                            
                            // Extrae el teléfono de la cadena y lo pone en la caja de texto para facilidad
                            String telefonoAsociado = c.substring(c.indexOf("Teléfono: ") + 10);
                            txtTelefono.setText(telefonoAsociado);
                            
                            encontrado = true;
                            break;
                        }
                    }
                    
                    if (!encontrado) {
                        JOptionPane.showMessageDialog(this, "El contacto '" + nombreBuscar + "' no se encuentra registrado.", "No encontrado", JOptionPane.WARNING_MESSAGE);
                    }
                } else {
                    // Si no escribió nombre, solo avisamos que se cargó toda la agenda en el cuadro central
                    JOptionPane.showMessageDialog(this, "Se ha cargado la lista completa en el cuadro central.", "Lectura Exitosa", JOptionPane.INFORMATION_MESSAGE);
                }
            } catch (IOException ex) {
                JOptionPane.showMessageDialog(this, "Error al leer el archivo: " + ex.getMessage(), "Error de Archivo", JOptionPane.ERROR_MESSAGE);
            }
        });

        // ACTUALIZAR
        btnActualizar.addActionListener(e -> {
            try {
                String nombre = txtNombre.getText().trim();
                String telTexto = txtTelefono.getText().trim();
                if (nombre.isEmpty() || telTexto.isEmpty()) {
                    JOptionPane.showMessageDialog(this, "Ingrese el nombre del contacto y el nuevo número telefónico.", "Aviso", JOptionPane.WARNING_MESSAGE);
                    return;
                }
                long telefono = Long.parseLong(telTexto);
                String respuesta = gestor.actualizarContacto(nombre, telefono);
                JOptionPane.showMessageDialog(this, respuesta, "Actualización", JOptionPane.INFORMATION_MESSAGE);
                limpiarCampos();
                actualizarPantalla();
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(this, "El número telefónico debe contener únicamente dígitos.", "Error de Formato", JOptionPane.ERROR_MESSAGE);
            } catch (IOException ex) {
                JOptionPane.showMessageDialog(this, "Error modificando el archivo: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            }
        });

        // ELIMINAR
        btnEliminar.addActionListener(e -> {
            try {
                String nombre = txtNombre.getText().trim();
                if (nombre.isEmpty()) {
                    JOptionPane.showMessageDialog(this, "Ingrese el nombre del contacto que desea eliminar.", "Aviso", JOptionPane.WARNING_MESSAGE);
                    return;
                }
                String respuesta = gestor.eliminarContacto(nombre);
                JOptionPane.showMessageDialog(this, respuesta, "Eliminación", JOptionPane.INFORMATION_MESSAGE);
                limpiarCampos();
                actualizarPantalla();
            } catch (IOException ex) {
                JOptionPane.showMessageDialog(this, "Error al eliminar en el archivo: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            }
        });

        // LIMPIAR
        btnLimpiar.addActionListener(e -> {
            limpiarCampos();
        });

        // SALIR
        btnSalir.addActionListener(e -> System.exit(0));

        // === AHORA AGREGAMOS LOS BOTONES A LOS PANELES ===
        filaCRUD.add(btnCrear);
        filaCRUD.add(btnLeer);
        filaCRUD.add(btnActualizar);
        filaCRUD.add(btnEliminar);
        
        filaAuxiliar.add(btnLimpiar);
        filaAuxiliar.add(btnSalir);

        // Añadimos ambas filas al contenedor Sur
        panelContenedorBotones.add(filaCRUD);
        panelContenedorBotones.add(filaAuxiliar);
        
        add(panelContenedorBotones, BorderLayout.SOUTH);

        // Carga inicial al abrir la aplicación
        actualizarPantalla();
    }

    private void limpiarCampos() {
        txtNombre.setText("");
        txtTelefono.setText("");
        // No borramos la lista central aquí para que siempre esté visible
    }

    private void actualizarPantalla() {
        try {
            txtAreaListado.setText("");
            List<String> contactos = gestor.obtenerContactos();
            if (contactos.isEmpty()) {
                txtAreaListado.setText("No hay contactos registrados todavía.");
            } else {
                for (String c : contactos) {
                    txtAreaListado.append(c + "\n");
                }
            }
        } catch (IOException ex) {
            txtAreaListado.setText("Error al cargar los datos desde el archivo.");
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            new VentanaContactos().setVisible(true);
        });
    }
}