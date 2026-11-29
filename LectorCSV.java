package org.example.practica6;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;


public class LectorCSV {

    public static class DatosCSV {
        private final List<String> encabezados;
        private final List<RegistroMusical> registros;

        public DatosCSV(List<String> encabezados, List<RegistroMusical> registros) {
            this.encabezados = encabezados;
            this.registros = registros;
        }

        public List<String> getEncabezados() {
            return encabezados;
        }

        public List<RegistroMusical> getRegistros() {
            return registros;
        }
    }

    public static DatosCSV cargarArchivo(File archivo) throws IOException {
        List<String> encabezados = new ArrayList<>();
        List<RegistroMusical> registros = new ArrayList<>();

        try (BufferedReader br = new BufferedReader(
                new InputStreamReader(new FileInputStream(archivo), StandardCharsets.UTF_8))) {

            StringBuilder registroActual = new StringBuilder();
            boolean dentroDeComillas = false;
            boolean esPrimeraFila = true;
            String linea;

            while ((linea = br.readLine()) != null) {
                if (registroActual.length() > 0) {
                    registroActual.append("\n");
                }
                registroActual.append(linea);

                for (int i = 0; i < linea.length(); i++) {
                    if (linea.charAt(i) == '"') {
                        dentroDeComillas = !dentroDeComillas;
                    }
                }

                if (!dentroDeComillas) {
                    List<String> campos = parsearLineaCSV(registroActual.toString());
                    if (esPrimeraFila) {
                        if (!campos.isEmpty()) {
                            campos.set(0, campos.get(0).replace("\uFEFF", "").trim());
                        }
                        encabezados.addAll(campos);
                        esPrimeraFila = false;
                    } else if (!campos.isEmpty()) {
                        registros.add(new RegistroMusical(campos));
                    }
                    registroActual.setLength(0);
                }
            }
        }
        return new DatosCSV(encabezados, registros);
    }

    private static List<String> parsearLineaCSV(String linea) {
        List<String> resultado = new ArrayList<>();
        StringBuilder campo = new StringBuilder();
        boolean enComillas = false;

        for (int i = 0; i < linea.length(); i++) {
            char c = linea.charAt(i);
            if (c == '"') {
                if (enComillas && i + 1 < linea.length() && linea.charAt(i + 1) == '"') {
                    campo.append('"');
                    i++;
                } else {
                    enComillas = !enComillas;
                }
            } else if (c == ',' && !enComillas) {
                resultado.add(campo.toString().trim());
                campo.setLength(0);
            } else {
                campo.append(c);
            }
        }
        resultado.add(campo.toString().trim());
        return resultado;
    }
}
