package com.cursus.service;

import com.cursus.dao.EntrevistaDAO;
import com.cursus.model.Entrevista;

import java.util.List;

/**
 * Lógica de las entrevistas de una candidatura.
 */
public class EntrevistaService {

    private final EntrevistaDAO entrevistaDAO;

    /**
     * Crea el servicio.
     *
     * @param entrevistaDAO acceso a las entrevistas
     */
    public EntrevistaService(EntrevistaDAO entrevistaDAO) {
        this.entrevistaDAO = entrevistaDAO;
    }

    /**
     * Devuelve el historial de entrevistas de una candidatura (HU-15).
     *
     * @param idOferta identificador de la candidatura
     * @return lista de entrevistas
     */
    public List<Entrevista> listarPorOferta(int idOferta) {
        return entrevistaDAO.listarPorOferta(idOferta);
    }

    /**
     * Guarda una entrevista: si no tiene ID la crea y, si no, la actualiza.
     * <p>
     * Al crear una entrevista de una candidatura «pendiente», la candidatura pasa a «entrevista».
     * El DAO guarda la entrevista y cambia el estado en una sola transacción.
     *
     * @param entrevista entrevista con los datos del formulario (y su oferta, si es nueva)
     * @throws IllegalArgumentException si algún dato no es válido o la candidatura no existe
     */
    public void guardar(Entrevista entrevista) {
        validar(entrevista);
        if (entrevista.getId() == null) {
            entrevistaDAO.insertar(entrevista);
        } else if (!entrevistaDAO.actualizar(entrevista)) {
            throw new IllegalArgumentException("No existe ninguna entrevista con el ID " + entrevista.getId() + ".");
        }
    }

    /**
     * Borra una entrevista.
     *
     * @param id identificador
     * @throws IllegalArgumentException si no existe
     */
    public void borrar(int id) {
        if (!entrevistaDAO.borrar(id)) {
            throw new IllegalArgumentException("No existe ninguna entrevista con el ID " + id + ".");
        }
    }

    /**
     * Comprueba los datos de una entrevista.
     *
     * @param entrevista entrevista del formulario
     * @throws IllegalArgumentException si algún dato no es válido
     */
    private void validar(Entrevista entrevista) {
        entrevista.setNotas(Validacion.limpiar(entrevista.getNotas()));
        if (entrevista.getId() == null && entrevista.getOferta() == null) {
            throw new IllegalArgumentException("Falta la candidatura de la entrevista.");
        }
        if (entrevista.getFecha() == null) {
            throw new IllegalArgumentException("La fecha de la entrevista es obligatoria.");
        }
        if (!Entrevista.TIPOS.contains(entrevista.getTipo())) {
            throw new IllegalArgumentException("Elige un tipo de entrevista.");
        }
        if (!Entrevista.RESULTADOS.contains(entrevista.getResultado())) {
            throw new IllegalArgumentException("Elige un resultado.");
        }
    }
}
