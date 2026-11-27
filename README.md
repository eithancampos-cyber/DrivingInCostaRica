# Driving in Costa Rica

Prototipo hecho con [LibGDX](https://libgdx.com/) y Java.

## Cómo jugar

Sobrevive la hora pico. Escucha de qué lado se acerca una moto, mantén la tecla para mirar ese espejo y toca la bocina cuando la moto aparezca. Mirar a los lados desvía el auto hacia la orilla; mirar al frente permite enderezarlo. Ganas si llegas de las 5:00 a las 7:00 p. m.

- **Mantén A o ←:** mira el espejo izquierdo.
- **Mantén D o →:** mira el espejo derecho.
- **Suelta la tecla:** vuelve a mirar al frente.
- **Espacio:** toca la bocina una vez.
- **R:** vuelve a empezar.
- **Tab:** cambia entre Fácil y Experto y reinicia la partida.
- **F1:** muestra el panel de depuración.
- **F2 / F3:** aumenta o reduce el enfriamiento de la bocina para ajustar la dificultad.

## Organización del código

- `modelo`: contiene las reglas de la partida, las motos, la bocina, el desvío y la configuración.
- `vista`: dibuja la cabina y reproduce los sonidos.
- `controlador`: lee el teclado y conecta el modelo con las vistas.
- `assets/configuracion/niveles.json`: contiene los valores de Fácil y Experto.
- `assets/sonidos/`: contiene los sonidos temporales del prototipo.

Los parámetros están centralizados en el archivo JSON para poder probar cambios sin buscarlos por todo el código.

Para entender las clases, los métodos y los conceptos de Java/LibGDX, consulta [GUIA_PARA_APRENDER.md](GUIA_PARA_APRENDER.md).

## Cómo ejecutar

Desde PowerShell, abre la carpeta del proyecto y ejecuta:

```powershell
.\gradlew.bat lwjgl3:run
```

La primera ejecución puede tardar mientras Gradle descarga las dependencias.
