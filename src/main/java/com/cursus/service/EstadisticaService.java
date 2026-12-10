package com.cursus.service;

import com.cursus.dao.EstadisticaDAO;
import com.cursus.model.Estado;
import com.cursus.model.Recuento;

import java.time.YearMonth;
import java.time.format.TextStyle;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.TreeMap;

/**
 * Estadísticas de las candidaturas (HU-14): por empresa, por estado (con el porcentaje de éxito) y por mes.
 */
public class EstadisticaService {

    private static final Locale ESPANOL = Locale.forLanguageTag("es-ES");

    private final EstadisticaDAO estadisticaDAO;

    /**
     * Crea el servicio.
     *
     * @param estadisticaDAO consultas de agregación
     */
    public EstadisticaService(EstadisticaDAO estadisticaDAO) {
        this.estadisticaDAO = estadisticaDAO;
    }

    /**
     * Número de candidaturas de cada empresa y su porcentaje sobre el total.
     *
     * @return una fila por empresa, de más a menos candidaturas
     */
    public List<Recuento> porEmpresa() {
        List<Object[]> filas = estadisticaDAO.ofertasPorEmpresa();
        long total = 0;
        for (Object[] fila : filas) {
            total += ((Number) fila[1]).longValue();
        }
        List<Recuento> resultado = new ArrayList<>();
        for (Object[] fila : filas) {
            long cantidad = ((Number) fila[1]).longValue();
            resultado.add(new Recuento((String) fila[0], cantidad, porcentaje(cantidad, total)));
        }
        return resultado;
    }

    /**
     * Número de candidaturas en cada estado y su porcentaje sobre el total.
     * Salen siempre los cuatro estados, también los que tienen 0.
     *
     * @return una fila por estado, en el orden del enum
     */
    public List<Recuento> porEstado() {
        Map<Estado, Long> cantidades = new EnumMap<>(Estado.class);
        for (Estado estado : Estado.values()) {
            cantidades.put(estado, 0L);
        }
        List<Object[]> filas = estadisticaDAO.ofertasPorEstado();
        long total = 0;
        for (Object[] fila : filas) {
            long cantidad = ((Number) fila[1]).longValue();
            cantidades.put(Estado.desdeTexto((String) fila[0]), cantidad);
            total += cantidad;
        }
        List<Recuento> resultado = new ArrayList<>();
        for (Map.Entry<Estado, Long> entrada : cantidades.entrySet()) {
            resultado.add(new Recuento(entrada.getKey().toString(), entrada.getValue(),
                    porcentaje(entrada.getValue(), total)));
        }
        return resultado;
    }

    /**
     * Número de candidaturas enviadas cada mes, en orden cronológico.
     *
     * @return una fila por mes con candidaturas, con etiquetas como «sept 2026»
     */
    public List<Recuento> porMes() {
        Map<YearMonth, Long> cantidades = new TreeMap<>();
        List<Object[]> filas = estadisticaDAO.ofertasPorMes();
        long total = 0;
        for (Object[] fila : filas) {
            YearMonth mes = YearMonth.of(((Number) fila[0]).intValue(), ((Number) fila[1]).intValue());
            long cantidad = ((Number) fila[2]).longValue();
            cantidades.put(mes, cantidad);
            total += cantidad;
        }
        List<Recuento> resultado = new ArrayList<>();
        for (Map.Entry<YearMonth, Long> entrada : cantidades.entrySet()) {
            YearMonth mes = entrada.getKey();
            String etiqueta = mes.getMonth().getDisplayName(TextStyle.SHORT, ESPANOL) + " " + mes.getYear();
            resultado.add(new Recuento(etiqueta, entrada.getValue(), porcentaje(entrada.getValue(), total)));
        }
        return resultado;
    }

    /**
     * Porcentaje de éxito: candidaturas aceptadas sobre el total.
     *
     * @param porEstado resultado de {@link #porEstado()}
     * @return porcentaje de 0 a 100 (0 si no hay candidaturas)
     */
    public static double tasaExito(List<Recuento> porEstado) {
        long total = 0;
        long aceptadas = 0;
        for (Recuento recuento : porEstado) {
            total += recuento.cantidad();
            if (recuento.etiqueta().equals(Estado.ACEPTADO.toString())) {
                aceptadas = recuento.cantidad();
            }
        }
        return porcentaje(aceptadas, total);
    }

    /**
     * Calcula un porcentaje redondeado a un decimal.
     *
     * @param parte cantidad
     * @param total total
     * @return el porcentaje de 0 a 100, o 0 si el total es 0
     */
    static double porcentaje(long parte, long total) {
        if (total == 0) {
            return 0;
        }
        return Math.round(parte * 1000.0 / total) / 10.0;
    }
}
