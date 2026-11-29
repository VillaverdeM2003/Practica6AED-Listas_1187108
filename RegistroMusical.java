package org.example.practica6;

import java.util.List;


public class RegistroMusical {
    private final List<String> valores;

    public RegistroMusical(List<String> valores) {
        this.valores = valores;
    }

    public String getValor(int indiceColumna) {
        if (indiceColumna >= 0 && indiceColumna < valores.size()) {
            return valores.get(indiceColumna);
        }
        return "";
    }

    public int getTotalColumnas() {
        return valores.size();
    }
}
