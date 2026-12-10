package com.cursus.dao;

import com.cursus.db.HibernateUtil;
import org.hibernate.SessionFactory;

import java.util.List;

/**
 * Consultas HQL de agrupación para las estadísticas (HU-14). Cada método abre y cierra su propia sesión.
 */
public class EstadisticaDAO {

    private final SessionFactory sessionFactory;

    /**
     * Crea el DAO con la SessionFactory de la aplicación.
     */
    public EstadisticaDAO() {
        this(HibernateUtil.getSessionFactory());
    }

    /**
     * Crea el DAO con otra SessionFactory (la usan las pruebas con H2).
     *
     * @param sessionFactory fábrica de sesiones
     */
    public EstadisticaDAO(SessionFactory sessionFactory) {
        this.sessionFactory = sessionFactory;
    }

    /**
     * Número de candidaturas de cada empresa.
     *
     * @return filas {nombre de la empresa (String), número de candidaturas (Long)}, de más a menos
     */
    public List<Object[]> ofertasPorEmpresa() {
        return sessionFactory.fromSession(session -> session.createQuery(
                "select o.empresa.nombre, count(o) from Oferta o"
                        + " group by o.empresa.nombre"
                        + " order by count(o) desc, o.empresa.nombre", Object[].class).list());
    }

    /**
     * Número de candidaturas en cada estado.
     *
     * @return filas {estado en minúsculas (String), número de candidaturas (Long)}
     */
    public List<Object[]> ofertasPorEstado() {
        return sessionFactory.fromSession(session -> session.createQuery(
                "select o.estado, count(o) from Oferta o group by o.estado", Object[].class).list());
    }

    /**
     * Número de candidaturas por mes de postulación.
     *
     * @return filas {año (Integer), mes de 1 a 12 (Integer), número de candidaturas (Long)}
     */
    public List<Object[]> ofertasPorMes() {
        return sessionFactory.fromSession(session -> session.createQuery(
                "select year(o.fechaPostulacion), month(o.fechaPostulacion), count(o) from Oferta o"
                        + " group by year(o.fechaPostulacion), month(o.fechaPostulacion)", Object[].class).list());
    }
}
