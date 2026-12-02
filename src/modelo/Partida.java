package modelo;

import java.util.Arrays;
import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.Set;

public class Partida{
    public static final int MAX_ERRORES = 6;

    private final String palabraSecreta;
    private final char[] letrasReveladas;
    private final Set<Character> letrasProbadas;
    private int errores;
    private EstadoPartida estado;

    public Partida(String palabraSecreta){
        if (palabraSecreta == null || palabraSecreta.isBlank()){
            throw new IllegalArgumentException("la palabra secreta no puede ser null");
        }
        this.palabraSecreta = palabraSecreta.trim().toLowerCase();
        this.letrasReveladas = new char[this.palabraSecreta.length()];
        Arrays.fill(this.letrasReveladas, '_');
        this.letrasProbadas = new LinkedHashSet<>();
        this.errores = 0;
        this.estado = EstadoPartida.EN_CURSO;   
    }
// Procesar letras
    public ResultadoJugada procesarLetra(char letra) {
        if (estaTerminada()) {
            return ResultadoJugada.PARTIDA_TERMINADA;
        }
        char normalizada = Character.toLowerCase(letra);
        if (!esLetraValida(normalizada)) {
            return ResultadoJugada.INVALIDA;
        }
        if (letrasProbadas.contains(normalizada)) {
            return ResultadoJugada.REPETIDA;
        }

        letrasProbadas.add(normalizada); // Si la letra es nueva
        int apariciones = contarApariciones(normalizada);

        if (apariciones > 0) {
            for (int i = 0; i < palabraSecreta.length(); i++) {
                if (palabraSecreta.charAt(i) == normalizada) {
                    letrasReveladas[i] = normalizada;
                }
            }
            if (palabraCompleta()) {
                estado = EstadoPartida.VICTORIA;
            }
            return ResultadoJugada.ACIERTO;
        } else { // Si la letra no hace parte de la palabra
            errores++;
            if (errores >= MAX_ERRORES) {
                estado = EstadoPartida.DERROTA;
            }
            return ResultadoJugada.ERROR;
        }
    }

    public int contarApariciones(char letra) {
        char objetivo = Character.toLowerCase(letra);
        int contador = 0;
        for (int i = 0; i < palabraSecreta.length(); i++) {
            if (palabraSecreta.charAt(i) == objetivo) {
                contador++;
            }
        }
        return contador;
    }

    public boolean esLetraValida(char letra) {
        return letra >= 'a' && letra <= 'z';
    }

    private boolean palabraCompleta() {
        for (char c : letrasReveladas) {
            if (c == '_') {
                return false;
            }
        }
        return true;
    }

    public String getPalabraSecreta() {
        return palabraSecreta;
    }

    public char[] getLetrasReveladas() {
        return Arrays.copyOf(letrasReveladas, letrasReveladas.length);
    }

    public Set<Character> getLetrasProbadas() {
        return Collections.unmodifiableSet(letrasProbadas);
    }

    public int getErrores() {
        return errores;
    }

    public int getIntentosRestantes() {
        return Math.max(0, MAX_ERRORES - errores);
    }

    public EstadoPartida getEstado() {
        return estado;
    }

    public boolean estaTerminada() {
        return estado != EstadoPartida.EN_CURSO;
    }
}




