package org.example.practica6;


public class ResultadoTiempo {
    private final String algoritmo;
    private final String columna;
    private final int tamanoArreglo;
    private final long tiempoNanosegundos;
    private final double tiempoMilisegundos;
    private final String muestraOrdenada;

    public ResultadoTiempo(String algoritmo, String columna, int tamanoArreglo,
                           long tiempoNanosegundos, String muestraOrdenada) {
        this.algoritmo = algoritmo;
        this.columna = columna;
        this.tamanoArreglo = tamanoArreglo;
        this.tiempoNanosegundos = tiempoNanosegundos;
        this.tiempoMilisegundos = tiempoNanosegundos / 1_000_000.0;
        this.muestraOrdenada = muestraOrdenada;
    }

    public String getAlgoritmo() {
        return algoritmo;
    }

    public String getColumna() {
        return columna;
    }

    public int getTamanoArreglo() {
        return tamanoArreglo;
    }

    public long getTiempoNanosegundos() {
        return tiempoNanosegundos;
    }

    public double getTiempoMilisegundos() {
        return tiempoMilisegundos;
    }

    public String getMuestraOrdenada() {
        return muestraOrdenada;
    }
}
