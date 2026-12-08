package ejercicioactividad6;

class Contacto {

    private int id;
    private String nombre;
    private String telefono;

    public Contacto(int id, String nombre, String telefono) {
        this.id = id;
        this.nombre = nombre;
        this.telefono = telefono;
    }

    public int getId() { return id; }
    public String getNombre() { return nombre; }
    public String getTelefono() { return telefono; }
    public void setNombre(String nombre) { this.nombre = nombre; }
    public void setTelefono(String telefono) { this.telefono = telefono; }

    /** Convierte el contacto a una linea de texto. */
    public String toLinea() {
        return id + ";" + nombre + ";" + telefono;
    }

    /** Crea un contacto a partir de una linea de texto; null si es invalida. */
    public static Contacto desdeLinea(String linea) {
        String[] p = linea.split(";");
        if (p.length != 3) {
            return null;
        }
        try {
            return new Contacto(Integer.parseInt(p[0].trim()), p[1].trim(), p[2].trim());
        } catch (NumberFormatException e) {
            return null;
        }
    }
}
