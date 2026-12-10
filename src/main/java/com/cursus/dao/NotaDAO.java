package com.cursus.dao;

import com.cursus.db.HibernateUtil;
import com.cursus.model.Nota;
import com.cursus.model.Oferta;
import org.hibernate.SessionFactory;

import java.util.List;

/**
 * Acceso a datos de las notas de las candidaturas (tabla NOTA) con Hibernate. Cada método abre y cierra su propia sesión.
 */
public class NotaDAO {

    private final SessionFactory sessionFactory;

    /**
     * Crea el DAO con la SessionFactory de la aplicación.
     */
    public NotaDAO() {
        this(HibernateUtil.getSessionFactory());
    }

    /**
     * Crea el DAO con otra SessionFactory (la usan las pruebas con H2).
     *
     * @param sessionFactory fábrica de sesiones
     */
    public NotaDAO(SessionFactory sessionFactory) {
        this.sessionFactory = sessionFactory;
    }

    /**
     * Lista las notas de una candidatura.
     *
     * @param idOferta identificador de la candidatura
     * @return las notas, de la más reciente a la más antigua
     */
    public List<Nota> listarPorOferta(int idOferta) {
        return sessionFactory.fromSession(session -> session
                .createQuery("select n from Nota n where n.oferta.id = :id order by n.fecha desc, n.id desc",
                        Nota.class)
                .setParameter("id", idOferta)
                .list());
    }

    /**
     * Guarda una nota nueva en una candidatura.
     *
     * @param nota     nota sin id
     * @param idOferta identificador de la candidatura
     * @throws IllegalArgumentException si la candidatura no existe
     */
    public void insertar(Nota nota, int idOferta) {
        sessionFactory.inTransaction(session -> {
            Oferta oferta = session.find(Oferta.class, idOferta);
            if (oferta == null) {
                throw new IllegalArgumentException("La candidatura ya no existe.");
            }
            oferta.agregarNota(nota);
            session.persist(nota);
        });
    }

    /**
     * Actualiza el texto y la fecha de una nota (find + cambiar campos).
     *
     * @param datos nota con los datos nuevos
     * @return {@code true} si existía
     */
    public boolean actualizar(Nota datos) {
        return sessionFactory.fromTransaction(session -> {
            Nota nota = session.find(Nota.class, datos.getId());
            if (nota == null) {
                return false;
            }
            nota.setContenido(datos.getContenido());
            nota.setFecha(datos.getFecha());
            return true;
        });
    }

    /**
     * Borra una nota.
     *
     * @param id identificador
     * @return {@code true} si existía
     */
    public boolean borrar(int id) {
        return sessionFactory.fromTransaction(session -> {
            Nota nota = session.find(Nota.class, id);
            if (nota == null) {
                return false;
            }
            session.remove(nota);
            return true;
        });
    }
}
