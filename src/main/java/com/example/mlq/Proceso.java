package com.example.mlq;

/**
 * Clase que representa un proceso en el sistema de planificación MLQ
 *
 * Esta clase encapsula todos los atributos y métricas de un proceso
 * para ser gestionado por el algoritmo de planificación Multilevel Queue.
 *
 * @author Estudiante
 * @version 1.0
 */
public class Proceso {

    // ========== ATRIBUTOS DE ENTRADA ==========

    /** Identificador único del proceso (A, B, C, etc.) */
    public String nombre;

    /** Tiempo total de CPU requerido por el proceso (Burst Time) */
    public int bt;

    /** Tiempo de llegada del proceso al sistema (Arrival Time) */
    public int at;

    /** Cola a la que pertenece el proceso (1, 2 o 3) - 1 es mayor prioridad */
    public int q;

    /** Prioridad dentro de la cola (5 es la más alta, 1 la más baja) */
    public int pr;

    // ========== ATRIBUTOS DE EJECUCIÓN ==========

    /** Tiempo restante de ejecución del proceso */
    public int restante;

    /** Flag que indica si el proceso ha iniciado su ejecución */
    public boolean iniciado = false;

    // ========== MÉTRICAS DE SALIDA ==========

    /** Tiempo de finalización del proceso (Completion Time) */
    public int ct;

    /** Tiempo de respuesta (Response Time) - Primera vez que obtiene CPU */
    public int rt;

    /** Turnaround Time - Tiempo total en el sistema (CT - AT) */
    public int tat;

    /** Tiempo de espera (Wait Time) - Tiempo listo pero sin ejecutar */
    public int wt;

    /**
     * Constructor para crear un nuevo proceso con sus atributos iniciales
     *
     * @param nombre Identificador del proceso
     * @param bt Burst Time - tiempo total de CPU requerido
     * @param at Arrival Time - tiempo de llegada al sistema
     * @param q Queue - cola de prioridad (1, 2, 3)
     * @param pr Priority - prioridad dentro de la cola (5 es máxima)
     */
    public Proceso(String nombre, int bt, int at, int q, int pr) {
        this.nombre = nombre;
        this.bt = bt;
        this.at = at;
        this.q = q;
        this.pr = pr;
        this.restante = bt; // Inicialmente, el tiempo restante es el burst time total
    }
}