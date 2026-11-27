package com.drivingcr.modelo;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.utils.JsonReader;
import com.badlogic.gdx.utils.JsonValue;

/** Parámetros de dificultad. Ajusta un valor a la vez al equilibrar el juego. */
public final class ConfiguracionNivel {
    // Cada propiedad corresponde a una clave del archivo assets/configuracion/niveles.json.
    public final String nombre;
    public final float intervaloMotoMin, intervaloMotoMax, duracionAviso, duracionVentana;
    public final float enfriamientoBocina, ventanaSobrecalentamiento, tiempoHastaOrilla, tiempoParaEnderezar, duracionPartida;
    public final int pitidosParaSobrecalentar;
    public final float bloqueoSobrecalentamiento;

    private ConfiguracionNivel(JsonValue valores) {
        this.nombre = valores.getString("nombre");
        this.intervaloMotoMin = valores.getFloat("intervaloMotoMin");
        this.intervaloMotoMax = valores.getFloat("intervaloMotoMax");
        this.duracionAviso = valores.getFloat("duracionAviso");
        this.duracionVentana = valores.getFloat("duracionVentana");
        this.enfriamientoBocina = valores.getFloat("enfriamientoBocina");
        this.pitidosParaSobrecalentar = valores.getInt("pitidosParaSobrecalentar");
        this.ventanaSobrecalentamiento = valores.getFloat("ventanaSobrecalentamiento");
        this.bloqueoSobrecalentamiento = valores.getFloat("bloqueoSobrecalentamiento");
        this.tiempoHastaOrilla = valores.getFloat("tiempoHastaOrilla");
        this.tiempoParaEnderezar = valores.getFloat("tiempoParaEnderezar");
        this.duracionPartida = valores.getFloat("duracionPartida");
    }

    public static ConfiguracionNivel cargar(boolean experto) {
        JsonValue root = new JsonReader().parse(Gdx.files.internal("configuracion/niveles.json"));
        // Selecciona el bloque "experto" o "facil" y lo guarda en un objeto Java.
        return new ConfiguracionNivel(root.get(experto ? "experto" : "facil"));
    }
}
