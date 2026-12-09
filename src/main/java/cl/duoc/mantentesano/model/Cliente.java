package cl.duoc.mantentesano.model;

public class Cliente {
    private final String rut;
    private String nombre;
    private String apellido;
    private int edad;

    public Cliente(String rut, String nombre, String apellido, int edad) {
        if (rut == null || !rut.matches("[0-9]{2}\\.[0-9]{3}\\.[0-9]{3}-[0-9Kk]")) {
            throw new IllegalArgumentException("Ingrese un RUT con formato XX.XXX.XXX-X.");
        }
        this.rut = rut.toUpperCase();
        setNombre(nombre);
        setApellido(apellido);
        setEdad(edad);
    }

    public String getRut() { return rut; }
    public String getNombre() { return nombre; }
    public String getApellido() { return apellido; }
    public int getEdad() { return edad; }

    public void setNombre(String nombre) {
        if (nombre == null || nombre.isBlank() || nombre.trim().length() > 80) {
            throw new IllegalArgumentException("Ingrese un nombre de hasta 80 caracteres.");
        }
        this.nombre = nombre.trim();
    }

    public void setApellido(String apellido) {
        if (apellido == null || apellido.isBlank() || apellido.trim().length() > 80) {
            throw new IllegalArgumentException("Ingrese un apellido de hasta 80 caracteres.");
        }
        this.apellido = apellido.trim();
    }

    public void setEdad(int edad) {
        if (edad < 18 || edad > 120) {
            throw new IllegalArgumentException("La edad debe estar entre 18 y 120 años.");
        }
        this.edad = edad;
    }

    @Override
    public String toString() {
        return rut + " - " + nombre + " " + apellido;
    }
}
