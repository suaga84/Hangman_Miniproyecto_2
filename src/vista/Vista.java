package vista;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.function.Consumer;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Cursor;
import javafx.scene.Parent;
import javafx.scene.control.Alert; 
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import javafx.stage.Window;
import persistencia.RegistroPartida;

public class Vista {
    private static final String TECLAS_FILA_1 = "QWERTYUIOP";
    private static final String TECLAS_FILA_2 = "ASDFGHJKL";
    private static final String TECLAS_FILA_3 = "ZXCVBNM";

    private static final String ESTILO_TECLA_NEUTRA =
        "-fx-font-size: 12px; -fx-font-weight: bold; " +
        "-fx-background-color: #eceff1; -fx-border-color: #b0bec5; " +
        "-fx-border-radius: 5; -fx-background-radius: 5; -fx-text-fill: #546e7a;";
    private static final String ESTILO_TECLA_HOVER =
        "-fx-font-size: 12px; -fx-font-weight: bold; " +
        "-fx-background-color: #cfd8dc; -fx-border-color: #90a4ae; " +
        "-fx-border-radius: 5; -fx-background-radius: 5; -fx-text-fill: #37474f;";
    private static final String ESTILO_TECLA_USADA =
        "-fx-font-size: 12px; -fx-font-weight: bold; " +
        "-fx-background-color: #e0e0e0; -fx-border-color: #c7c7c7; " +
        "-fx-border-radius: 5; -fx-background-radius: 5; -fx-text-fill: #9e9e9e;";
    private static final String ESTILO_TECLA_ACIERTO =
        "-fx-font-size: 12px; -fx-font-weight: bold; " +
        "-fx-background-color: #c8e6c9; -fx-border-color: #66bb6a; " +
        "-fx-border-radius: 5; -fx-background-radius: 5; -fx-text-fill: #1b5e20;";

    private static final String ESTILO_TECLA_NEUTRA_OSCURA =
        "-fx-font-size: 12px; -fx-font-weight: bold; " +
        "-fx-background-color: #2a2d30; -fx-border-color: #3f4448; " +
        "-fx-border-radius: 5; -fx-background-radius: 5; -fx-text-fill: #cfd8dc;";
    private static final String ESTILO_TECLA_HOVER_OSCURA =
        "-fx-font-size: 12px; -fx-font-weight: bold; " +
        "-fx-background-color: #35393d; -fx-border-color: #5a6166; " +
        "-fx-border-radius: 5; -fx-background-radius: 5; -fx-text-fill: #ffffff;";
    private static final String ESTILO_TECLA_USADA_OSCURA =
        "-fx-font-size: 12px; -fx-font-weight: bold; " +
        "-fx-background-color: #222426; -fx-border-color: #333639; " +
        "-fx-border-radius: 5; -fx-background-radius: 5; -fx-text-fill: #6b7075;";
    private static final String ESTILO_TECLA_ACIERTO_OSCURA =
        "-fx-font-size: 12px; -fx-font-weight: bold; " +
        "-fx-background-color: #1f3a24; -fx-border-color: #4caf50; " +
        "-fx-border-radius: 5; -fx-background-radius: 5; -fx-text-fill: #a5d6a7;";

    private static final String ESTILO_CORAZON_LLENO =
        "-fx-font-size: 26px; -fx-text-fill: #d32f2f;";

    private final TextField txtNombre;
    private final Button btnNuevaPartida;
    private final Button btnVerHistorial;
    private final Button btnModo;
    private final Button btnAyuda;
    private final HBox contenedorCasillas;
    private final List<Label> casillas;
    private final HBox contenedorCorazones;
    private final Map<Character, Label> teclas;
    private final Set<Character> letrasUsadas;
    private final Set<Character> letrasAcertadas;
    private final Set<Character> letrasFalladas;
    private Consumer<Character> onLetraSeleccionada;
    private final DibujoAhorcado dibujoAhorcado;
    private final Label lblTituloPalabra;
    private final Label lblNombre;
    private final Label lblMensaje;
    private final Label lblInfoLetra;
    private final TextArea areaHistorial;
    private final HBox zonaJuego;
    private final VBox panelJuego;
    private final Parent raiz;
    private boolean modoOscuro;
    private int ultimosRestantes = 6;
    private int ultimoMaximo = 6;

    public Vista() {
        this.txtNombre = new TextField();
        this.txtNombre.setPromptText("Escribe tu nombre");
        this.txtNombre.setPrefWidth(240);

        this.btnNuevaPartida = new Button("Nueva partida");
        this.btnVerHistorial = new Button("Ver historial");
        this.btnModo = new Button("Modo oscuro");
        this.btnAyuda = new Button("Ayuda");

        this.contenedorCasillas = new HBox(6);
        this.contenedorCasillas.setAlignment(Pos.CENTER);
        this.casillas = new ArrayList<>();

        this.contenedorCorazones = new HBox(4);
        this.contenedorCorazones.setAlignment(Pos.CENTER);

        this.teclas = new LinkedHashMap<>();
        this.letrasUsadas = new HashSet<>();
        this.letrasAcertadas = new HashSet<>();
        this.letrasFalladas = new HashSet<>();
        this.dibujoAhorcado = new DibujoAhorcado();

        this.lblTituloPalabra = new Label("Palabra secreta");
        this.lblNombre = new Label("Nombre del jugador:");
        this.lblMensaje = new Label("Pulsa una letra en el teclado");
        this.lblInfoLetra = new Label("");

        this.panelJuego = new VBox(
            12,
            lblTituloPalabra,
            contenedorCasillas,
            contenedorCorazones,
            lblMensaje,
            lblInfoLetra,
            crearTeclado()
        );
        panelJuego.setAlignment(Pos.CENTER);
        panelJuego.setPadding(new Insets(16));

        this.zonaJuego = new HBox(24, dibujoAhorcado, panelJuego);
        zonaJuego.setAlignment(Pos.CENTER);
        zonaJuego.setPadding(new Insets(16));
        HBox.setHgrow(panelJuego, Priority.ALWAYS);

        HBox barraSuperior = new HBox(
            10,
            lblNombre,
            txtNombre,
            btnNuevaPartida,
            btnVerHistorial,
            btnModo,
            btnAyuda
        );
        barraSuperior.setAlignment(Pos.CENTER_LEFT);

        this.areaHistorial = new TextArea();
        this.areaHistorial.setEditable(false);
        this.areaHistorial.setPrefRowCount(6);
        this.areaHistorial.setVisible(false);
        this.areaHistorial.setManaged(false);

        VBox layoutPrincipal = new VBox(14, barraSuperior, zonaJuego, areaHistorial);
        layoutPrincipal.setPadding(new Insets(20));
        VBox.setVgrow(zonaJuego, Priority.ALWAYS);
        this.raiz = layoutPrincipal;

        aplicarTema();
    }

    public void setModoOscuro(boolean oscuro) {
        this.modoOscuro = oscuro;
        btnModo.setText(oscuro ? "Modo claro" : "Modo oscuro");
        aplicarTema();
    }

    public boolean isModoOscuro() {
        return modoOscuro;
    }

    private void aplicarTema() {
        String fondo = modoOscuro ? "#161718" : "#f4f6f8";
        String textoPrincipal = modoOscuro ? "#e6e6e6" : "#222222";
        String textoSecundario = modoOscuro ? "#b0b0b0" : "#555555";

        raiz.setStyle("-fx-background-color: " + fondo + ";");
        zonaJuego.setStyle(
            "-fx-border-color: " + (modoOscuro ? "#33373a" : "#cccccc") + "; " +
            "-fx-border-radius: 8; -fx-background-color: " +
            (modoOscuro ? "#1f2123" : "#f9f9f9") + ";"
        );

        lblTituloPalabra.setStyle(
            "-fx-text-fill: " + textoPrincipal + "; -fx-font-weight: bold;"
        );
        lblNombre.setStyle("-fx-text-fill: " + textoPrincipal + ";");
        lblMensaje.setStyle("-fx-text-fill: " + textoPrincipal + ";");
        lblInfoLetra.setStyle("-fx-text-fill: " + textoSecundario + ";");

        String estiloBoton = modoOscuro
            ? "-fx-background-color: #2a2d30; -fx-text-fill: #e6e6e6; " +
              "-fx-border-color: #3f4448; -fx-border-radius: 4; -fx-background-radius: 4;"
            : "";
        btnNuevaPartida.setStyle(estiloBoton);
        btnVerHistorial.setStyle(estiloBoton);
        btnModo.setStyle(estiloBoton);
        btnAyuda.setStyle(estiloBoton);

        txtNombre.setStyle(modoOscuro
            ? "-fx-control-inner-background: #232527; -fx-background-color: #232527; " +
              "-fx-text-fill: #f0f0f0; -fx-prompt-text-fill: #8a9095; " +
              "-fx-border-color: #3f4448; -fx-border-radius: 4; -fx-background-radius: 4;"
            : "");
        areaHistorial.setStyle(modoOscuro
            ? "-fx-control-inner-background: #232527; -fx-background-color: #232527; " +
              "-fx-text-fill: #f0f0f0; -fx-border-color: #3f4448; " +
              "-fx-background-radius: 4;"
            : "");

        for (Label casilla : casillas) {
            casilla.setStyle(estiloCasilla());
        }

        dibujoAhorcado.setModoOscuro(modoOscuro);
        repintarTeclado();
        mostrarIntentos(ultimosRestantes, ultimoMaximo);
    }

    private String estiloTeclaNeutra() {
        return modoOscuro ? ESTILO_TECLA_NEUTRA_OSCURA : ESTILO_TECLA_NEUTRA;
    }

    private String estiloTeclaHover() {
        return modoOscuro ? ESTILO_TECLA_HOVER_OSCURA : ESTILO_TECLA_HOVER;
    }

    private String estiloTeclaUsada() {
        return modoOscuro ? ESTILO_TECLA_USADA_OSCURA : ESTILO_TECLA_USADA;
    }

    private String estiloTeclaAcierto() {
        return modoOscuro ? ESTILO_TECLA_ACIERTO_OSCURA : ESTILO_TECLA_ACIERTO;
    }

    private String estiloCasilla() {
        if (modoOscuro) {
            return "-fx-border-color: #4a4f54; -fx-border-width: 1.5; " +
                   "-fx-background-color: #232527; -fx-font-size: 16px; " +
                   "-fx-font-weight: bold; -fx-text-fill: #f0f0f0;";
        }
        return "-fx-border-color: #555555; -fx-border-width: 1.5; " +
               "-fx-background-color: #ffffff; -fx-font-size: 16px; " +
               "-fx-font-weight: bold; -fx-text-fill: #111111;";
    }

    private String estiloCorazonVacio() {
        return "-fx-font-size: 26px; -fx-text-fill: " +
               (modoOscuro ? "#3a3d40" : "#cfcfcf") + ";";
    }

    private VBox crearTeclado() {
        VBox teclado = new VBox(4);
        teclado.setAlignment(Pos.CENTER);
        teclado.getChildren().addAll(
            crearFilaTeclas(TECLAS_FILA_1),
            crearFilaTeclas(TECLAS_FILA_2),
            crearFilaTeclas(TECLAS_FILA_3)
        );
        return teclado;
    }

    private HBox crearFilaTeclas(String letras) {
        HBox fila = new HBox(4);
        fila.setAlignment(Pos.CENTER);
        for (char letra : letras.toLowerCase(Locale.ROOT).toCharArray()) {
            Label tecla = new Label(String.valueOf(Character.toUpperCase(letra)));
            tecla.setMinSize(30, 30);
            tecla.setPrefSize(30, 30);
            tecla.setAlignment(Pos.CENTER);
            tecla.setStyle(estiloTeclaNeutra());
            tecla.setCursor(Cursor.HAND);
            tecla.setOnMouseClicked(evento -> seleccionarLetra(letra));
            tecla.setOnMouseEntered(evento -> {
                if (!letrasUsadas.contains(letra)) {
                    tecla.setStyle(estiloTeclaHover());
                }
            });
            tecla.setOnMouseExited(evento -> {
                if (!letrasUsadas.contains(letra)) {
                    tecla.setStyle(estiloTeclaNeutra());
                }
            });
            teclas.put(letra, tecla);
            fila.getChildren().add(tecla);
        }
        return fila;
    }

    private void seleccionarLetra(char letra) {
        if (letrasUsadas.contains(letra) || onLetraSeleccionada == null) {
            return;
        }
        onLetraSeleccionada.accept(letra);
    }

    public Parent getRaiz() {
        return raiz;
    }

    public String getNombreJugador() {
        return txtNombre.getText();
    }

    public Button getBtnNuevaPartida() {
        return btnNuevaPartida;
    }

    public Button getBtnVerHistorial() {
        return btnVerHistorial;
    }

    public Button getBtnModo() {
        return btnModo;
    }

    public Button getBtnAyuda() {
        return btnAyuda;
    }

    public void setOnLetraSeleccionada(Consumer<Character> manejador) {
        this.onLetraSeleccionada = manejador;
    }

    public void crearCasillas(int cantidad) {
        casillas.clear();
        contenedorCasillas.getChildren().clear();

        for (int i = 0; i < cantidad; i++) {
            Label casilla = new Label("");
            casilla.setMinSize(36, 36);
            casilla.setPrefSize(36, 36);
            casilla.setAlignment(Pos.CENTER);
            casilla.setStyle(estiloCasilla());
            casillas.add(casilla);
            contenedorCasillas.getChildren().add(casilla);
        }
    }

    public void mostrarPalabra(char[] letras) {
        for (int i = 0; i < casillas.size() && i < letras.length; i++) {
            char c = letras[i];
            if (c == '_') {
                casillas.get(i).setText("");
            } else {
                casillas.get(i).setText(String.valueOf(Character.toUpperCase(c)));
            }
        }
    }

    public void revelarPalabraCompleta(String palabra) {
        if (palabra == null) {
            return;
        }
        for (int i = 0; i < casillas.size() && i < palabra.length(); i++) {
            casillas.get(i).setText(String.valueOf(Character.toUpperCase(palabra.charAt(i))));
        }
    }

    // Muestra las vidas restantes como corazones llenos y las perdidas como corazones vacios
    
    public void mostrarIntentos(int restantes, int maximo) {
        this.ultimosRestantes = restantes;
        this.ultimoMaximo = maximo;

        contenedorCorazones.getChildren().clear();
        int vidas = Math.max(0, Math.min(restantes, maximo));
        for (int i = 0; i < maximo; i++) {
            Label corazon = new Label(i < vidas ? "\u2665" : "\u2661");
            corazon.setStyle(i < vidas ? ESTILO_CORAZON_LLENO : estiloCorazonVacio());
            contenedorCorazones.getChildren().add(corazon);
        }
    }

    // Marca las letras acertadas en verde y las falladas en gris, ambas quedan bloqueadas.
    
    public void mostrarTeclado(Set<Character> acertadas, Set<Character> falladas) {
        letrasAcertadas.clear();
        if (acertadas != null) {
            letrasAcertadas.addAll(acertadas);
        }
        letrasFalladas.clear();
        if (falladas != null) {
            letrasFalladas.addAll(falladas);
        }
        repintarTeclado();
    }

    public void reiniciarTeclado() {
        letrasAcertadas.clear();
        letrasFalladas.clear();
        repintarTeclado();
    }

    private void repintarTeclado() {
        letrasUsadas.clear();
        letrasUsadas.addAll(letrasAcertadas);
        letrasUsadas.addAll(letrasFalladas);

        for (Map.Entry<Character, Label> entrada : teclas.entrySet()) {
            char letra = entrada.getKey();
            Label tecla = entrada.getValue();
            if (letrasAcertadas.contains(letra)) {
                tecla.setStyle(estiloTeclaAcierto());
                tecla.setCursor(Cursor.DEFAULT);
            } else if (letrasFalladas.contains(letra)) {
                tecla.setStyle(estiloTeclaUsada());
                tecla.setCursor(Cursor.DEFAULT);
            } else {
                tecla.setStyle(estiloTeclaNeutra());
                tecla.setCursor(Cursor.HAND);
            }
        }
    }

    public void actualizarAhorcado(int errores) {
        dibujoAhorcado.actualizar(errores);
    }

// vista solo pinta el mensaje
    public void mostrarMensaje(String texto) {
        lblMensaje.setText(texto);
    }

    public void mostrarHistorial(List<RegistroPartida> registros) {
        areaHistorial.setVisible(true);
        areaHistorial.setManaged(true);
        if (registros == null || registros.isEmpty()) {
            areaHistorial.setText("No hay partidas guardadas.");
            return;
        }
        StringBuilder sb = new StringBuilder();
        for (RegistroPartida r : registros) {
            sb.append(r.aLinea()).append(System.lineSeparator());
        }
        areaHistorial.setText(sb.toString());
    }

    public void mostrarTextoHistorial(String texto) {
        areaHistorial.setVisible(true);
        areaHistorial.setManaged(true);
        areaHistorial.setText(texto);
    }

// Vista solo pinta el mensaje
    public void mostrarInfoLetra(String texto) {
        lblInfoLetra.setText(texto);
    }

    public void mostrarAyuda() {
        Alert ayuda = new Alert(Alert.AlertType.INFORMATION);
        ayuda.setTitle("Como jugar");
        ayuda.setHeaderText("Como jugar a Hangman");
        ayuda.setContentText(
            "Objetivo: descubre la palabra secreta antes de que se complete el ahorcado.\n\n" +
            "1. Escribe tu nombre (sin comas) y pulsa Nueva partida.\n" +
            "2. Pulsa una letra en el teclado fisico o haz clic en el teclado virtual.\n" +
            "3. Si la letra esta en la palabra, se revela en las casillas.\n" +
            "4. Si no esta, pierdes un intento y aparece una parte del ahorcado.\n" +
            "5. Tienes 6 intentos: al llegar a 6 errores pierdes la partida.\n" +
            "6. Ganas al descubrir todas las letras de la palabra.\n" +
            "7. Las letras repetidas o los caracteres invalidos no descuentan intentos.\n" +
            "8. Al terminar, el resultado se guarda automaticamente en el historial.\n\n" +
            "Ayudas visuales:\n" +
            "- Letras verdes: acertadas. Letras grises: falladas.\n" +
            "- Los corazones muestran las vidas que te quedan.\n" +
            "- El boton Modo oscuro cambia el tema de la interfaz."
        );
        ayuda.getDialogPane().setPrefWidth(560);

        Window ventana = raiz.getScene() == null ? null : raiz.getScene().getWindow();
        if (ventana != null) {
            ayuda.initOwner(ventana);
        }

        if (modoOscuro) {
            ayuda.getDialogPane().setStyle("-fx-background-color: #1f2123;");
            ayuda.setOnShown(evento -> {
                ayuda.getDialogPane().lookupAll(".label").forEach(nodo ->
                    nodo.setStyle("-fx-text-fill: #e6e6e6;")
                );
                ayuda.getDialogPane().lookupAll(".button").forEach(nodo ->
                    nodo.setStyle(
                        "-fx-background-color: #2a2d30; -fx-text-fill: #e6e6e6; " +
                        "-fx-border-color: #3f4448; -fx-border-radius: 4; -fx-background-radius: 4;"
                    )
                );
            });
        }

        ayuda.showAndWait();
    }

    public void enfocarJuego() {
        raiz.requestFocus();
    }
}
