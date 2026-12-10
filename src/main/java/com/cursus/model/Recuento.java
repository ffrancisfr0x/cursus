package com.cursus.model;

/**
 * Una fila de estadística: una etiqueta (empresa, estado o mes), cuántas candidaturas tiene
 * y qué porcentaje del total supone.
 *
 * @param etiqueta   nombre de la empresa, del estado o del mes
 * @param cantidad   número de candidaturas
 * @param porcentaje porcentaje sobre el total, de 0 a 100
 */
public record Recuento(String etiqueta, long cantidad, double porcentaje) {
}
