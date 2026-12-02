package persistencia;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Random;
import java.util.stream.Collectors;

public class RepositorioPalabras {
    private final Path archivo;
    private final Random aleatorio;

    public RepositorioPalabras(Path archivo) {
        if (archivo == null) {
            throw new IllegalArgumentException("La ruta del archivo de palabras no puede ser nula.");
        }
        this.archivo = archivo;
        this.aleatorio = new Random();
    }

    public List<String> leerPalabras() throws PalabrasNoDisponiblesException {
        if (!Files.exists(archivo) || !Files.isRegularFile(archivo) || !Files.isReadable(archivo)) {
            throw new PalabrasNoDisponiblesException(
                "No se puede leer el archivo de palabras: " + archivo.toAbsolutePath()
            );
        }
        try {
            List<String> palabras = Files.readAllLines(archivo, StandardCharsets.UTF_8).stream()
                .map(linea -> linea.trim().toLowerCase())
                .filter(linea -> !linea.isEmpty())
                .collect(Collectors.toList());

            if (palabras.isEmpty()) {
                throw new PalabrasNoDisponiblesException("El archivo palabras.txt esta vacio.");
            }
            return palabras;
        } catch (IOException e) {
            throw new PalabrasNoDisponiblesException("Error al leer palabras.txt: " + e.getMessage());
        }
    }

    public String elegirPalabraAlAzar() throws PalabrasNoDisponiblesException {
        List<String> palabras = leerPalabras();
        int indice = aleatorio.nextInt(palabras.size());
        return palabras.get(indice);
    }
}