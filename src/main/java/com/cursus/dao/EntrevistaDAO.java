package com.cursus.dao;

import com.cursus.db.HibernateUtil;
import com.cursus.model.Entrevista;
import com.cursus.model.Estado;
import com.cursus.model.Oferta;
import org.hibernate.SessionFactory;

import java.util.List;

/**
 * Acceso a datos de las entrevistas (tabla ENTREVISTA) con Hibernate. Cada método abre y cierra su propia sesión.
 */
public class EntrevistaDAO {

    private final SessionFactory sessionFactory;

    /**
     * Crea el DAO con la SessionFactory de la aplicación.
     */
    public EntrevistaDAO() {
        this(HibernateUtil.getSessionFactory());
    }

    /**
     * Crea el DAO con otra SessionFactory (la usan las pruebas con H2).
     *
     * @param sessionFactory fábrica de sesiones
     */
    public EntrevistaDAO(SessionFactory sessionFactory) {
        this.sessionFactory = sessionFactory;
    }

    /**
     * Lista las entrevistas de una candidatura (su historial completo, HU-15).
     *
     * @param idOferta identificador de la candidatura
     * @return las entrevistas, de la más antigua a la más reciente
     */
    public List<Entrevista> listarPorOferta(int idOferta) {
        return sessionFactory.fromSession(session -> session
                .createQuery("select e from Entrevista e where e.oferta.id = :id order by e.fecha, e.id",
                        Entrevista.class)
                .setParameter("id", idOferta)
                .list());
    }

    /**
     * Guarda una entrevista nueva. En la misma transacción, si la candidatura estaba
     * pendiente, pasa a «entrevista».
     *
     * @param entrevista entrevista sin id, con su candidatura
     * @throws IllegalArgumentException si la candidatura ya no existe
     */
    public void insertar(Entrevista entrevista) {
        sessionFactory.inTransaction(session -> {
            Oferta oferta = session.find(Oferta.class, entrevista.getOferta().getId());
            if (oferta == null) {
                throw new IllegalArgumentException("La candidatura ya no existe.");
            }
            entrevista.setOferta(oferta);
            session.persist(entrevista);
            // La oferta es persistente: basta con cambiarla, Hibernate hace el UPDATE en el commit
            if (oferta.getEstado() == Estado.PENDIENTE) {
                oferta.setEstado(Estado.ENTREVISTA);
            }
        });
    }

    /**
     * Actualiza una entrevista (find + cambiar campos).
     *
     * @param datos entrevista con los datos nuevos
     * @return {@code true} si existía
     */
    public boolean actualizar(Entrevista datos) {
        return sessionFactory.fromTransaction(session -> {
            Entrevista entrevista = session.find(Entrevista.class, datos.getId());
            if (entrevista == null) {
                return false;
            }
            entrevista.setFecha(datos.getFecha());
            entrevista.setTipo(datos.getTipo());
            entrevista.setNotas(datos.getNotas());
            entrevista.setResultado(datos.getResultado());
            return true;
        });
    }

    /**
     * Borra una entrevista.
     *
     * @param id identificador
     * @return {@code true} si existía
     */
    public boolean borrar(int id) {
        return sessionFactory.fromTransaction(session -> {
            Entrevista entrevista = session.find(Entrevista.class, id);
            if (entrevista == null) {
                return false;
            }
            session.remove(entrevista);
            return true;
        });
    }
}
