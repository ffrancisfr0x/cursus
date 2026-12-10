package com.cursus.service;

import com.cursus.model.Entrevista;
import com.cursus.model.Nota;
import com.cursus.model.Oferta;
import io.github.ollama4j.Ollama;
import io.github.ollama4j.exceptions.OllamaException;
import io.github.ollama4j.models.generate.OllamaGenerateRequest;
import io.github.ollama4j.models.response.OllamaResult;

import java.util.List;

/**
 * Asistente IA local (HU-18): genera una carta de presentación para una candidatura
 * con un modelo de lenguaje que se ejecuta en Ollama, a través de la librería Ollama4j.
 */
public class AsistenteService {

    private final Ollama ollama;
    private final String modelo;

    /**
     * Crea el asistente.
     *
     * @param ollama cliente de Ollama ya configurado (dirección y tiempo máximo de espera)
     * @param modelo nombre del modelo descargado en Ollama, por ejemplo "llama3.2"
     */
    public AsistenteService(Ollama ollama, String modelo) {
        this.ollama = ollama;
        this.modelo = modelo;
    }

    /**
     * Genera una carta de presentación para la candidatura. Tarda varios segundos:
     * hay que llamarlo desde un hilo aparte para no bloquear la interfaz.
     *
     * @param oferta      candidatura, con su empresa
     * @param notas       notas de la candidatura
     * @param entrevistas entrevistas de la candidatura
     * @return el texto de la carta
     * @throws AsistenteException si Ollama no responde o falla la generación
     */
    public String generarCarta(Oferta oferta, List<Nota> notas, List<Entrevista> entrevistas)
            throws AsistenteException {
        boolean disponible;
        try {
            disponible = ollama.ping();
        } catch (OllamaException e) {
            disponible = false;
        }
        if (!disponible) {
            throw new AsistenteException("No se puede conectar con Ollama. Comprueba que está arrancado "
                    + "(abre la aplicación Ollama o ejecuta «ollama serve») y vuelve a intentarlo.", null);
        }
        try {
            OllamaResult resultado = ollama.generate(
                    OllamaGenerateRequest.builder()
                            .withModel(modelo)
                            .withPrompt(construirPrompt(oferta, notas, entrevistas))
                            .build(),
                    null);
            String texto = resultado.getResponse();
            if (texto == null || texto.isBlank()) {
                throw new AsistenteException("El modelo no ha devuelto ningún texto. Inténtalo de nuevo.", null);
            }
            return texto.trim();
        } catch (OllamaException e) {
            throw new AsistenteException("Ollama no ha podido generar la carta con el modelo «" + modelo + "». "
                    + "Si no lo tienes descargado, ejecuta «ollama pull " + modelo + "».\n\nDetalle: "
                    + e.getMessage(), e);
        }
    }

    /**
     * Construye el prompt con los datos de la candidatura que hay en la aplicación.
     *
     * @param oferta      candidatura, con su empresa
     * @param notas       notas de la candidatura
     * @param entrevistas entrevistas de la candidatura
     * @return el texto que se envía al modelo
     */
    public static String construirPrompt(Oferta oferta, List<Nota> notas, List<Entrevista> entrevistas) {
        StringBuilder prompt = new StringBuilder();
        prompt.append("Eres un orientador laboral que escribe cartas de presentación en español de España.\n");
        prompt.append("Escribe una carta de presentación para esta candidatura:\n\n");
        prompt.append("- Puesto: ").append(oferta.getTitulo()).append('\n');
        prompt.append("- Empresa: ").append(oferta.getEmpresa().getNombre()).append('\n');
        if (oferta.getEmpresa().getSector() != null) {
            prompt.append("- Sector de la empresa: ").append(oferta.getEmpresa().getSector()).append('\n');
        }
        if (oferta.getDescripcion() != null) {
            prompt.append("- Descripción de la oferta: ").append(oferta.getDescripcion()).append('\n');
        }
        if (!notas.isEmpty()) {
            prompt.append("- Mis notas sobre la oferta:\n");
            for (Nota nota : notas) {
                prompt.append("  · ").append(nota.getContenido()).append('\n');
            }
        }
        if (!entrevistas.isEmpty()) {
            prompt.append("- Ya he tenido ").append(entrevistas.size())
                    .append(" entrevista(s) con la empresa; la carta puede agradecerlo.\n");
        }
        prompt.append("""

                Requisitos de la carta:
                - Entre 180 y 250 palabras, en tono profesional y cercano.
                - Saludo, tres párrafos (motivación, qué puedo aportar al puesto, cierre) y despedida.
                - No inventes datos personales, títulos ni años de experiencia: usa marcadores entre corchetes,
                  como [Tu nombre] o [Tu formación], para lo que no sepas.
                - Devuelve solo el texto de la carta, sin comentarios antes ni después.
                """);
        return prompt.toString();
    }
}
