package com.drivingcr.modelo;

/** Representa una moto y la fase actual de su acercamiento. */
public final class EventoMoto {
    // Una moto puede estar a la izquierda o a la derecha, y en una de estas dos fases.
    public enum Lado { IZQUIERDA, DERECHA }
    public enum Fase { AVISO, VENTANA }

    public final Lado lado;
    public Fase fase = Fase.AVISO;
    public float tiempoEnFase;
    public final float intensidad;

    /** Se llama cuando el modelo crea una moto nueva. */
    EventoMoto(Lado lado, float intensidad) {
        this.lado = lado;
        this.intensidad = intensidad;
    }
}
