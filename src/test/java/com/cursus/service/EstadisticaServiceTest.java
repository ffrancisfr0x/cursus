package com.cursus.service;

import com.cursus.dao.EstadisticaDAO;
import com.cursus.model.Recuento;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

/**
 * Pruebas de los cálculos de {@link EstadisticaService} con el DAO simulado.
 */
class EstadisticaServiceTest {

    private EstadisticaDAO dao;
    private EstadisticaService servicio;

    @BeforeEach
    void preparar() {
        dao = mock(EstadisticaDAO.class);
        servicio = new EstadisticaService(dao);
    }

    private static List<Object[]> filas(Object[]... filas) {
        return new ArrayList<>(List.of(filas));
    }

    @Test
    void porEstadoIncluyeLosCuatroEstadosAunqueTenganCero() {
        when(dao.ofertasPorEstado()).thenReturn(filas(
                new Object[]{"pendiente", 3L}, new Object[]{"aceptado", 1L}));
        List<Recuento> r = servicio.porEstado();
        assertEquals(4, r.size());
        assertEquals("pendiente", r.get(0).etiqueta());
        assertEquals(75.0, r.get(0).porcentaje());
        assertEquals(0, r.get(1).cantidad());
    }

    @Test
    void porEmpresaCalculaElPorcentajeConUnDecimal() {
        when(dao.ofertasPorEmpresa()).thenReturn(filas(
                new Object[]{"Indra", 2L}, new Object[]{"TechCorp", 1L}));
        List<Recuento> r = servicio.porEmpresa();
        assertEquals(66.7, r.get(0).porcentaje());
        assertEquals(33.3, r.get(1).porcentaje());
    }

    @Test
    void porMesOrdenaCronologicamente() {
        when(dao.ofertasPorMes()).thenReturn(filas(
                new Object[]{2026, 10, 2L}, new Object[]{2025, 12, 1L}, new Object[]{2026, 8, 7L}));
        List<Recuento> r = servicio.porMes();
        assertEquals(3, r.size());
        assertEquals(1, r.get(0).cantidad());
        assertEquals(2, r.get(2).cantidad());
    }

    @Test
    void tasaDeExitoSinCandidaturasEsCero() {
        when(dao.ofertasPorEstado()).thenReturn(filas());
        assertEquals(0.0, EstadisticaService.tasaExito(servicio.porEstado()));
    }

    @Test
    void tasaDeExitoEsAceptadasEntreTotal() {
        when(dao.ofertasPorEstado()).thenReturn(filas(
                new Object[]{"aceptado", 3L}, new Object[]{"rechazado", 12L}));
        assertEquals(20.0, EstadisticaService.tasaExito(servicio.porEstado()));
    }
}
