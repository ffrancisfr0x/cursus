package com.cursus.service;

import com.cursus.dao.NotaDAO;
import com.cursus.model.Nota;

import java.time.LocalDate;
import java.util.List;

/**
 * Lógica de las notas de una candidatura (HU-17).
 */
public class NotaService {

    private final NotaDAO notaDAO;

    /**
     * Crea el servicio.
     *
     * @param notaDAO acceso a las notas
     */
    public NotaService(NotaDAO notaDAO) {
        this.notaDAO = notaDAO;
    }

    /**
     * Devuelve las notas de una candidatura.
     *
     * @param idOferta identificador de la candidatura
     * @return lista de notas, de la más reciente a la más antigua
     */
    public List<Nota> listarPorOferta(int idOferta) {
        return notaDAO.listarPorOferta(idOferta);
    }

    /**
     * Guarda una nota: si no tiene ID la crea en la candidatura indicada y, si no, la actualiza.
     *
     * @param nota     nota con el contenido y la fecha
     * @param idOferta identificador de la candidatura (solo se usa al crear)
     * @throws IllegalArgumentException si algún dato no es válido o la candidatura no existe
     */
    public void guardar(Nota nota, int idOferta) {
        nota.setContenido(Validacion.limpiar(nota.getContenido()));
        Validacion.obligatorio(nota.getContenido(), "nota", 2000);
        if (nota.getFecha() == null) {
            nota.setFecha(LocalDate.now());
        }
        if (nota.getFecha().isAfter(LocalDate.now())) {
            throw new IllegalArgumentException("La fecha de la nota no puede ser futura.");
        }

        if (nota.getId() == null) {
            notaDAO.insertar(nota, idOferta);
        } else if (!notaDAO.actualizar(nota)) {
            throw new IllegalArgumentException("No existe ninguna nota con el ID " + nota.getId() + ".");
        }
    }

    /**
     * Borra una nota.
     *
     * @param id identificador
     * @throws IllegalArgumentException si no existe
     */
    public void borrar(int id) {
        if (!notaDAO.borrar(id)) {
            throw new IllegalArgumentException("No existe ninguna nota con el ID " + id + ".");
        }
    }
}
