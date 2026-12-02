# Hangman El Ahorcado

Miniproyecto 2: juego Hangman desarrollado en Java con JavaFX, con la estructura MVC.

Integrantes del grupo:
- Gabriel Popayan (2540584)
- Santiago Suarez (2538883)

## Caracteristicas
- Interfaz grafica con JavaFX.
- Se elige una palabra secreta al azar desde "palabras.txt".
- Hay 6 intentos por partida.
- El ahorcado va apareciendo poco a poco por cada fallo.
- Iconos de corazones rojos para las vidas restantes y grises para las perdidas.
- El teclado virtual tiene:
  - Letras en verde las que sean acertadas.
  - Letras incorrectas se colorean de gris.
  - Letras que ya fueron usadas estaran bloqueadas porque no se pueden volver a pulsar.
- se puede jugar con el teclado fisico o haciendo clic en el teclado virtual.
- Hay un modo claro y el modo oscuro.
- Historial de partidas se guardan en "historial.txt" y se puede ver desde la aplicacion.
- Hay una confirmacion antes de cerrar la ventana con una ventana emergente.

## Reglas del juego
1. Escribe tu nombre (no puede estar vacio ni contener comas) y pulsa nueva partida.
2. Pulsa una letra o haz clic en el teclado virtual.
3. Si la letra esta en la palabra, se revela en las casillas.
4. Si no esta, se pierde un intento y aparece una parte del ahorcado.
5. Las letras repetidas o los caracteres no validos no descuentan intentos.
6. Ganas al descubrir toda la palabra y pierdes al llegar a 6 errores.
7. Al terminar, el resultado se guarda automaticamente en el historial.

## Estructura del proyecto
Miniproyecto_2_Hangman:
src es la carpeta donde estara las carpetas principales como modelo, vista y controlador
  Main.java                      
  1. controlador:
  - Controlador.java: Los eventos, clics y coordinacion con la estructura MVC
  2. modelo:
  - Partida.java: Reglas y estado de la partida
  - EstadoPartida.java: EN_CURSO, VICTORIA, DERROTA
  - ResultadoJugada.java: ACIERTO, ERROR, REPETIDA, INVALIDA, PARTIDA_TERMINADA
  3. vista:
  - Vista.java: interfaz grafica y temas
  - DibujoAhorcado.java: Dibujo del ahorcado en Canvas
  4. persistencia:
  - RepositorioPalabras.java: lectura de palabras.txt
  - RepositorioHistorial.java: Lectura/escritura de historial.txt
  - RegistroPartida.java: Registro de una partida
  - PalabrasNoDisponiblesException.java
palabras.txt: es la lista de palabras del juego
historial.txt: Historial generado al jugar
.gitignore
README.md

## Requisitos
- JDK 27 o compatible con el SDK de JavaFX usado.
- JavaFX SDK 27.0.1.1.
- Opcional: Visual Studio Code con el Extension Pack for Java.

## Como ejecutar
Importante: ejecutar siempre desde la raiz del proyecto porque "palabras.txt" e "historial.txt" se buscan con rutas relativas

1. tener instalado la Extension Pack for Java en vscode
2. Revisar que .vscode/settings.json y .vscode/launch.json tengan la ruta correcta del SDK de JavaFX para no tener problemas al lanzar el juego
3. Abrir Main.java y pulsar F5, o usar Run y Launch Main

## Formato de los archivos de datos

### palabras.txt
Una palabra por linea y en minusculas:
- computador
- algoritmo
- ventana

Las palabras estan escritas sin tildes ni ñ para que puedan formarse con el teclado de la A a la Z del juego.

### historial.txt
Cada partida se va a guardar en una linea con formato:
nombre,palabra,resultado,errores

Por ejemplo:
lohar,ventana,Victoria,4
kirk,nube,Derrota,6

El archivo se crea automaticamente si no existe.
