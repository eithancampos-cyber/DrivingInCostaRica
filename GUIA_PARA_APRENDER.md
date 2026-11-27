# Guía para entender y ampliar el código

Esta guía explica la estructura del prototipo con palabras sencillas. El juego está hecho en Java con LibGDX.

## Por dónde empieza el juego

1. `Lwjgl3Launcher` abre una ventana de escritorio.
2. LibGDX crea `Main` y llama a `create()` una vez al iniciar.
3. En cada cuadro de la ventana, LibGDX llama a `render()`.
4. `Main.render()` le pide al `ControladorJuego` que procese ese cuadro.
5. Al cerrar el juego, LibGDX llama a `dispose()` para liberar memoria.

`create`, `render` y `dispose` se quedan en inglés porque son nombres que LibGDX exige. Los demás métodos y nombres del proyecto están en español.

## Qué hace cada carpeta

### `modelo`

Contiene las reglas y datos de la partida. Aquí se decide cuándo aparece una moto, cuánto dura su aviso, cuándo se permite pitar y qué ocurre si el auto se desvía.

- `ModeloJuego`: controla el tiempo, las motos, la bocina, el desvío y el resultado de la partida.
- `EventoMoto`: guarda el lado, la fase y la intensidad de una moto.
- `ConfiguracionNivel`: lee los valores de dificultad del archivo JSON.

### `controlador`

`ControladorJuego` lee el teclado. Le dice al modelo qué espejo estás mirando y luego pide a las vistas que dibujen y reproduzcan los sonidos.

### `vista`

- `VistaCabina` dibuja el parabrisas, los espejos, la carretera y los mensajes de fin.
- `VistaAudio` reproduce los sonidos que el modelo dejó en su lista de avisos.

## Conceptos de Java que verás

- **Clase:** una plantilla que agrupa datos y métodos. `ModeloJuego` y `EventoMoto` son clases.
- **Objeto:** una instancia de una clase. `new EventoMoto(...)` crea un objeto moto. `new` significa “crear”.
- **Campo:** un dato que guarda un objeto. Por ejemplo, `moto.intensidad`.
- **Método:** una acción con nombre, como `reiniciar()` o `presionarBocina()`.
- **Parámetro:** un dato que se entrega a un método. En `actualizar(segundos, direccion)`, esos dos valores son parámetros.
- **`this`:** significa “este objeto”. `this.nombre` es el campo `nombre` del objeto actual.
- **`extends`:** indica que una clase hereda funciones de otra clase. `Main` hereda de `ApplicationAdapter`.
- **`@Override`:** indica que una clase reemplaza un método de su clase padre. LibGDX llama a `create`, `render` y `dispose` en momentos específicos.
- **`private`:** solo se puede usar desde la misma clase. Sirve para proteger detalles internos.
- **`public`:** otras clases pueden usarlo.
- **`final`:** indica que esa referencia no se reemplaza por otra. Si ves `final Array`, la lista sigue pudiendo cambiar por dentro.
- **`boolean`:** solo puede valer `true` o `false`.
- **`float`:** número con decimales, útil para tiempo y movimiento.
- **`enum`:** una lista cerrada de opciones. `DireccionVista` puede ser `FRENTE`, `IZQUIERDA` o `DERECHA`.
- **`if / else`:** elige qué hacer según una condición.
- **`for`:** repite un bloque de código varias veces.
- **`return`:** devuelve un valor o termina el método en ese punto.

## Ideas de LibGDX que aparecen

- `Gdx.input`: consulta el teclado. `isKeyPressed` es verdadero mientras mantienes una tecla; `isKeyJustPressed` solo es verdadero en el instante de pulsarla.
- `Gdx.graphics.getDeltaTime()`: segundos transcurridos desde el cuadro anterior. Usar segundos hace que el movimiento no dependa de cuántos cuadros por segundo tenga la computadora.
- `OrthographicCamera` y `FitViewport`: crean una cámara 2D y ajustan la imagen para que conserve su proporción.
- `Gdx.gl.glClear(...)`: limpia la imagen del cuadro anterior antes de dibujar el siguiente.
- `Array<T>`: lista de LibGDX. `T` indica qué tipo de dato guarda. Por ejemplo, `Array<EventoMoto>` guarda motos.
- En `Array<Float>`, `Float` es la versión que permite guardar un número decimal dentro de una lista.
- En esta lista, `add` agrega un elemento, `get` lo lee, `size` indica cuántos elementos hay y `removeIndex` lo quita por posición.
- `MathUtils.random(min, max)`: elige un número aleatorio entre dos límites.
- `MathUtils.clamp(valor, minimo, maximo)`: mantiene un valor dentro de esos límites.
- `Math.min`, `Math.max` y `Math.abs`: eligen el menor, el mayor o el valor sin signo de un número.
- `ShapeRenderer`: dibuja rectángulos, círculos y triángulos. Las llamadas de dibujo van entre `begin()` y `end()`.
- `SpriteBatch` y `BitmapFont`: dibujan texto en pantalla.
- `Sound.play(volumen, tono, paneo)`: reproduce un sonido. El paneo lo mueve hacia el altavoz izquierdo o derecho.
- `Sound.loop(...)`: repite un sonido. Devuelve un número que identifica esa reproducción y permite cambiar su volumen o detenerla.

Los métodos de LibGDX, como `getDeltaTime()`, se llaman en inglés porque forman parte de esa biblioteca. No hace falta traducirlos.

## Dónde agregar algo nuevo

| Quieres agregar… | Empieza en… |
| --- | --- |
| Una regla del juego | `ModeloJuego` |
| Una tecla o una acción del jugador | `ControladorJuego` |
| Un dibujo o un mensaje en pantalla | `VistaCabina` |
| Un efecto de sonido | `VistaAudio` y un archivo en `assets/sonidos/` |
| Un valor de Fácil o Experto | `assets/configuracion/niveles.json` |

### Qué significan los valores del archivo de niveles

Los tiempos están en segundos. Por ejemplo, `duracionPartida: 180` significa tres minutos.

| Campo | Significado |
| --- | --- |
| `intervaloMotoMin` / `intervaloMotoMax` | Tiempo mínimo y máximo antes de que aparezca otra moto. |
| `duracionAviso` | Cuánto dura el sonido de aviso antes de que la moto se vea en el espejo. |
| `duracionVentana` | Cuánto tiempo tienes para pitar cuando la moto aparece en el espejo. |
| `enfriamientoBocina` | Tiempo que la bocina queda enfriándose después de usarla. |
| `pitidosParaSobrecalentar` | Cuántas veces puedes pitar dentro de la ventana de sobrecalentamiento. |
| `ventanaSobrecalentamiento` | Periodo en el que se cuentan los pitidos rápidos. |
| `bloqueoSobrecalentamiento` | Cuánto dura el bloqueo después de sobrecalentar la bocina. |
| `tiempoHastaOrilla` | Cuántos segundos mirando a un lado hacen que el auto se salga. |
| `tiempoParaEnderezar` | Cuántos segundos mirando al frente hacen que el desvío vuelva a cero. |
| `duracionPartida` | Tiempo que debes sobrevivir para ganar. |

Ejemplo de la forma de escribir un método que limita un número entre 0 y 1:

```java
private float limitarEntreCeroYUno(float valor) {
    return Math.max(0f, Math.min(1f, valor));
}
```

`private` significa que el método se usa dentro de esa clase. `float` antes del nombre dice que devuelve un número decimal. `valor` es la información que recibe. El cuerpo del método va entre llaves `{ }`.

### Ejemplo: agregar una acción para una tecla

En `ControladorJuego`, dentro de `revisarTeclasEspeciales()`, podrías agregar:

```java
if (Gdx.input.isKeyJustPressed(Input.Keys.F4)) {
    mostrarMensajeEnConsola();
}
```

Y dentro de la clase `ControladorJuego`, fuera de `revisarTeclasEspeciales()`, podrías escribir el método:

```java
private void mostrarMensajeEnConsola() {
    Gdx.app.log("Juego", "¡Mi primer método!");
}
```

La primera parte detecta F4 y llama al método. La segunda parte define qué hace el método. `void` significa que no devuelve un resultado. `Gdx.app.log` escribe el mensaje en la consola de IntelliJ o de Gradle.

## Consejo para agregar código

Agrega una cosa pequeña a la vez. Primero decide si es una regla, una entrada del teclado, un dibujo o un sonido; luego ponla en la carpeta correspondiente. Si agregas un método, dale un nombre que describa la acción y escribe qué recibe y qué devuelve.
