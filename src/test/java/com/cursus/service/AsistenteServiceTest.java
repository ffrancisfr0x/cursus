package com.cursus.service;

import com.cursus.model.Empresa;
import com.cursus.model.Entrevista;
import com.cursus.model.Estado;
import com.cursus.model.Nota;
import com.cursus.model.Oferta;
import io.github.ollama4j.Ollama;
import io.github.ollama4j.exceptions.OllamaException;
import io.github.ollama4j.models.response.OllamaResult;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * Pruebas de {@link AsistenteService} con un cliente de Ollama simulado: no hace falta tener Ollama instalado.
 */
class AsistenteServiceTest {

    private Ollama ollama;
    private AsistenteService servicio;
    private Oferta oferta;

    @BeforeEach
    void preparar() {
        ollama = mock(Ollama.class);
        servicio = new AsistenteService(ollama, "llama3.2");
        oferta = new Oferta();
        oferta.setTitulo("Desarrollador Java Junior");
        oferta.setEmpresa(new Empresa(1, "Indra", "Tecnología", null, LocalDate.now()));
        oferta.setEstado(Estado.ENTREVISTA);
        oferta.setFechaPostulacion(LocalDate.now());
    }

    @Test
    void siOllamaNoRespondeAvisaYNoGenera() throws Exception {
        when(ollama.ping()).thenReturn(false);
        AsistenteException e = assertThrows(AsistenteException.class,
                () -> servicio.generarCarta(oferta, List.of(), List.of()));
        assertTrue(e.getMessage().contains("ollama serve"));
        verify(ollama, never()).generate(any(), any());
    }

    @Test
    void siFallaLaGeneracionSugiereDescargarElModelo() throws Exception {
        when(ollama.ping()).thenReturn(true);
        when(ollama.generate(any(), any())).thenThrow(new OllamaException("model not found"));
        AsistenteException e = assertThrows(AsistenteException.class,
                () -> servicio.generarCarta(oferta, List.of(), List.of()));
        assertTrue(e.getMessage().contains("ollama pull llama3.2"));
    }

    @Test
    void devuelveLaCartaSinEspaciosSobrantes() throws Exception {
        OllamaResult resultado = mock(OllamaResult.class);
        when(resultado.getResponse()).thenReturn("\n  Estimado equipo...  \n");
        when(ollama.ping()).thenReturn(true);
        when(ollama.generate(any(), any())).thenReturn(resultado);
        assertEquals("Estimado equipo...", servicio.generarCarta(oferta, List.of(), List.of()));
    }

    @Test
    void elPromptIncluyeLosDatosDeLaCandidatura() {
        Nota nota = new Nota("Repasar Spring Boot", LocalDate.now());
        String prompt = AsistenteService.construirPrompt(oferta, List.of(nota), List.of(new Entrevista()));
        assertTrue(prompt.contains("Desarrollador Java Junior"));
        assertTrue(prompt.contains("Indra"));
        assertTrue(prompt.contains("Repasar Spring Boot"));
    }
}
