package persistencia;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.util.ArrayList;
import java.util.List;

public class RepositorioHistorial {
    private final Path archivo;

    public RepositorioHistorial(Path archivo) {
        if (archivo == null) {
            throw new IllegalArgumentException("La ruta del historial no puede ser nula.");
        }
        this.archivo = archivo;
    }

    public void agregar(RegistroPartida registro) throws IOException {
        if (registro == null) {
            throw new IllegalArgumentException("El registro no puede ser nulo.");
        }
        String lineaConSalto = registro.aLinea() + System.lineSeparator();
        Files.write(
            archivo,
            lineaConSalto.getBytes(StandardCharsets.UTF_8),
            StandardOpenOption.CREATE,
            StandardOpenOption.APPEND
        );
    }

    public List<RegistroPartida> leerTodos() throws IOException {
        List<RegistroPartida> registros = new ArrayList<>();
        if (!existeArchivo()) {
            return registros;
        }
        List<String> lineas = Files.readAllLines(archivo, StandardCharsets.UTF_8);
        for (String linea : lineas) {
            if (!linea.isBlank()) {
                registros.add(RegistroPartida.desdeLinea(linea));
            }
        }
        return registros;
    }

    public boolean existeArchivo() {
        return Files.exists(archivo) && Files.isRegularFile(archivo);
    }
}