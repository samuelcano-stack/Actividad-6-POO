package ejercicioactividad6;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.ArrayList;
import java.util.List;



class ContactoDAO {

    private final File archivo;

    public ContactoDAO(String nombreArchivo) {
        this.archivo = new File(nombreArchivo);
    }

    public File getArchivo() { return archivo; }

    /** READ: lee todos los contactos del archivo. */
    public List<Contacto> leerTodos() throws IOException {
        List<Contacto> lista = new ArrayList<>();
        if (!archivo.exists()) {
            return lista;
        }
        try (BufferedReader br = Files.newBufferedReader(archivo.toPath(), StandardCharsets.UTF_8)) {
            String linea;
            while ((linea = br.readLine()) != null) {
                if (linea.trim().isEmpty()) {
                    continue;
                }
                Contacto c = Contacto.desdeLinea(linea);
                if (c != null) {
                    lista.add(c);
                }
            }
        }
        return lista;
    }

    private void guardarTodos(List<Contacto> lista) throws IOException {
        try (BufferedWriter bw = Files.newBufferedWriter(archivo.toPath(), StandardCharsets.UTF_8)) {
            for (Contacto c : lista) {
                bw.write(c.toLinea());
                bw.newLine();
            }
        }
    }

    /** READ: busca un contacto por id (null si no existe). */
    public Contacto buscar(int id) throws IOException {
        for (Contacto c : leerTodos()) {
            if (c.getId() == id) {
                return c;
            }
        }
        return null;
    }

    /** CREATE: agrega un contacto; false si el id ya existe. */
    public boolean crear(Contacto nuevo) throws IOException {
        List<Contacto> lista = leerTodos();
        for (Contacto c : lista) {
            if (c.getId() == nuevo.getId()) {
                return false;
            }
        }
        lista.add(nuevo);
        guardarTodos(lista);
        return true;
    }

    /** UPDATE: modifica nombre y telefono; false si el id no existe. */
    public boolean actualizar(Contacto modificado) throws IOException {
        List<Contacto> lista = leerTodos();
        boolean encontrado = false;
        for (Contacto c : lista) {
            if (c.getId() == modificado.getId()) {
                c.setNombre(modificado.getNombre());
                c.setTelefono(modificado.getTelefono());
                encontrado = true;
                break;
            }
        }
        if (encontrado) {
            guardarTodos(lista);
        }
        return encontrado;
    }

    /** DELETE: elimina por id; false si no existe. */
    public boolean eliminar(int id) throws IOException {
        List<Contacto> lista = leerTodos();
        boolean eliminado = lista.removeIf(c -> c.getId() == id);
        if (eliminado) {
            guardarTodos(lista);
        }
        return eliminado;
    }
}