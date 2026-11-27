package com.drivingcr.controlador;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.drivingcr.modelo.ModeloJuego;
import com.drivingcr.vista.VistaAudio;
import com.drivingcr.vista.VistaCabina;

/** Lee el teclado y coordina el modelo, la vista de cabina y el audio. */
public final class ControladorJuego {
    // El argumento false inicia en Fácil; true inicia en Experto.
    private final ModeloJuego modelo = new ModeloJuego(false);
    private final VistaCabina cabina = new VistaCabina();
    private final VistaAudio audioVista = new VistaAudio();
    private boolean experto = false;

    /** LibGDX llama a este método en cada cuadro de la ventana. */
    public void dibujar() {
        revisarTeclasEspeciales();
        ModeloJuego.DireccionVista direccionMirada = leerDireccionMirada();

        // El tiempo se mide en segundos. El límite evita un salto grande después de una pausa.
        float segundosDesdeUltimoCuadro = Math.min(Gdx.graphics.getDeltaTime(), 0.05f);
        modelo.actualizar(segundosDesdeUltimoCuadro, direccionMirada);
        revisarBocina();

        // Las vistas muestran el estado que el modelo acaba de actualizar.
        audioVista.actualizar(modelo);
        cabina.dibujar(modelo);
    }

    /** Revisa las teclas que se pulsan una sola vez, como R o Tab. */
    private void revisarTeclasEspeciales() {
        if (Gdx.input.isKeyJustPressed(Input.Keys.TAB)) {
            experto = !experto;
            modelo.reiniciar(experto);
        }
        if (Gdx.input.isKeyJustPressed(Input.Keys.R)) {
            modelo.reiniciar(experto);
        }
        if (Gdx.input.isKeyJustPressed(Input.Keys.P)) {
            modelo.alternarDepuracion();
        }
        if (Gdx.input.isKeyJustPressed(Input.Keys.L)) {
            modelo.ajustarFactorEnfriamiento(0.1f);
        }
        if (Gdx.input.isKeyJustPressed(Input.Keys.J)) {
            modelo.ajustarFactorEnfriamiento(-0.1f);
        }
    }

    /** Devuelve el espejo que se está mirando mientras se mantiene una tecla. */
    private ModeloJuego.DireccionVista leerDireccionMirada() {
        ModeloJuego.DireccionVista direccionVista = ModeloJuego.DireccionVista.FRENTE;
        boolean mirarIzquierda = Gdx.input.isKeyPressed(Input.Keys.A) || Gdx.input.isKeyPressed(Input.Keys.LEFT);
        boolean mirarDerecha = Gdx.input.isKeyPressed(Input.Keys.D) || Gdx.input.isKeyPressed(Input.Keys.RIGHT);
        if (mirarIzquierda && !mirarDerecha) {
            direccionVista = ModeloJuego.DireccionVista.IZQUIERDA;
        } else if (mirarDerecha && !mirarIzquierda) {
            direccionVista = ModeloJuego.DireccionVista.DERECHA;
        }
        return direccionVista;
    }

    /** Toca la bocina solo al comenzar una pulsación de Espacio, no mientras se mantiene. */
    private void revisarBocina() {
        if (modelo.obtenerEstadoJuego() == ModeloJuego.EstadoJuego.EN_JUEGO
                && Gdx.input.isKeyJustPressed(Input.Keys.SPACE)) {
            modelo.presionarBocina();
        }
    }

    /** Libera la memoria de los dibujos y sonidos al cerrar el juego. */
    public void liberarRecursos() { audioVista.liberarRecursos(); cabina.liberarRecursos(); }
}
