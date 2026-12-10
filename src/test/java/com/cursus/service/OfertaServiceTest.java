package com.cursus.service;

import com.cursus.dao.OfertaDAO;
import com.cursus.model.Empresa;
import com.cursus.model.Estado;
import com.cursus.model.FiltroOferta;
import com.cursus.model.Oferta;
import org.hibernate.HibernateException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * Pruebas unitarias de {@link OfertaService}. El DAO es un mock de Mockito:
 * no hace falta base de datos y se comprueba solo la lógica del servicio.
 */
class OfertaServiceTest {

    private OfertaDAO ofertaDAO;
    private OfertaService servicio;

    @BeforeEach
    void preparar() {
        ofertaDAO = mock(OfertaDAO.class);
        servicio = new OfertaService(ofertaDAO);
    }

    private Oferta ofertaValida() {
        Oferta oferta = new Oferta();
        oferta.setTitulo("  Desarrollador Java  ");
        oferta.setEmpresa(new Empresa(1, "Indra", null, null, LocalDate.now()));
        oferta.setEstado(Estado.PENDIENTE);
        oferta.setFechaPostulacion(LocalDate.now());
        return oferta;
    }

    @Test
    void guardarOfertaNuevaLlamaAInsertar() {
        Oferta oferta = ofertaValida();
        servicio.guardar(oferta);
        verify(ofertaDAO).insertar(oferta);
        assertEquals("Desarrollador Java", oferta.getTitulo());
    }

    @Test
    void guardarOfertaConIdLlamaAActualizar() {
        Oferta oferta = ofertaValida();
        oferta.setId(7);
        when(ofertaDAO.actualizar(oferta)).thenReturn(true);
        servicio.guardar(oferta);
        verify(ofertaDAO).actualizar(oferta);
        verify(ofertaDAO, never()).insertar(any());
    }

    @Test
    void actualizarUnaOfertaQueNoExisteLanzaError() {
        Oferta oferta = ofertaValida();
        oferta.setId(99);
        when(ofertaDAO.actualizar(oferta)).thenReturn(false);
        assertThrows(IllegalArgumentException.class, () -> servicio.guardar(oferta));
    }

    @Test
    void guardarSinEmpresaLanzaErrorYNoLlamaAlDAO() {
        Oferta oferta = ofertaValida();
        oferta.setEmpresa(null);
        assertThrows(IllegalArgumentException.class, () -> servicio.guardar(oferta));
        verify(ofertaDAO, never()).insertar(any());
    }

    @Test
    void guardarConFechaFuturaLanzaError() {
        Oferta oferta = ofertaValida();
        oferta.setFechaPostulacion(LocalDate.now().plusDays(1));
        assertThrows(IllegalArgumentException.class, () -> servicio.guardar(oferta));
    }

    @Test
    void guardarConSalarioNegativoLanzaError() {
        Oferta oferta = ofertaValida();
        oferta.setSalario(-100.0);
        assertThrows(IllegalArgumentException.class, () -> servicio.guardar(oferta));
    }

    @Test
    void guardarConEnlaceSinHttpLanzaError() {
        Oferta oferta = ofertaValida();
        oferta.setEnlace("www.indra.es");
        assertThrows(IllegalArgumentException.class, () -> servicio.guardar(oferta));
    }

    @Test
    void siFallaLaBaseDeDatosElErrorLlegaAlControlador() {
        Oferta oferta = ofertaValida();
        doThrow(new HibernateException("Fallo simulado")).when(ofertaDAO).insertar(oferta);
        assertThrows(HibernateException.class, () -> servicio.guardar(oferta));
    }

    @Test
    void buscarConSalarioMinimoMayorQueMaximoLanzaError() {
        FiltroOferta filtro = new FiltroOferta();
        filtro.setSalarioMinimo(30000.0);
        filtro.setSalarioMaximo(20000.0);
        assertThrows(IllegalArgumentException.class, () -> servicio.buscar(filtro));
        verify(ofertaDAO, never()).buscar(any());
    }

    @Test
    void buscarDevuelveLoQueDaElDAO() {
        FiltroOferta filtro = new FiltroOferta();
        when(ofertaDAO.buscar(filtro)).thenReturn(List.of(ofertaValida(), ofertaValida()));
        assertEquals(2, servicio.buscar(filtro).size());
    }

    @Test
    void verUnaOfertaQueNoExisteLanzaError() {
        when(ofertaDAO.buscarPorId(99)).thenReturn(null);
        assertThrows(IllegalArgumentException.class, () -> servicio.ver(99));
    }

    @Test
    void borrarOfertaInexistenteLanzaError() {
        when(ofertaDAO.borrar(99)).thenReturn(false);
        assertThrows(IllegalArgumentException.class, () -> servicio.borrar(99));
    }

    @Test
    void cambiarEstadoSinEstadoLanzaError() {
        assertThrows(IllegalArgumentException.class, () -> servicio.cambiarEstado(1, null));
        verify(ofertaDAO, never()).cambiarEstado(1, null);
    }

    @Test
    void importarSaltaLasLineasMalYGuardaElRestoDeUnaVez() throws IOException {
        File csv = Files.createTempFile("cursus", ".csv").toFile();
        csv.deleteOnExit();
        Files.writeString(csv.toPath(), """
                id;titulo;empresa;estado;fechaPostulacion;enlace;notas
                1;Desarrollador Java;Indra;pendiente;15/10/2026;;Repasar Spring
                2;Analista;DataSoft;inventado;05/09/2026;;
                3;QA Engineer;TechCorp;rechazado;02/08/2026;;
                """, StandardCharsets.UTF_8);
        List<String> errores = new ArrayList<>();

        assertEquals(2, servicio.importar(csv, errores));
        assertEquals(1, errores.size());
        verify(ofertaDAO).insertarTodas(anyList());
    }
}
