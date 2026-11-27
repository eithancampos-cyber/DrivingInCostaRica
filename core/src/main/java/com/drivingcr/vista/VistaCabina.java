package com.drivingcr.vista;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.utils.viewport.FitViewport;
import com.drivingcr.modelo.ModeloJuego;
import com.drivingcr.modelo.EventoMoto;

/** Dibuja la cabina, la carretera, los espejos y la pantalla final. */
public final class VistaCabina {
    // El juego usa una pantalla virtual de 320 por 180 puntos.
    private static final float ANCHO = 320f, ALTO = 180f;
    // FitViewport conserva la proporción de la imagen al cambiar el tamaño de ventana.
    private final FitViewport marcoVirtual;
    // ShapeRenderer dibuja figuras; SpriteBatch y BitmapFont dibujan texto.
    private final ShapeRenderer dibujador = new ShapeRenderer();
    private final SpriteBatch lote = new SpriteBatch();
    private final BitmapFont fuente = new BitmapFont();
    private float tiempoVisual;

    public VistaCabina() {
        OrthographicCamera camara = new OrthographicCamera();
        marcoVirtual = new FitViewport(ANCHO, ALTO, camara);
        fuente.getData().setScale(0.62f);
    }

    public void dibujar(ModeloJuego modelo) {
        tiempoVisual += Gdx.graphics.getDeltaTime();
        // Ajusta la pantalla virtual al tamaño actual de la ventana.
        marcoVirtual.update(Gdx.graphics.getWidth(), Gdx.graphics.getHeight(), true);
        marcoVirtual.apply();
        dibujador.setProjectionMatrix(marcoVirtual.getCamera().combined);
        lote.setProjectionMatrix(marcoVirtual.getCamera().combined);
        Gdx.gl.glClearColor(0.02f, 0.02f, 0.025f, 1f);
        Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT);

        if (modelo.obtenerEstadoJuego() != ModeloJuego.EstadoJuego.EN_JUEGO) dibujarFinal(modelo);
        else if (modelo.obtenerDireccionVista() == ModeloJuego.DireccionVista.FRENTE) dibujarFrente(modelo);
        else dibujarEspejo(modelo);
        if (modelo.estaDepuracionActivada()) dibujarDepuracion(modelo);
    }

    private void dibujarFrente(ModeloJuego modelo) {
        // Las coordenadas del dibujo usan la pantalla virtual de 320 x 180.
        float desvio = modelo.obtenerDesvio();
        dibujador.begin(ShapeRenderer.ShapeType.Filled);
        dibujador.setColor(0.40f, 0.68f, 0.80f, 1f);
        dibujador.rect(0f, 58f, ANCHO, 122f);
        dibujador.setColor(0.12f, 0.37f, 0.24f, 1f);
        dibujador.rect(0f, 53f, ANCHO, 32f);
        // La carretera en perspectiva se desplaza según el desvío del auto.
        float desplazamientoAbajo = -desvio * 35f;
        float desplazamientoArriba = -desvio * 15f;
        float izquierdaAbajo = 20f + desplazamientoAbajo, derechaAbajo = 300f + desplazamientoAbajo;
        float izquierdaArriba = 126f + desplazamientoArriba, derechaArriba = 194f + desplazamientoArriba;
        dibujador.setColor(0.28f, 0.29f, 0.30f, 1f);
        dibujarCuadrilatero(izquierdaAbajo, 35f, derechaAbajo, 35f, derechaArriba, 90f, izquierdaArriba, 90f);
        dibujador.setColor(0.83f, 0.75f, 0.52f, 1f);
        dibujarCuadrilatero(izquierdaAbajo, 35f, izquierdaAbajo + 6f, 35f, izquierdaArriba + 2f, 90f, izquierdaArriba, 90f);
        dibujarCuadrilatero(derechaAbajo - 6f, 35f, derechaAbajo, 35f, derechaArriba, 90f, derechaArriba - 2f, 90f);
        dibujador.setColor(0.92f, 0.87f, 0.67f, 1f);
        for (int i = 0; i < 5; i++) {
            float y = 38f + i * 12f;
            float ancho = 1.5f + i * 0.7f;
            float x = 160f + desplazamientoAbajo * (1f - i * 0.13f);
            dibujador.rect(x - ancho, y, ancho * 2f, 4f + i * 1.2f);
        }

        // Las líneas de la orilla vibran cuando el auto se desvía demasiado.
        if (Math.abs(desvio) > 0.4f) {
            float intensidad = (Math.abs(desvio) - 0.4f) / 0.6f;
            for (int i = 0; i < 9; i++) {
                float shake = (float) Math.sin(tiempoVisual * 72f + i) * intensidad * 3f;
                float y = 37f + i * 6f;
                dibujador.setColor(1f, 0.82f, 0.35f, 0.35f + intensidad * 0.6f);
                dibujador.rect(izquierdaAbajo + i * 11f + shake, y, 2f, 3f);
                dibujador.rect(derechaAbajo - i * 11f - shake, y, 2f, 3f);
            }
        }
        // Los pilares del parabrisas y el tablero enmarcan la vista frontal.
        dibujador.setColor(0.075f, 0.075f, 0.08f, 1f);
        dibujador.triangle(0f, 95f, 0f, 180f, 35f, 180f);
        dibujador.triangle(320f, 95f, 320f, 180f, 285f, 180f);
        dibujador.rect(0f, 0f, ANCHO, 35f);
        dibujador.setColor(0.10f, 0.10f, 0.11f, 1f);
        dibujador.rect(14f, 30f, 292f, 8f);
        dibujador.setColor(0.04f, 0.04f, 0.045f, 1f);
        dibujador.circle(160f, 24f, 19f);
        dibujador.setColor(0.28f, 0.28f, 0.29f, 1f);
        dibujador.circle(160f, 24f, 15f);
        dibujador.end();

        float minutosRelojJuego = 17f * 60f + 120f * Math.min(1f, modelo.obtenerTiempoTranscurrido() / modelo.obtenerConfiguracion().duracionPartida);
        int hora = ((int) minutosRelojJuego / 60) % 24;
        int minuto = (int) minutosRelojJuego % 60;
        String reloj = String.format("%d:%02d PM", hora > 12 ? hora - 12 : hora, minuto);
        lote.begin();
        fuente.setColor(0.9f, 0.84f, 0.57f, 1f);
        fuente.draw(lote, reloj, 146f, 28f);
        lote.end();
    }

    private void dibujarEspejo(ModeloJuego modelo) {
        // Solo se dibuja el espejo que el jugador está mirando.
        boolean ladoIzquierdo = modelo.obtenerDireccionVista() == ModeloJuego.DireccionVista.IZQUIERDA;
        EventoMoto moto = modelo.obtenerMoto(ladoIzquierdo ? EventoMoto.Lado.IZQUIERDA : EventoMoto.Lado.DERECHA);
        dibujador.begin(ShapeRenderer.ShapeType.Filled);
        dibujador.setColor(0.075f, 0.08f, 0.085f, 1f);
        dibujador.rect(0f, 0f, ANCHO, ALTO);
        dibujador.setColor(0.025f, 0.025f, 0.03f, 1f);
        dibujador.rect(7f, 27f, 306f, 132f);
        dibujador.setColor(0.16f, 0.27f, 0.26f, 1f);
        dibujador.rect(12f, 88f, 296f, 66f);
        dibujador.setColor(0.36f, 0.35f, 0.31f, 1f);
        dibujador.rect(12f, 32f, 296f, 56f);
        dibujador.setColor(0.75f, 0.70f, 0.53f, 1f);
        dibujador.rect(12f, 84f, 296f, 3f);
        for (int i = 0; i < 7; i++) {
            float x = 22f + (i * 43f + tiempoVisual * 28f) % 260f;
            dibujador.setColor(0.12f, 0.30f, 0.18f, 1f);
            dibujador.rect(x, 88f, 4f, 26f + (i % 3) * 12f);
            dibujador.circle(x + 2f, 112f + (i % 3) * 12f, 10f + (i % 2) * 4f);
        }
        if (moto != null && moto.fase == EventoMoto.Fase.AVISO) {
            dibujador.setColor(1f, 0.88f, 0.5f, moto.intensidad);
            dibujador.circle(ladoIzquierdo ? 76f : 244f, 98f, 2.4f);
        } else if (moto != null && moto.fase == EventoMoto.Fase.VENTANA) {
            dibujarMoto(ladoIzquierdo ? 48f : 245f, 52f, moto.intensidad);
        }
        // El marco del espejo y la puerta quedan por encima de la imagen reflejada.
        dibujador.setColor(0.025f, 0.025f, 0.03f, 1f);
        dibujador.rect(0f, 0f, ANCHO, 26f);
        dibujador.rect(0f, 27f, 11f, 132f);
        dibujador.rect(309f, 27f, 11f, 132f);
        dibujador.rect(0f, 155f, ANCHO, 25f);
        dibujador.end();
        if (modelo.estaDepuracionActivada() && moto != null) {
            lote.begin();
            fuente.setColor(Color.WHITE);
            fuente.draw(lote, moto.fase.name(), 8f, 12f);
            lote.end();
        }
    }

    private void dibujarMoto(float x, float y, float intensidad) {
        float brillo = 0.65f + intensidad * 0.35f;
        dibujador.setColor(0.05f, 0.05f, 0.055f, 1f);
        dibujador.circle(x, y + 5f, 5f);
        dibujador.circle(x + 23f, y + 5f, 5f);
        dibujador.setColor(0.85f * brillo, 0.27f * brillo, 0.13f * brillo, 1f);
        dibujador.rect(x + 5f, y + 7f, 15f, 7f);
        dibujador.rect(x + 11f, y + 14f, 7f, 9f);
        dibujador.setColor(1f, 0.91f, 0.60f, 1f);
        dibujador.circle(x + 24f, y + 13f, 2.5f);
    }

    private void dibujarFinal(ModeloJuego modelo) {
        // Esta pantalla aparece al ganar o al terminar la partida por un choque.
        dibujador.begin(ShapeRenderer.ShapeType.Filled);
        dibujador.setColor(0.015f, 0.02f, 0.025f, 1f);
        dibujador.rect(0f, 0f, ANCHO, ALTO);
        dibujador.setColor(0.16f, 0.17f, 0.17f, 1f);
        dibujador.rect(35f, 35f, 250f, 110f);
        dibujador.end();
        String titulo;
        if (modelo.obtenerEstadoJuego() == ModeloJuego.EstadoJuego.GANASTE) {
            titulo = "LLEGASTE A LAS 7 P. M.";
        } else if (modelo.obtenerEstadoJuego() == ModeloJuego.EstadoJuego.SALIDA_CARRETERA) {
            titulo = "TE FUISTE A LA ORILLA";
        } else {
            titulo = "CHOCASTE CON UNA MOTO";
        }
        lote.begin();
        fuente.setColor(Color.WHITE);
        fuente.getData().setScale(0.9f);
        fuente.draw(lote, titulo, 74f, 106f);
        fuente.getData().setScale(0.62f);
        fuente.draw(lote, "Presiona R para volver a intentar", 86f, 76f);
        lote.end();
    }

    private void dibujarDepuracion(ModeloJuego modelo) {
        // El panel está oculto durante el juego normal; F1 lo muestra.
        dibujador.begin(ShapeRenderer.ShapeType.Filled);
        dibujador.setColor(0f, 0f, 0f, 0.78f);
        dibujador.rect(5f, 124f, 132f, 51f);
        dibujador.end();
        lote.begin();
        fuente.setColor(Color.WHITE);
        fuente.draw(lote, "DEPURACIÓN | " + modelo.obtenerConfiguracion().nombre, 9f, 168f);
        fuente.draw(lote, "tiempo=" + (int) modelo.obtenerTiempoTranscurrido() + "s desvío=" + String.format("%.2f", modelo.obtenerDesvio()), 9f, 155f);
        fuente.draw(lote, "enfriamiento pito=" + String.format("%.1f", modelo.obtenerEnfriamientoBocina()) + " pitidos=" + modelo.obtenerCantidadPitidosRecientes(), 9f, 142f);
        fuente.draw(lote, "factor de enfriamiento x" + String.format("%.2f", modelo.obtenerFactorEnfriamiento()), 9f, 129f);
        lote.end();
    }

    private void dibujarCuadrilatero(float x1, float y1, float x2, float y2, float x3, float y3, float x4, float y4) {
        // ShapeRenderer no tiene figura de cuatro lados; la dividimos en dos triángulos.
        dibujador.triangle(x1, y1, x2, y2, x3, y3);
        dibujador.triangle(x1, y1, x3, y3, x4, y4);
    }

    public void liberarRecursos() { dibujador.dispose(); lote.dispose(); fuente.dispose(); }
}
