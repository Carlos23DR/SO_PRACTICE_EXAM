package com.example.mlq;

import java.util.*;
import java.io.*;

/**
 * Implementación del algoritmo de planificación Multilevel Queue (MLQ)
 *
 * Este scheduler gestiona tres colas con diferentes políticas:
 * - Cola 1: Round Robin con quantum = 3 (máxima prioridad)
 * - Cola 2: Round Robin con quantum = 5 (prioridad media)
 * - Cola 3: FIFO (prioridad baja)
 *
 * Las colas se atienden en orden de prioridad (1 → 2 → 3) y dentro de cada
 * cola se aplican las políticas específicas de planificación.
 *
 * @author Estudiante
 * @version 1.0
 * @see Proceso
 */
public class MLQScheduler {

    /** Lista que almacena todos los procesos cargados desde el archivo */
    private List<Proceso> listaProcesos = new ArrayList<>();

    // ========== MÉTODOS DE CARGA DE DATOS ==========

    /**
     * Carga los procesos desde un archivo de texto con formato específico
     *
     * Formato esperado por línea: "A:6; 0; 1; 5"
     * Donde:
     * - A: identificador del proceso
     * - 6: burst time
     * - 0: arrival time
     * - 1: cola
     * - 5: prioridad
     *
     * @param archivo Ruta del archivo de entrada con los procesos
     * @throws Exception Si hay error de lectura o formato incorrecto
     */
    public void cargarProcesos(String archivo) throws Exception {
        BufferedReader br = new BufferedReader(new FileReader(archivo));
        String linea;

        // Leer línea por línea el archivo de entrada
        while ((linea = br.readLine()) != null) {
            if (linea.trim().isEmpty()) continue; // Saltar líneas vacías

            // Parsear formato: "A:6; 0; 1; 5"
            String[] partes = linea.split(":");
            String nombre = partes[0].trim();
            String[] datos = partes[1].split(";");

            // Extraer y convertir los datos del proceso
            int bt = Integer.parseInt(datos[0].trim());
            int at = Integer.parseInt(datos[1].trim());
            int q = Integer.parseInt(datos[2].trim());
            int pr = Integer.parseInt(datos[3].trim());

            // Crear y agregar el proceso a la lista
            listaProcesos.add(new Proceso(nombre, bt, at, q, pr));
        }
        br.close();
    }

    // ========== ALGORITMO DE PLANIFICACIÓN MLQ ==========

    /**
     * Ejecuta la simulación del algoritmo MLQ y calcula las métricas
     *
     * Lógica del algoritmo:
     * 1. Los procesos se ejecutan por colas de mayor a menor prioridad
     * 2. Dentro de cada cola, se usa Round Robin con quantum específico
     * 3. Se calculan métricas: WT, CT, RT, TAT para cada proceso
     *
     * @param salidaArchivo Ruta donde se guardarán los resultados
     * @throws Exception Si hay error durante la simulación
     */
    public void ejecutar(String salidaArchivo) throws Exception {
        int tiempo = 0; // Reloj de simulación
        List<Proceso> procesosListos = new ArrayList<>(); // Procesos ready
        List<Proceso> procesosTerminados = new ArrayList<>(); // Procesos finalizados
        Proceso actual = null; // Proceso actualmente en ejecución
        int quantumUsado = 0; // Contador de quantum usado por el proceso actual

        // Ordenar procesos por tiempo de llegada para procesamiento secuencial
        listaProcesos.sort(Comparator.comparingInt(p -> p.at));

        // Bucle principal de simulación - corre hasta que todos los procesos terminen
        while (procesosTerminados.size() < listaProcesos.size()) {

            // FASE 1: AGREGAR NUEVOS PROCESOS A COLA DE LISTOS
            for (Proceso p : listaProcesos) {
                if (p.at == tiempo && !procesosListos.contains(p) && !procesosTerminados.contains(p)) {
                    procesosListos.add(p); // Agregar proceso que llega en este tiempo
                }
            }

            // FASE 2: SELECCIÓN DE NUEVO PROCESO SI NO HAY UNO EJECUTÁNDOSE
            if (actual == null && !procesosListos.isEmpty()) {
                actual = seleccionarProceso(procesosListos); // Política de selección MLQ
                quantumUsado = 0; // Reiniciar contador de quantum

                // Calcular Response Time en la primera ejecución
                if (actual != null && !actual.iniciado) {
                    actual.rt = tiempo - actual.at;
                    actual.iniciado = true;
                }
            }

            // FASE 3: EJECUCIÓN DEL PROCESO ACTUAL
            if (actual != null) {
                actual.restante--; // Ejecutar una unidad de tiempo
                quantumUsado++;   // Incrementar quantum usado

                // Verificar si el proceso terminó
                if (actual.restante == 0) {
                    // Calcular métricas finales del proceso
                    actual.ct = tiempo + 1; // Completion Time
                    actual.tat = actual.ct - actual.at; // Turnaround Time
                    actual.wt = actual.tat - actual.bt; // Wait Time

                    // Remover de listos y agregar a terminados
                    procesosListos.remove(actual);
                    procesosTerminados.add(actual);
                    actual = null;
                    quantumUsado = 0;

                } else {
                    // Verificar si debe ceder CPU por agotamiento de quantum
                    int quantum = getQuantum(actual.q);
                    if (quantumUsado >= quantum) {
                        // Reencolar proceso al final de su cola
                        procesosListos.remove(actual);
                        procesosListos.add(actual);
                        actual = null;
                        quantumUsado = 0;
                    }
                }
            }

            tiempo++; // Avanzar reloj de simulación

            // FASE 4: AGREGAR PROCESOS QUE LLEGAN DURANTE LA EJECUCIÓN
            for (Proceso p : listaProcesos) {
                if (p.at == tiempo && !procesosListos.contains(p) && !procesosTerminados.contains(p)) {
                    procesosListos.add(p);
                }
            }
        }

        // Generar archivo de salida con resultados
        generarSalida(salidaArchivo);
    }

    // ========== MÉTODOS AUXILIARES ==========

    /**
     * Obtiene el quantum correspondiente a cada cola según la política MLQ
     *
     * Política de quantums:
     * - Cola 1: Quantum = 3 (alta prioridad, tiempo corto)
     * - Cola 2: Quantum = 5 (media prioridad, tiempo medio)
     * - Cola 3: Quantum = ∞ (baja prioridad, ejecución hasta completar - FIFO)
     *
     * @param cola Número de cola (1, 2 o 3)
     * @return Quantum correspondiente a la cola
     */
    private int getQuantum(int cola) {
        switch (cola) {
            case 1: return 3;   // Quantum pequeño para cola de alta prioridad
            case 2: return 5;   // Quantum mediano para cola de prioridad media
            case 3: return Integer.MAX_VALUE; // FIFO para cola de baja prioridad
            default: return 3;  // Valor por defecto
        }
    }

    /**
     * Selecciona el próximo proceso a ejecutar según la política MLQ
     *
     * Estrategia de selección:
     * 1. Primero busca procesos en cola 1 (mayor prioridad)
     * 2. Luego busca en cola 2 (prioridad media)
     * 3. Finalmente busca en cola 3 (menor prioridad)
     * Dentro de cada cola selecciona por mayor prioridad (pr)
     *
     * @param listos Lista de procesos listos para ejecutar
     * @return Proceso seleccionado o null si no hay procesos listos
     */
    private Proceso seleccionarProceso(List<Proceso> listos) {
        if (listos.isEmpty()) return null;

        // ESTRATEGIA 1: Buscar en cola 1 (máxima prioridad)
        Proceso mejorCola1 = null;
        for (Proceso p : listos) {
            if (p.q == 1) {
                // Seleccionar proceso con mayor prioridad (pr) en cola 1
                if (mejorCola1 == null || p.pr > mejorCola1.pr) {
                    mejorCola1 = p;
                }
            }
        }
        if (mejorCola1 != null) return mejorCola1;

        // ESTRATEGIA 2: Buscar en cola 2 (prioridad media)
        Proceso mejorCola2 = null;
        for (Proceso p : listos) {
            if (p.q == 2) {
                // Seleccionar proceso con mayor prioridad (pr) en cola 2
                if (mejorCola2 == null || p.pr > mejorCola2.pr) {
                    mejorCola2 = p;
                }
            }
        }
        if (mejorCola2 != null) return mejorCola2;

        // ESTRATEGIA 3: Buscar en cola 3 (FIFO - primer proceso encontrado)
        for (Proceso p : listos) {
            if (p.q == 3) {
                return p; // FIFO - primer proceso en cola 3
            }
        }

        return null; // No hay procesos listos (no debería ocurrir)
    }

    /**
     * Genera el archivo de salida con los resultados de la simulación
     *
     * Formato de salida:
     * - Línea por proceso con todas sus métricas
     * - Promedios de WT, CT, RT, TAT al final
     *
     * @param archivo Ruta del archivo donde guardar los resultados
     * @throws Exception Si hay error al escribir el archivo
     */
    private void generarSalida(String archivo) throws Exception {
        double totalWT = 0, totalCT = 0, totalRT = 0, totalTAT = 0;
        BufferedWriter bw = new BufferedWriter(new FileWriter(archivo));

        // Encabezado del archivo de resultados
        bw.write("Proceso: BT; AT; Q; PR; WT; CT; RT; TAT\n");

        // Escribir métricas para cada proceso
        for (Proceso p : listaProcesos) {
            bw.write(String.format("%s: %d; %d; %d; %d; %d; %d; %d; %d\n",
                    p.nombre, p.bt, p.at, p.q, p.pr, p.wt, p.ct, p.rt, p.tat));

            // Acumular totales para promedios
            totalWT += p.wt;
            totalCT += p.ct;
            totalRT += p.rt;
            totalTAT += p.tat;
        }

        // Calcular y escribir promedios
        int n = listaProcesos.size();
        bw.write(String.format("\nPromedios: WT=%.1f; CT=%.1f; RT=%.1f; TAT=%.1f;\n",
                totalWT / n, totalCT / n, totalRT / n, totalTAT / n));

        bw.close(); // Cerrar archivo
    }
}