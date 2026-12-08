package ejercicioactividad6;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.io.IOException;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.SwingUtilities;
import static javax.swing.WindowConstants.EXIT_ON_CLOSE;
import javax.swing.table.DefaultTableModel;

public class CrudContactos extends JFrame {

    private final ContactoDAO dao = new ContactoDAO("contactos.txt");

    private final JTextField txtId = new JTextField();
    private final JTextField txtNombre = new JTextField();
    private final JTextField txtTelefono = new JTextField();

    private final JButton btnCreate = new JButton("Create");
    private final JButton btnRead = new JButton("Read");
    private final JButton btnUpdate = new JButton("Update");
    private final JButton btnDelete = new JButton("Delete");
    private final JButton btnLimpiar = new JButton("Limpiar");

    private final DefaultTableModel modelo = new DefaultTableModel(
            new String[]{"ID", "Nombre", "Telefono"}, 0) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };
    private final JTable tabla = new JTable(modelo);

    public CrudContactos() {
        super("CRUD de Contactos - Archivo de texto");
        construirInterfaz();
        asignarEventos();
        refrescarTabla();
    }

    private void construirInterfaz() {
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(600, 450);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(10, 10));

        JPanel panelForm = new JPanel(new GridLayout(3, 2, 8, 8));
        panelForm.setBorder(BorderFactory.createTitledBorder("Datos del contacto"));
        panelForm.add(new JLabel("ID:"));
        panelForm.add(txtId);
        panelForm.add(new JLabel("Nombre:"));
        panelForm.add(txtNombre);
        panelForm.add(new JLabel("Telefono:"));
        panelForm.add(txtTelefono);

        JPanel panelBotones = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 5));
        panelBotones.add(btnCreate);
        panelBotones.add(btnRead);
        panelBotones.add(btnUpdate);
        panelBotones.add(btnDelete);
        panelBotones.add(btnLimpiar);

        JPanel norte = new JPanel(new BorderLayout(5, 5));
        norte.setBorder(BorderFactory.createEmptyBorder(10, 10, 0, 10));
        norte.add(panelForm, BorderLayout.CENTER);
        norte.add(panelBotones, BorderLayout.SOUTH);

        JScrollPane scroll = new JScrollPane(tabla);
        scroll.setBorder(BorderFactory.createEmptyBorder(0, 10, 10, 10));

        add(norte, BorderLayout.NORTH);
        add(scroll, BorderLayout.CENTER);
    }

    private void asignarEventos() {
        btnCreate.addActionListener(e -> crear());
        btnRead.addActionListener(e -> leer());
        btnUpdate.addActionListener(e -> actualizar());
        btnDelete.addActionListener(e -> eliminar());
        btnLimpiar.addActionListener(e -> limpiarCampos());

        tabla.getSelectionModel().addListSelectionListener(e -> {
            int fila = tabla.getSelectedRow();
            if (!e.getValueIsAdjusting() && fila >= 0) {
                txtId.setText(String.valueOf(modelo.getValueAt(fila, 0)));
                txtNombre.setText(String.valueOf(modelo.getValueAt(fila, 1)));
                txtTelefono.setText(String.valueOf(modelo.getValueAt(fila, 2)));
            }
        });
    }

    private void crear() {
        Contacto c = leerFormulario(true);
        if (c == null) {
            return;
        }
        try {
            if (dao.crear(c)) {
                mensaje("Contacto creado correctamente.");
                limpiarCampos();
                refrescarTabla();
            } else {
                error("Ya existe un contacto con el ID " + c.getId() + ".");
            }
        } catch (IOException ex) {
            error("Error al escribir el archivo: " + ex.getMessage());
        }
    }

    private void leer() {
        String textoId = txtId.getText().trim();
        try {
            if (textoId.isEmpty()) {
                refrescarTabla();
                mensaje("Se cargaron todos los contactos del archivo.");
                return;
            }
            int id = Integer.parseInt(textoId);
            Contacto c = dao.buscar(id);
            if (c == null) {
                error("No existe un contacto con el ID " + id + ".");
            } else {
                txtNombre.setText(c.getNombre());
                txtTelefono.setText(c.getTelefono());
                mensaje("Contacto encontrado.");
            }
        } catch (NumberFormatException ex) {
            error("El ID debe ser un numero entero.");
        } catch (IOException ex) {
            error("Error al leer el archivo: " + ex.getMessage());
        }
    }

    private void actualizar() {
        Contacto c = leerFormulario(true);
        if (c == null) {
            return;
        }
        try {
            if (dao.actualizar(c)) {
                mensaje("Contacto actualizado correctamente.");
                limpiarCampos();
                refrescarTabla();
            } else {
                error("No existe un contacto con el ID " + c.getId() + ".");
            }
        } catch (IOException ex) {
            error("Error al escribir el archivo: " + ex.getMessage());
        }
    }

    private void eliminar() {
        int id;
        try {
            id = Integer.parseInt(txtId.getText().trim());
        } catch (NumberFormatException ex) {
            error("Ingrese un ID numerico valido para eliminar.");
            return;
        }
        int resp = JOptionPane.showConfirmDialog(this,
                "Eliminar el contacto con ID " + id + "?",
                "Confirmar", JOptionPane.YES_NO_OPTION);
        if (resp != JOptionPane.YES_OPTION) {
            return;
        }
        try {
            if (dao.eliminar(id)) {
                mensaje("Contacto eliminado correctamente.");
                limpiarCampos();
                refrescarTabla();
            } else {
                error("No existe un contacto con el ID " + id + ".");
            }
        } catch (IOException ex) {
            error("Error al escribir el archivo: " + ex.getMessage());
        }
    }

    private Contacto leerFormulario(boolean exigirTodo) {
        int id;
        try {
            id = Integer.parseInt(txtId.getText().trim());
        } catch (NumberFormatException ex) {
            error("El ID debe ser un numero entero.");
            return null;
        }
        String nombre = txtNombre.getText().trim();
        String telefono = txtTelefono.getText().trim();
        if (exigirTodo && (nombre.isEmpty() || telefono.isEmpty())) {
            error("Complete el nombre y el telefono.");
            return null;
        }
        if (nombre.contains(";") || telefono.contains(";")) {
            error("No se permite el caracter ';' en los campos.");
            return null;
        }
        return new Contacto(id, nombre, telefono);
    }

    private void refrescarTabla() {
        modelo.setRowCount(0);
        try {
            for (Contacto c : dao.leerTodos()) {
                modelo.addRow(new Object[]{c.getId(), c.getNombre(), c.getTelefono()});
            }
        } catch (IOException ex) {
            error("Error al leer el archivo: " + ex.getMessage());
        }
    }

    private void limpiarCampos() {
        txtId.setText("");
        txtNombre.setText("");
        txtTelefono.setText("");
        tabla.clearSelection();
        txtId.requestFocus();
    }

    private void mensaje(String texto) {
        JOptionPane.showMessageDialog(this, texto, "Informacion", JOptionPane.INFORMATION_MESSAGE);
    }

    private void error(String texto) {
        JOptionPane.showMessageDialog(this, texto, "Error", JOptionPane.ERROR_MESSAGE);
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new CrudContactos().setVisible(true));
    }
}
