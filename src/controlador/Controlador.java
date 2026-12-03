package controlador;

import java.io.IOException;
import java.util.LinkedHashSet;
import java.util.Set;
import javafx.scene.Scene;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;
import modelo.EstadoPartida;
import modelo.Partida;
import modelo.ResultadoJugada;
import persistencia.PalabrasNoDisponiblesException;
import persistencia.RegistroPartida;
import persistencia.RepositorioHistorial;
import persistencia.RepositorioPalabras;
import vista.Vista;

public class Controlador {
    private final Vista vista;
    private Partida partida;
    private final RepositorioPalabras repoPalabras;
    private final RepositorioHistorial repoHistorial;
    private String nombreJugador;
    private boolean resultadoGuardado;

    public Controlador(Vista vista, RepositorioPalabras repoPalabras, RepositorioHistorial repoHistorial) {
        if (vista == null || repoPalabras == null || repoHistorial == null) {
            throw new IllegalArgumentException("Vista y repositorios no pueden ser nulos.");
        }
        this.vista = vista;
        this.repoPalabras = repoPalabras;
        this.repoHistorial = repoHistorial;
        this.nombreJugador = "";
        this.resultadoGuardado = false;
    }

    public void iniciar(Scene escena) {
        vista.getBtnNuevaPartida().setOnAction(e -> onNuevaPartida());
        vista.getBtnVerHistorial().setOnAction(e -> onVerHistorial());
        vista.getBtnModo().setOnAction(e -> onCambiarModo());
        vista.getBtnAyuda().setOnAction(e -> onAyuda());
        vista.setOnLetraSeleccionada(this::onLetraSeleccionada);

        if (escena != null) {
            escena.addEventFilter(KeyEvent.KEY_PRESSED, this::onTeclaTecleada);
        }

        vista.mostrarIntentos(Partida.MAX_ERRORES, Partida.MAX_ERRORES);
        vista.actualizarAhorcado(0);
        vista.reiniciarTeclado();
        vista.mostrarMensaje("Ingresa tu nombre y pulsa Nueva partida");
        vista.mostrarInfoLetra("");
    }

    public void onCambiarModo() {
        vista.setModoOscuro(!vista.isModoOscuro());
    }

    public void onAyuda() {
        vista.mostrarAyuda();
    }

    public void onNuevaPartida() {
        String nombreIngresado = vista.getNombreJugador();
        if (!validarNombre(nombreIngresado)) {
            vista.mostrarMensaje("Nombre invalido: debe tener contenido y no incluir comas.");
            vista.mostrarInfoLetra("");
            return;
        }

        try {
            String palabraElegida = repoPalabras.elegirPalabraAlAzar();
            this.nombreJugador = nombreIngresado.trim();
            this.partida = new Partida(palabraElegida);
            this.resultadoGuardado = false;

            vista.crearCasillas(partida.getPalabraSecreta().length());
            actualizarVista();
            vista.mostrarMensaje("Pulsa una letra en el teclado");
            vista.mostrarInfoLetra("");
            vista.enfocarJuego();
        } catch (PalabrasNoDisponiblesException e) {
            vista.mostrarMensaje("No se pudo iniciar la partida: " + e.getMessage());
            vista.mostrarInfoLetra("");
        }
    }

    public void onTeclaTecleada(KeyEvent evento) {
        if (evento == null) {
            return;
        }

        // Evita interceptar teclas mientras se escribe el nombre en el TextField
        if (evento.getTarget() instanceof javafx.scene.control.TextInputControl) {
            return;
        }

        String textoTecla = evento.getText();
        char letra = extraerLetra(evento, textoTecla);
        procesarLetra(letra);
    }

    private void onLetraSeleccionada(char letra) {
        procesarLetra(letra);
    }
// uso de los enums
    public void procesarLetra(char letra) {
        if (partida == null) {
            vista.mostrarMensaje("Primero escribe tu nombre y pulsa Nueva partida.");
            vista.mostrarInfoLetra("");
            return;
        }

        if (partida.estaTerminada()) {
            vista.mostrarMensaje(
                partida.getEstado() == EstadoPartida.VICTORIA ? "Victoria" : "Derrota"
            );
            vista.mostrarInfoLetra("La partida ya termino. Pulsa Nueva partida para jugar de nuevo.");
            return;
        }

        ResultadoJugada jugada = partida.procesarLetra(letra);

        actualizarVista();
        vista.mostrarMensaje(mensajeParaJugada(jugada, letra));

        if (jugada == ResultadoJugada.ACIERTO) {
            int veces = partida.contarApariciones(letra);
            char mayus = Character.toUpperCase(letra);
            vista.mostrarInfoLetra(
                "La letra " + mayus + " aparece " + veces + (veces == 1 ? " vez." : " veces.")
            );
        } else if (jugada == ResultadoJugada.ERROR) {
            char mayus = Character.toUpperCase(letra);
            vista.mostrarInfoLetra("La letra " + mayus + " no esta en la palabra.");
        } else if (jugada == ResultadoJugada.REPETIDA) {
            char mayus = Character.toUpperCase(letra);
            vista.mostrarInfoLetra("Ya probaste la letra " + mayus + ".");
        } else if (jugada == ResultadoJugada.INVALIDA) {
            vista.mostrarInfoLetra("Caracter invalido: pulsa una letra de la A a la Z.");
        }

        if (partida.estaTerminada()) {
            finalizarPartida();
        }
    }

    private char extraerLetra(KeyEvent evento, String textoTecla) {
        if (textoTecla != null && !textoTecla.isEmpty()) {
            return textoTecla.charAt(0);
        }
        KeyCode codigo = evento.getCode();
        if (codigo != null && codigo.isLetterKey()) {
            return codigo.getChar().charAt(0);
        }
        return '?';
    }

    public void onVerHistorial() {
        try {
            if (!repoHistorial.existeArchivo()) {
                vista.mostrarTextoHistorial("No hay partidas guardadas.");
                return;
            }
            vista.mostrarHistorial(repoHistorial.leerTodos());
        } catch (IOException | IllegalArgumentException e) {
            vista.mostrarTextoHistorial("Error al leer el historial: " + e.getMessage());
        }
    }

    public boolean validarNombre(String nombre) {
        if (nombre == null) {
            return false;
        }
        String limpio = nombre.trim();
        return !limpio.isEmpty() && !limpio.contains(",");
    }

    public void actualizarVista() {
        if (partida == null) {
            return;
        }
        vista.mostrarPalabra(partida.getLetrasReveladas());
        vista.mostrarIntentos(partida.getIntentosRestantes(), Partida.MAX_ERRORES);
        vista.actualizarAhorcado(partida.getErrores());

        Set<Character> acertadas = new LinkedHashSet<>();
        Set<Character> falladas = new LinkedHashSet<>();
        for (char letra : partida.getLetrasProbadas()) {
            if (partida.contarApariciones(letra) > 0) {
                acertadas.add(letra);
            } else {
                falladas.add(letra);
            }
        }
        vista.mostrarTeclado(acertadas, falladas);
    }
// uso de los enums
    public String mensajeParaJugada(ResultadoJugada jugada, char letra) {
        if (partida != null && partida.getEstado() == EstadoPartida.VICTORIA) {
            return "Victoria";
        }
        if (partida != null && partida.getEstado() == EstadoPartida.DERROTA) {
            return "Derrota";
        }
        return switch (jugada) {
            case ACIERTO -> "Pulsa una letra en el teclado";
            case ERROR -> "Letra incorrecta. Se desconto 1 intento.";
            case REPETIDA -> "Letra repetida. Se conservan los intentos.";
            case INVALIDA -> "Dato invalido. Se conservan los intentos.";
            case PARTIDA_TERMINADA -> "Partida terminada.";
        };
    }

    public void finalizarPartida() {
        if (partida == null || !partida.estaTerminada()) {
            return;
        }
        vista.revelarPalabraCompleta(partida.getPalabraSecreta());
        vista.mostrarIntentos(partida.getIntentosRestantes(), Partida.MAX_ERRORES);
        vista.actualizarAhorcado(partida.getErrores());
        vista.mostrarMensaje(
            partida.getEstado() == EstadoPartida.VICTORIA ? "Victoria" : "Derrota"
        );
        guardarResultado();
    }

    public void guardarResultado() {
        if (partida == null || !partida.estaTerminada() || resultadoGuardado) {
            return;
        }
        String estadoTexto = partida.getEstado() == EstadoPartida.VICTORIA ? "Victoria" : "Derrota";
        RegistroPartida registro = new RegistroPartida(
            nombreJugador,
            partida.getPalabraSecreta(),
            estadoTexto,
            partida.getErrores()
        );
        try {
            repoHistorial.agregar(registro);
            this.resultadoGuardado = true;
        } catch (IOException e) {
            vista.mostrarInfoLetra(
                "No se pudo guardar en historial.txt (" + e.getMessage() + "). Resultado visible."
            );
        }
    }
}
