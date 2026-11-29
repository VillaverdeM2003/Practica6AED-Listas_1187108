package org.example.practica6;

import java.util.Arrays;

public class MetodosOrdenamiento {

    public static final String QUICKSORT = "QuickSort";
    public static final String SHELLSORT = "Shell Sort";
    public static final String SELECCION_DIRECTA = "Selección Directa";
    public static final String MERGESORT = "MergeSort";
    public static final String ARRAYS_SORT = "Arrays.sort()";
    public static final String ARRAYS_PARALLEL_SORT = "Arrays.parallelSort()";

    public static String[] obtenerTodosLosMetodos() {
        return new String[]{
                QUICKSORT,
                SHELLSORT,
                SELECCION_DIRECTA,
                MERGESORT,
                ARRAYS_SORT,
                ARRAYS_PARALLEL_SORT
        };
    }

    public static ResultadoTiempo medirNumerico(String metodo, String nombreColumna, double[] datosOriginales) {
        double[] copia = Arrays.copyOf(datosOriginales, datosOriginales.length);

        long startTime = System.nanoTime();
        switch (metodo) {
            case QUICKSORT:
                quickSort(copia, copia.length);
                break;
            case SHELLSORT:
                shellSort(copia, copia.length);
                break;
            case SELECCION_DIRECTA:
                seleccionDirecta(copia, copia.length);
                break;
            case MERGESORT:
                mergeSort(copia);
                break;
            case ARRAYS_SORT:
                Arrays.sort(copia);
                break;
            case ARRAYS_PARALLEL_SORT:
                Arrays.parallelSort(copia);
                break;
            default:
                throw new IllegalArgumentException("Método no válido: " + metodo);
        }
        long endTime = System.nanoTime();

        return new ResultadoTiempo(metodo, nombreColumna, copia.length,
                endTime - startTime, generarVistaPrevia(copia));
    }

    public static ResultadoTiempo medirTexto(String metodo, String nombreColumna, String[] datosOriginales) {
        String[] copia = Arrays.copyOf(datosOriginales, datosOriginales.length);

        long startTime = System.nanoTime();
        switch (metodo) {
            case QUICKSORT:
                quickSort(copia, copia.length);
                break;
            case SHELLSORT:
                shellSort(copia, copia.length);
                break;
            case SELECCION_DIRECTA:
                seleccionDirecta(copia, copia.length);
                break;
            case MERGESORT:
                mergeSort(copia);
                break;
            case ARRAYS_SORT:
                Arrays.sort(copia);
                break;
            case ARRAYS_PARALLEL_SORT:
                Arrays.parallelSort(copia);
                break;
            default:
                throw new IllegalArgumentException("Método no válido: " + metodo);
        }
        long endTime = System.nanoTime();

        return new ResultadoTiempo(metodo, nombreColumna, copia.length,
                endTime - startTime, generarVistaPrevia(copia));
    }

    public static void quickSort(double[] A, int N) {
        if (A == null || N <= 1) return;
        recursivo(A, 0, N - 1);
    }

    private static void recursivo(double[] A, int ini, int fin) {
        int izq = ini;
        int der = fin;
        int pos = ini;
        boolean band = true;
        double aux;

        while (band) {
            band = false;
            while (A[pos] <= A[der] && pos != der) {
                der = der - 1;
            }
            if (pos != der) {
                aux = A[pos];
                A[pos] = A[der];
                A[der] = aux;
                pos = der;

                while (A[pos] >= A[izq] && pos != izq) {
                    izq = izq + 1;
                }
                if (pos != izq) {
                    band = true;
                    aux = A[pos];
                    A[pos] = A[izq];
                    A[izq] = aux;
                    pos = izq;
                }
            }
        }

        if ((pos - 1) > ini) {
            recursivo(A, ini, pos - 1);
        }
        if (fin > (pos + 1)) {
            recursivo(A, pos + 1, fin);
        }
    }

    public static void quickSort(String[] A, int N) {
        if (A == null || N <= 1) return;
        recursivo(A, 0, N - 1);
    }

    private static void recursivo(String[] A, int ini, int fin) {
        int izq = ini;
        int der = fin;
        int pos = ini;
        boolean band = true;
        String aux;

        while (band) {
            band = false;
            while (A[pos].compareToIgnoreCase(A[der]) <= 0 && pos != der) {
                der = der - 1;
            }
            if (pos != der) {
                aux = A[pos];
                A[pos] = A[der];
                A[der] = aux;
                pos = der;

                while (A[pos].compareToIgnoreCase(A[izq]) >= 0 && pos != izq) {
                    izq = izq + 1;
                }
                if (pos != izq) {
                    band = true;
                    aux = A[pos];
                    A[pos] = A[izq];
                    A[izq] = aux;
                    pos = izq;
                }
            }
        }

        if ((pos - 1) > ini) {
            recursivo(A, ini, pos - 1);
        }
        if (fin > (pos + 1)) {
            recursivo(A, pos + 1, fin);
        }
    }

    public static void shellSort(double[] a, int n) {
        int inter = n + 1;
        while (inter > 1) {
            inter = inter / 2;
            boolean band = true;
            while (band) {
                band = false;
                int i = 0;
                while ((i + inter) < n) {
                    if (a[i] > a[i + inter]) {
                        double aux = a[i];
                        a[i] = a[i + inter];
                        a[i + inter] = aux;
                        band = true;
                    }
                    i = i + 1;
                }
            }
        }
    }

    public static void shellSort(String[] a, int n) {
        int inter = n + 1;
        while (inter > 1) {
            inter = inter / 2;
            boolean band = true;
            while (band) {
                band = false;
                int i = 0;
                while ((i + inter) < n) {
                    if (a[i].compareToIgnoreCase(a[i + inter]) > 0) {
                        String aux = a[i];
                        a[i] = a[i + inter];
                        a[i + inter] = aux;
                        band = true;
                    }
                    i = i + 1;
                }
            }
        }
    }

    public static void seleccionDirecta(double[] a, int n) {
        for (int i = 0; i < n - 1; i++) {
            double menor = a[i];
            int k = i;
            for (int j = i + 1; j < n; j++) {
                if (a[j] < menor) {
                    menor = a[j];
                    k = j;
                }
            }
            a[k] = a[i];
            a[i] = menor;
        }
    }

    public static void seleccionDirecta(String[] a, int n) {
        for (int i = 0; i < n - 1; i++) {
            String menor = a[i];
            int k = i;
            for (int j = i + 1; j < n; j++) {
                if (a[j].compareToIgnoreCase(menor) < 0) {
                    menor = a[j];
                    k = j;
                }
            }
            a[k] = a[i];
            a[i] = menor;
        }
    }


    public static void mergeSort(double[] arr) {
        if (arr == null || arr.length <= 1) return;
        double[] aux = new double[arr.length];
        mergeSortRec(arr, aux, 0, arr.length - 1);
    }

    private static void mergeSortRec(double[] arr, double[] aux, int izq, int der) {
        if (izq >= der) return;
        int medio = izq + (der - izq) / 2;
        mergeSortRec(arr, aux, izq, medio);
        mergeSortRec(arr, aux, medio + 1, der);
        mezclar(arr, aux, izq, medio, der);
    }

    private static void mezclar(double[] arr, double[] aux, int izq, int medio, int der) {
        System.arraycopy(arr, izq, aux, izq, der - izq + 1);
        int i = izq;
        int j = medio + 1;
        int k = izq;

        while (i <= medio && j <= der) {
            if (aux[i] <= aux[j]) {
                arr[k++] = aux[i++];
            } else {
                arr[k++] = aux[j++];
            }
        }
        while (i <= medio) {
            arr[k++] = aux[i++];
        }
    }

    public static void mergeSort(String[] arr) {
        if (arr == null || arr.length <= 1) return;
        String[] aux = new String[arr.length];
        mergeSortRec(arr, aux, 0, arr.length - 1);
    }

    private static void mergeSortRec(String[] arr, String[] aux, int izq, int der) {
        if (izq >= der) return;
        int medio = izq + (der - izq) / 2;
        mergeSortRec(arr, aux, izq, medio);
        mergeSortRec(arr, aux, medio + 1, der);
        mezclar(arr, aux, izq, medio, der);
    }

    private static void mezclar(String[] arr, String[] aux, int izq, int medio, int der) {
        System.arraycopy(arr, izq, aux, izq, der - izq + 1);
        int i = izq;
        int j = medio + 1;
        int k = izq;

        while (i <= medio && j <= der) {
            if (aux[i].compareToIgnoreCase(aux[j]) <= 0) {
                arr[k++] = aux[i++];
            } else {
                arr[k++] = aux[j++];
            }
        }
        while (i <= medio) {
            arr[k++] = aux[i++];
        }
    }

    private static String generarVistaPrevia(double[] arr) {
        if (arr.length == 0) return "[]";
        if (arr.length <= 4) return Arrays.toString(arr);
        return String.format("[%.3f, %.3f ... %.3f, %.3f]",
                arr[0], arr[1], arr[arr.length - 2], arr[arr.length - 1]);
    }

    private static String generarVistaPrevia(String[] arr) {
        if (arr.length == 0) return "[]";
        if (arr.length <= 4) return Arrays.toString(arr);
        return String.format("[%s, %s ... %s, %s]",
                acortar(arr[0]), acortar(arr[1]),
                acortar(arr[arr.length - 2]), acortar(arr[arr.length - 1]));
    }

    private static String acortar(String s) {
        return s.length() > 15 ? s.substring(0, 15) + "..." : s;
    }
}