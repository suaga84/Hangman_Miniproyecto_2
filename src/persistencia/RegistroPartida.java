package persistencia;

public class RegistroPartida {
    private final String nombre;
    private final String palabra;
    private final String resultado;
    private final int errores;

    public RegistroPartida(String nombre, String palabra, String resultado, int errores) {
        this.nombre = nombre;
        this.palabra = palabra;
        this.resultado = resultado;
        this.errores = errores;
    }

    public String getNombre() {
        return nombre;
    }

    public String getPalabra() {
        return palabra;
    }

    public String getResultado() {
        return resultado;
    }

    public int getErrores() {
        return errores;
    }

    public String aLinea() {
        return nombre + "," + palabra + "," + resultado + "," + errores;
    }

    public static RegistroPartida desdeLinea(String linea) {
        if (linea == null || linea.isBlank()) {
            throw new IllegalArgumentException("La linea del historial esta vacia.");
        }
        String[] partes = linea.split(",");
        if (partes.length != 4) {
            throw new IllegalArgumentException("Formato de registro invalido: " + linea);
        }
        String nombre = partes[0].trim();
        String palabra = partes[1].trim();
        String resultado = partes[2].trim();
        int errores = Integer.parseInt(partes[3].trim());
        return new RegistroPartida(nombre, palabra, resultado, errores);
    }

    @Override
    public String toString() {
        return aLinea();
    }
}