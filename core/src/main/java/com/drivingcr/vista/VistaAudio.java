package com.drivingcr.vista;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.audio.Sound;
import com.drivingcr.modelo.ModeloJuego;
import com.drivingcr.modelo.EventoMoto;

/** Reproduce los avisos del modelo sin mezclar sonido con las reglas del juego. */
public final class VistaAudio {
    private final Sound sonidoAviso, sonidoOrilla, sonidoBocina, sonidoClic, sonidoPfff;
    private long bucleOrilla = -1L;

    public VistaAudio() {
        sonidoAviso = Gdx.audio.newSound(Gdx.files.internal("sonidos/moto_aviso_creciente.wav"));
        sonidoOrilla = Gdx.audio.newSound(Gdx.files.internal("sonidos/orilla_vibracion.wav"));
        sonidoBocina = Gdx.audio.newSound(Gdx.files.internal("sonidos/bocina.wav"));
        sonidoClic = Gdx.audio.newSound(Gdx.files.internal("sonidos/pito_clic.wav"));
        sonidoPfff = Gdx.audio.newSound(Gdx.files.internal("sonidos/pito_pfff.wav"));
    }

    public void actualizar(ModeloJuego modelo) {
        // El modelo deja avisos en una lista; esta clase los convierte en sonidos.
        for (ModeloJuego.AvisoSonoro aviso : modelo.consumirAvisosSonoros()) {
            switch (aviso) {
                case AVISO_IZQUIERDA:
                case AVISO_DERECHA:
                    EventoMoto.Lado lado;
                    float paneoAviso;
                    if (aviso == ModeloJuego.AvisoSonoro.AVISO_IZQUIERDA) {
                        lado = EventoMoto.Lado.IZQUIERDA;
                        paneoAviso = -0.85f;
                    } else {
                        lado = EventoMoto.Lado.DERECHA;
                        paneoAviso = 0.85f;
                    }

                    EventoMoto moto = modelo.obtenerMoto(lado);
                    float tono = 1f;
                    if (modelo.obtenerConfiguracion().duracionAviso >= 3f) {
                        tono = 2f / 3f;
                    }

                    float volumen = 0.75f;
                    if (moto != null) {
                        volumen = moto.intensidad;
                    }
                    // Los argumentos son volumen, tono y paneo izquierda/derecha.
                    sonidoAviso.play(volumen, tono, paneoAviso);
                    break;
                case BOCINA:
                    sonidoBocina.play(0.9f);
                    break;
                case CLIC:
                    sonidoClic.play(0.7f);
                    break;
                case PFFF:
                    sonidoPfff.play(0.8f);
                    break;
            }
        }

        // La vibración empieza al pasar 0.4 (40 % de desvío) y aumenta hasta 1.
        float intensidadOrilla = 0f;
        if (modelo.obtenerEstadoJuego() == ModeloJuego.EstadoJuego.EN_JUEGO) {
            intensidadOrilla = Math.max(Math.abs(modelo.obtenerDesvio()) - 0.4f, 0f) / 0.6f;
        }
        if (intensidadOrilla > 0f) {
            // loop repite el sonido; setVolume lo hace más fuerte al acercarse a la orilla.
            float volumen = 0.12f + intensidadOrilla * 0.55f;
            float paneo = modelo.obtenerDesvio() < 0f ? -0.6f : 0.6f;
            if (bucleOrilla == -1L) bucleOrilla = sonidoOrilla.loop(volumen, 1f, paneo);
            else sonidoOrilla.setVolume(bucleOrilla, volumen);
        } else if (bucleOrilla != -1L) {
            sonidoOrilla.stop(bucleOrilla);
            bucleOrilla = -1L;
        }
    }

    public void liberarRecursos() {
        if (bucleOrilla != -1L) sonidoOrilla.stop(bucleOrilla);
        sonidoAviso.dispose(); sonidoOrilla.dispose(); sonidoBocina.dispose(); sonidoClic.dispose(); sonidoPfff.dispose();
    }
}
