package com.cursus.service;

import com.cursus.dao.OfertaDAO;
import com.cursus.model.Empresa;
import com.cursus.model.Estado;
import com.cursus.model.FiltroOferta;
import com.cursus.model.Nota;
import com.cursus.model.Oferta;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileReader;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;

/**
 * Lógica de las candidaturas: buscar, ver, guardar, cambiar el estado, borrar e importar desde CSV.
 */
public class OfertaService {

    private final OfertaDAO ofertaDAO;

    /**
     * Crea el servicio.
     *
     * @param ofertaDAO  acceso a las candidaturas
     */
    public OfertaService(OfertaDAO ofertaDAO) {
        this.ofertaDAO = ofertaDAO;
    }

    /**
     * Busca las candidaturas que cumplen el filtro (con un filtro vacío devuelve todas).
     *
     * @param filtro criterios de búsqueda
     * @return candidaturas encontradas, con su empresa
     * @throws IllegalArgumentException si el rango de salario o de fechas no tiene sentido
     */
    public List<Oferta> buscar(FiltroOferta filtro) {
        if (filtro.getSalarioMinimo() != null && filtro.getSalarioMaximo() != null
                && filtro.getSalarioMinimo() > filtro.getSalarioMaximo()) {
            throw new IllegalArgumentException("El salario mínimo no puede ser mayor que el máximo.");
        }
        if (filtro.getFechaDesde() != null && filtro.getFechaHasta() != null
                && filtro.getFechaDesde().isAfter(filtro.getFechaHasta())) {
            throw new IllegalArgumentException("La fecha «desde» no puede ser posterior a la fecha «hasta».");
        }
        filtro.setTitulo(Validacion.limpiar(filtro.getTitulo()));
        filtro.setEmpresa(Validacion.limpiar(filtro.getEmpresa()));

        return ofertaDAO.buscar(filtro);
    }

    /**
     * Devuelve una candidatura con su empresa.
     *
     * @param id identificador
     * @return la candidatura
     * @throws IllegalArgumentException si no existe
     */
    public Oferta ver(int id) {
        Oferta oferta = ofertaDAO.buscarPorId(id);
        if (oferta == null) {
            throw new IllegalArgumentException("No existe ninguna candidatura con el ID " + id + ".");
        }
        return oferta;
    }

    /**
     * Guarda una candidatura: si no tiene ID la crea y, si no, la actualiza.
     *
     * @param oferta candidatura con los datos del formulario
     * @throws IllegalArgumentException si algún dato no es válido
     */
    public void guardar(Oferta oferta) {
        validar(oferta);
        if (oferta.getId() == null) {
            ofertaDAO.insertar(oferta);
        } else if (!ofertaDAO.actualizar(oferta)) {
            throw new IllegalArgumentException("No existe ninguna candidatura con el ID " + oferta.getId() + ".");
        }
    }

    /**
     * Cambia el estado de una candidatura.
     *
     * @param id     identificador de la candidatura
     * @param estado nuevo estado
     * @throws IllegalArgumentException si el estado es nulo o la candidatura no existe
     */
    public void cambiarEstado(int id, Estado estado) {
        if (estado == null) {
            throw new IllegalArgumentException("Elige un estado.");
        }
        if (!ofertaDAO.cambiarEstado(id, estado)) {
            throw new IllegalArgumentException("No existe ninguna candidatura con el ID " + id + ".");
        }
    }

    /**
     * Borra una candidatura. Hibernate borra también sus entrevistas y notas (cascada).
     *
     * @param id identificador
     * @throws IllegalArgumentException si no existe
     */
    public void borrar(int id) {
        if (!ofertaDAO.borrar(id)) {
            throw new IllegalArgumentException("No existe ninguna candidatura con el ID " + id + ".");
        }
    }

    /**
     * Importa las candidaturas de un CSV con el formato de la v1.0
     * (id;titulo;empresa;estado;fechaPostulacion;enlace;notas).
     * <p>
     * Las empresas que no existen se crean y el texto de la columna notas se convierte en una {@link Nota}.
     * Todo se guarda en una sola transacción: si falla la base de datos, no se importa nada.
     * Las líneas con datos no válidos se saltan y se apuntan en {@code errores}.
     *
     * @param csv     archivo CSV
     * @param errores lista donde se apuntan las líneas que no se han podido importar
     * @return número de candidaturas importadas
     * @throws IOException si no se puede leer el archivo
     */
    public int importar(File csv, List<String> errores) throws IOException {
        List<Oferta> ofertas = leerCsv(csv, errores);

        if (!ofertas.isEmpty()) {
            ofertaDAO.insertarTodas(ofertas);
        }
        return ofertas.size();
    }

    /**
     * Lee el CSV y convierte cada línea válida en una candidatura.
     *
     * @param csv     archivo CSV
     * @param errores lista donde se apuntan las líneas con errores
     * @return candidaturas leídas
     * @throws IOException si no se puede leer el archivo
     */
    private List<Oferta> leerCsv(File csv, List<String> errores) throws IOException {
        if (!csv.exists()) {
            throw new IllegalArgumentException("No se encuentra el archivo " + csv.getPath() + ".");
        }
        List<Oferta> ofertas = new ArrayList<>();
        try (BufferedReader lector = new BufferedReader(new FileReader(csv, StandardCharsets.UTF_8))) {
            String linea;
            int numero = 0;
            while ((linea = lector.readLine()) != null) {
                numero++;
                if (linea.isBlank() || linea.toLowerCase().startsWith("id;")) {
                    continue;
                }
                try {
                    ofertas.add(convertirLinea(linea));
                } catch (IllegalArgumentException e) {
                    errores.add("Línea " + numero + ": " + e.getMessage());
                }
            }
        }
        return ofertas;
    }

    /**
     * Convierte una línea del CSV en una candidatura. Si la columna notas tiene texto,
     * se añade como una nota con la fecha de postulación.
     *
     * @param linea línea con 7 campos separados por punto y coma
     * @return la candidatura
     * @throws IllegalArgumentException si faltan campos o algún dato no es válido
     */
    private Oferta convertirLinea(String linea) {
        String[] partes = linea.split(";", -1);
        if (partes.length < 7) {
            throw new IllegalArgumentException("Faltan campos.");
        }
        Oferta oferta = new Oferta();
        oferta.setTitulo(Validacion.limpiar(partes[1]));
        oferta.setEmpresa(new Empresa(null, Validacion.limpiar(partes[2]), null, null, null));
        oferta.setEstado(Estado.desdeTexto(partes[3]));
        try {
            oferta.setFechaPostulacion(LocalDate.parse(partes[4].trim(), Validacion.FORMATO_FECHA));
        } catch (DateTimeParseException e) {
            throw new IllegalArgumentException("Fecha no válida: " + partes[4].trim() + ". Usa dd/MM/yyyy.");
        }
        oferta.setEnlace(Validacion.limpiar(partes[5]));
        String textoNota = Validacion.limpiar(partes[6]);
        if (textoNota != null) {
            oferta.agregarNota(new Nota(textoNota, oferta.getFechaPostulacion()));
        }
        Validacion.obligatorio(oferta.getEmpresa().getNombre(), "empresa", 100);
        validarCampos(oferta);
        return oferta;
    }

    /**
     * Valida una candidatura del formulario antes de guardarla.
     *
     * @param oferta candidatura del formulario
     * @throws IllegalArgumentException si algún dato no es válido
     */
    private void validar(Oferta oferta) {
        oferta.setTitulo(Validacion.limpiar(oferta.getTitulo()));
        oferta.setDescripcion(Validacion.limpiar(oferta.getDescripcion()));
        oferta.setEnlace(Validacion.limpiar(oferta.getEnlace()));
        if (oferta.getEmpresa() == null || oferta.getEmpresa().getId() == null) {
            throw new IllegalArgumentException("Elige una empresa.");
        }
        validarCampos(oferta);
    }

    /**
     * Comprobaciones comunes al formulario y al CSV.
     *
     * @param oferta candidatura con los textos ya limpios
     * @throws IllegalArgumentException si algún dato no es válido
     */
    private void validarCampos(Oferta oferta) {
        Validacion.obligatorio(oferta.getTitulo(), "título", 150);
        if (oferta.getEstado() == null) {
            throw new IllegalArgumentException("Elige un estado.");
        }
        if (oferta.getFechaPostulacion() == null) {
            throw new IllegalArgumentException("La fecha de postulación es obligatoria.");
        }
        if (oferta.getFechaPostulacion().isAfter(LocalDate.now())) {
            throw new IllegalArgumentException("La fecha de postulación no puede ser futura.");
        }
        if (oferta.getSalario() != null && oferta.getSalario() < 0) {
            throw new IllegalArgumentException("El salario no puede ser negativo.");
        }
        Validacion.url(oferta.getEnlace(), "enlace");
    }
}
