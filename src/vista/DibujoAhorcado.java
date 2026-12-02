package vista;

import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;

// Dibuja la horca y va mostrando las partes del muneco segun los errores cometidos

public class DibujoAhorcado extends Canvas {
    private static final double ANCHO = 240;
    private static final double ALTO = 300;
    private static final int MAX_PARTES = 6;

    private static final Color COLOR_ESTRUCTURA = Color.web("#8B5A2B");
    private static final Color COLOR_MUNECO = Color.web("#37474f");
    private static final Color COLOR_ESTRUCTURA_OSCURA = Color.web("#c08a52");
    private static final Color COLOR_MUNECO_OSCURO = Color.web("#cfd8dc");
    private static final Color COLOR_DERROTA = Color.web("#c62828");

    private boolean modoOscuro;
    private int ultimosErrores;

    public DibujoAhorcado() {
        super(ANCHO, ALTO);
        actualizar(0);
    }

    
    //Redibuja el ahorcado mostrando una parte del muneco por cada error
    
    // errores cantidad de errores cometidos (0 a 6)
     
    public void actualizar(int errores) {
        this.ultimosErrores = Math.max(0, Math.min(errores, MAX_PARTES));

        GraphicsContext gc = getGraphicsContext2D();
        gc.clearRect(0, 0, ANCHO, ALTO);

        dibujarEstructura(gc);

        gc.setStroke(ultimosErrores >= MAX_PARTES
            ? COLOR_DERROTA
            : (modoOscuro ? COLOR_MUNECO_OSCURO : COLOR_MUNECO));
        gc.setLineWidth(4);
        dibujarMuneco(gc, ultimosErrores);
    }

    public void setModoOscuro(boolean oscuro) {
        this.modoOscuro = oscuro;
        actualizar(ultimosErrores);
    }

    private void dibujarEstructura(GraphicsContext gc) {
        gc.setStroke(modoOscuro ? COLOR_ESTRUCTURA_OSCURA : COLOR_ESTRUCTURA);
        gc.setLineWidth(5);

        // Base
        gc.strokeLine(25, 275, 215, 275);
        // Poste vertical
        gc.strokeLine(65, 275, 65, 25);
        // Viga horizontal
        gc.strokeLine(65, 25, 170, 25);
        // Soporte diagonal
        gc.strokeLine(65, 55, 100, 25);
        // Cuerda
        gc.strokeLine(170, 25, 170, 60);
    }

    private void dibujarMuneco(GraphicsContext gc, int partes) {
        if (partes >= 1) {
            gc.strokeOval(145, 60, 50, 50); // Cabeza
        }
        if (partes >= 2) {
            gc.strokeLine(170, 110, 170, 190); // Tronco
        }
        if (partes >= 3) {
            gc.strokeLine(170, 125, 135, 160); // Brazo izquierdo
        }
        if (partes >= 4) {
            gc.strokeLine(170, 125, 205, 160); // Brazo derecho
        }
        if (partes >= 5) {
            gc.strokeLine(170, 190, 140, 240); // Pierna izquierda
        }
        if (partes >= 6) {
            gc.strokeLine(170, 190, 200, 240); // Pierna derecha
        }
    }
}
