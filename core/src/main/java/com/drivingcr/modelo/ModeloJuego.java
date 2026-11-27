package com.drivingcr.modelo;

import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.utils.Array;

/**
 * Guarda los datos y las reglas de una partida.
 * No dibuja la pantalla, no lee el teclado y no reproduce sonidos.
 */
public final class ModeloJuego {
    // enum es una lista cerrada de opciones posibles.
    public enum DireccionVista { FRENTE, IZQUIERDA, DERECHA }
    public enum EstadoJuego { EN_JUEGO, GANASTE, CHOQUE_MOTO, SALIDA_CARRETERA }
    public enum AvisoSonoro { AVISO_IZQUIERDA, AVISO_DERECHA, BOCINA, CLIC, PFFF }

    // Estos campos son el estado actual. Son privados para protegerlos de cambios inesperados.
    private ConfiguracionNivel configuracion;
    // Array es una lista de LibGDX. Guarda las motos activas y los sonidos que faltan reproducir.
    private final Array<EventoMoto> eventosMoto = new Array<>();
    private final Array<AvisoSonoro> avisosSonoros = new Array<>();
    private final Array<Float> edadesPitidos = new Array<>();
    // Temporizadores expresados en segundos.
    private float tiempoProximaMoto;
    private float tiempoDesdeUltimaMoto = 100f;
    private float enfriamientoBocina;
    private float bloqueoSobrecalentamiento;
    private float desvio;
    private float tiempoTranscurrido;
    private float factorEnfriamiento = 1f;
    private boolean depuracion;
    private EstadoJuego estado;
    private DireccionVista direccionVista = DireccionVista.FRENTE;

    /** Constructor: crea el modelo y empieza una partida nueva. */
    public ModeloJuego(boolean experto) { reiniciar(experto); }

    /** Devuelve todas las reglas al inicio de la partida. */
    public void reiniciar(boolean experto) {
        configuracion = ConfiguracionNivel.cargar(experto);
        eventosMoto.clear();
        avisosSonoros.clear();
        edadesPitidos.clear();
        tiempoProximaMoto = MathUtils.random(configuracion.intervaloMotoMin, configuracion.intervaloMotoMax);
        tiempoDesdeUltimaMoto = 100f;
        enfriamientoBocina = 0f;
        bloqueoSobrecalentamiento = 0f;
        desvio = 0f;
        tiempoTranscurrido = 0f;
        factorEnfriamiento = 1f;
        estado = EstadoJuego.EN_JUEGO;
        direccionVista = DireccionVista.FRENTE;
    }

    /**
     * Avanza la partida un pequeño paso.
     * @param segundosDesdeActualizacion tiempo transcurrido desde el cuadro anterior, en segundos
     * @param direccionMirada espejo que se está mirando ahora
     */
    public void actualizar(float segundosDesdeActualizacion, DireccionVista direccionMirada) {
        if (estado != EstadoJuego.EN_JUEGO) {
            return;
        }
        direccionVista = direccionMirada;
        tiempoTranscurrido += segundosDesdeActualizacion;
        tiempoDesdeUltimaMoto += segundosDesdeActualizacion;

        actualizarTemporizadoresBocina(segundosDesdeActualizacion);
        if (!actualizarDesvio(segundosDesdeActualizacion, direccionMirada)) {
            return;
        }
        if (!actualizarMotos(segundosDesdeActualizacion)) {
            return;
        }
        revisarAparicionDeMoto(segundosDesdeActualizacion);

        if (tiempoTranscurrido >= configuracion.duracionPartida) {
            estado = EstadoJuego.GANASTE;
        }
    }

    /** Reduce los bloqueos y olvida pitidos que ya quedaron fuera del periodo de calor. */
    private void actualizarTemporizadoresBocina(float segundos) {
        enfriamientoBocina = Math.max(0f, enfriamientoBocina - segundos);
        bloqueoSobrecalentamiento = Math.max(0f, bloqueoSobrecalentamiento - segundos);

        // Recorremos de atrás hacia adelante para poder quitar elementos de la lista.
        for (int i = edadesPitidos.size - 1; i >= 0; i--) {
            float edad = edadesPitidos.get(i) + segundos;
            if (edad > configuracion.ventanaSobrecalentamiento) {
                edadesPitidos.removeIndex(i);
            } else {
                edadesPitidos.set(i, edad);
            }
        }
    }

    /** Cambia la posición del auto. Devuelve false si ya salió de la carretera. */
    private boolean actualizarDesvio(float segundos, DireccionVista direccionMirada) {
        if (direccionMirada == DireccionVista.IZQUIERDA) {
            desvio -= segundos / configuracion.tiempoHastaOrilla;
        } else if (direccionMirada == DireccionVista.DERECHA) {
            desvio += segundos / configuracion.tiempoHastaOrilla;
        } else {
            desvio = acercarDesvioACero(desvio, segundos / configuracion.tiempoParaEnderezar);
        }

        // El valor -1 es el extremo izquierdo y 1 el extremo derecho.
        if (Math.abs(desvio) >= 1f) {
            desvio = MathUtils.clamp(desvio, -1f, 1f);
            estado = EstadoJuego.SALIDA_CARRETERA;
            return false;
        }
        return true;
    }

    /** Cambia el estado de cada moto. Devuelve false si una moto chocó con el auto. */
    private boolean actualizarMotos(float segundos) {
        for (int i = eventosMoto.size - 1; i >= 0; i--) {
            EventoMoto moto = eventosMoto.get(i);
            moto.tiempoEnFase += segundos;
            if (moto.fase == EventoMoto.Fase.AVISO && moto.tiempoEnFase >= configuracion.duracionAviso) {
                moto.fase = EventoMoto.Fase.VENTANA;
                moto.tiempoEnFase = 0f;
            } else if (moto.fase == EventoMoto.Fase.VENTANA && moto.tiempoEnFase >= configuracion.duracionVentana) {
                estado = EstadoJuego.CHOQUE_MOTO;
                return false;
            }
        }
        return true;
    }

    /** Cuenta el tiempo hasta que pueda aparecer la siguiente moto. */
    private void revisarAparicionDeMoto(float segundos) {
        tiempoProximaMoto -= segundos;
        if (tiempoProximaMoto <= 0f && tiempoDesdeUltimaMoto >= 1.5f && eventosMoto.size < 2) {
            crearEventoMoto();
        }
    }

    private void crearEventoMoto() {
        boolean izquierdaLibre = buscarMoto(EventoMoto.Lado.IZQUIERDA) == null;
        boolean derechaLibre = buscarMoto(EventoMoto.Lado.DERECHA) == null;
        if (!izquierdaLibre && !derechaLibre) {
            tiempoProximaMoto = 0.5f;
            return;
        }
        EventoMoto.Lado lado;
        if (izquierdaLibre && derechaLibre) {
            // Si ambos lados están libres, se elige uno al azar.
            if (MathUtils.randomBoolean()) {
                lado = EventoMoto.Lado.IZQUIERDA;
            } else {
                lado = EventoMoto.Lado.DERECHA;
            }
        } else if (izquierdaLibre) {
            lado = EventoMoto.Lado.IZQUIERDA;
        } else {
            lado = EventoMoto.Lado.DERECHA;
        }

        // La intensidad crece gradualmente desde 0.7 hasta 1.0 durante la partida.
        float progreso = MathUtils.clamp(tiempoTranscurrido / configuracion.duracionPartida, 0f, 1f);
        float intensidad = 0.7f + 0.3f * progreso;
        EventoMoto moto = new EventoMoto(lado, intensidad);
        eventosMoto.add(moto);
        if (lado == EventoMoto.Lado.IZQUIERDA) {
            avisosSonoros.add(AvisoSonoro.AVISO_IZQUIERDA);
        } else {
            avisosSonoros.add(AvisoSonoro.AVISO_DERECHA);
        }
        tiempoDesdeUltimaMoto = 0f;
        tiempoProximaMoto = MathUtils.random(configuracion.intervaloMotoMin, configuracion.intervaloMotoMax);
    }

    /** Intenta tocar la bocina; solo quita una moto si se mira su espejo durante la ventana. */
    public void presionarBocina() {
        if (bloqueoSobrecalentamiento > 0f) {
            avisosSonoros.add(AvisoSonoro.PFFF);
            return;
        }
        if (enfriamientoBocina > 0f) {
            avisosSonoros.add(AvisoSonoro.CLIC);
            return;
        }
        edadesPitidos.add(0f);
        if (edadesPitidos.size >= configuracion.pitidosParaSobrecalentar) {
            edadesPitidos.clear();
            bloqueoSobrecalentamiento = configuracion.bloqueoSobrecalentamiento;
            enfriamientoBocina = 0f;
            avisosSonoros.add(AvisoSonoro.PFFF);
            return;
        }
        avisosSonoros.add(AvisoSonoro.BOCINA);
        enfriamientoBocina = configuracion.enfriamientoBocina * factorEnfriamiento;

        EventoMoto.Lado lado = direccionVista == DireccionVista.IZQUIERDA ? EventoMoto.Lado.IZQUIERDA
                : direccionVista == DireccionVista.DERECHA ? EventoMoto.Lado.DERECHA : null;
        if (lado != null) {
            EventoMoto moto = buscarMoto(lado);
            if (moto != null && moto.fase == EventoMoto.Fase.VENTANA) {
                // El true indica que quitamos exactamente este objeto moto de la lista.
                eventosMoto.removeValue(moto, true);
            }
        }
    }

    private EventoMoto buscarMoto(EventoMoto.Lado lado) {
        for (EventoMoto moto : eventosMoto) {
            if (moto.lado == lado) {
                return moto;
            }
        }
        return null;
    }

    private float acercarDesvioACero(float valor, float cantidad) {
        if (valor > 0f) {
            return Math.max(0f, valor - cantidad);
        }
        return Math.min(0f, valor + cantidad);
    }

    public Array<AvisoSonoro> consumirAvisosSonoros() {
        Array<AvisoSonoro> resultado = new Array<>(avisosSonoros);
        avisosSonoros.clear();
        return resultado;
    }

    public EventoMoto obtenerMoto(EventoMoto.Lado lado) { return buscarMoto(lado); }
    public ConfiguracionNivel obtenerConfiguracion() { return configuracion; }
    public EstadoJuego obtenerEstadoJuego() { return estado; }
    public DireccionVista obtenerDireccionVista() { return direccionVista; }
    public float obtenerDesvio() { return desvio; }
    public float obtenerTiempoTranscurrido() { return tiempoTranscurrido; }
    public float obtenerEnfriamientoBocina() { return enfriamientoBocina; }
    public float obtenerBloqueoSobrecalentamiento() { return bloqueoSobrecalentamiento; }
    public int obtenerCantidadPitidosRecientes() { return edadesPitidos.size; }
    public float obtenerFactorEnfriamiento() { return factorEnfriamiento; }
    public boolean estaDepuracionActivada() { return depuracion; }
    public void alternarDepuracion() { depuracion = !depuracion; }
    public void ajustarFactorEnfriamiento(float cantidad) { factorEnfriamiento = MathUtils.clamp(factorEnfriamiento + cantidad, 0.5f, 2.5f); }
}
