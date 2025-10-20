package com.example.mlq;

/**
 * Clase principal que inicia la simulación del scheduler MLQ (Multilevel Queue)
 *
 * Esta clase contiene el método main que coordina la ejecución del algoritmo
 * de planificación MLQ cargando procesos desde archivo y generando resultados.
 *
 * @author Estudiante
 * @version 1.0
 * @see MLQScheduler
 * @see Proceso
 */
public class Main {

    /**
     * Método principal que ejecuta la simulación del scheduler MLQ
     *
     * Secuencia de operaciones:
     * 1. Crea una instancia del scheduler MLQ
     * 2. Carga los procesos desde el archivo de entrada
     * 3. Ejecuta la simulación del algoritmo de planificación
     * 4. Genera el archivo de salida con los resultados
     * 5. Maneja excepciones en caso de error
     *
     * @param args Argumentos de línea de comandos (no utilizados)
     */
    public static void main(String[] args) {
        try {
            // Crear instancia del scheduler MLQ
            MLQScheduler mlq = new MLQScheduler();

            // Cargar procesos desde archivo de entrada
            mlq.cargarProcesos("src/main/resources/input.txt");

            // Ejecutar simulación y guardar resultados
            mlq.ejecutar("output.txt");

            // Confirmar finalización de la simulación
            System.out.println("Simulación MLQ completada. Revisa output.txt");

        } catch (Exception e) {
            // Manejo de excepciones para depuración
            e.printStackTrace();
        }
    }
}