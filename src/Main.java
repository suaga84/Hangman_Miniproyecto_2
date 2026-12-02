import controlador.Controlador;
import java.nio.file.Path;
import java.util.Optional;
import javafx.application.Application;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.ButtonBar;
import javafx.scene.control.ButtonType;
import javafx.stage.Stage;
import javafx.stage.WindowEvent;
import persistencia.RepositorioHistorial;
import persistencia.RepositorioPalabras;
import vista.Vista;

public class Main extends Application {

    @Override
    public void start(Stage stage) {
        Vista vista = new Vista();
        RepositorioPalabras repoPalabras = new RepositorioPalabras(Path.of("palabras.txt"));
        RepositorioHistorial repoHistorial = new RepositorioHistorial(Path.of("historial.txt"));
        Controlador controlador = new Controlador(vista, repoPalabras, repoHistorial);

        Scene escena = new Scene(vista.getRaiz(), 900, 680);
        controlador.iniciar(escena);

        stage.setTitle("Hangman El ahorcado");
        stage.setScene(escena);
        stage.setMinWidth(820);
        stage.setMinHeight(620);
        stage.setOnCloseRequest(evento -> confirmarCierre(stage, evento));
        stage.show();
        stage.centerOnScreen();
    }

    private void confirmarCierre(Stage stage, WindowEvent evento) {
        Alert alerta = new Alert(Alert.AlertType.CONFIRMATION);
        alerta.setTitle("Confirmar cierre");
        alerta.setHeaderText("Seguro que quieres cerrar el juego?");
        alerta.setContentText("La partida en curso no se guardara si aun no ha terminado.");
        alerta.initOwner(stage);

        ButtonType btnCerrar = new ButtonType("Si, cerrar", ButtonBar.ButtonData.OK_DONE);
        ButtonType btnCancelar = new ButtonType("Cancelar", ButtonBar.ButtonData.CANCEL_CLOSE);
        alerta.getButtonTypes().setAll(btnCerrar, btnCancelar);

        Optional<ButtonType> respuesta = alerta.showAndWait();
        if (respuesta.isEmpty() || respuesta.get() != btnCerrar) {
            evento.consume();
        }
    }

    public static void main(String[] args) {
        launch(args);
    }
}