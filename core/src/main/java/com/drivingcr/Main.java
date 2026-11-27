package com.drivingcr;

import com.badlogic.gdx.ApplicationAdapter;
import com.drivingcr.controlador.ControladorJuego;

/** Punto de entrada que LibGDX usa para iniciar el juego. */
public class Main extends ApplicationAdapter {
    private ControladorJuego controlador;

    // Estos tres nombres los exige LibGDX; no se deben traducir ni renombrar.
    @Override public void create() { controlador = new ControladorJuego(); }
    @Override public void render() { controlador.dibujar(); }
    @Override public void dispose() { controlador.liberarRecursos(); }
}
