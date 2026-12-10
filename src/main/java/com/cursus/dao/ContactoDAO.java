package com.cursus.dao;

import com.cursus.db.HibernateUtil;
import com.cursus.model.Contacto;
import com.cursus.model.Empresa;
import org.hibernate.Session;
import org.hibernate.SessionFactory;

import java.util.List;

/**
 * Acceso a datos de los contactos profesionales (tabla CONTACTO) con Hibernate. Cada método abre y cierra su propia sesión.
 */
public class ContactoDAO {

    private final SessionFactory sessionFactory;

    /**
     * Crea el DAO con la SessionFactory de la aplicación.
     */
    public ContactoDAO() {
        this(HibernateUtil.getSessionFactory());
    }

    /**
     * Crea el DAO con otra SessionFactory (la usan las pruebas con H2).
     *
     * @param sessionFactory fábrica de sesiones
     */
    public ContactoDAO(SessionFactory sessionFactory) {
        this.sessionFactory = sessionFactory;
    }

    /**
     * Lista todos los contactos.
     *
     * @return los contactos ordenados por nombre
     */
    public List<Contacto> listar() {
        return sessionFactory.fromSession(session ->
                session.createQuery("select c from Contacto c order by c.nombre", Contacto.class).list());
    }

    /**
     * Lista los contactos que trabajan en una empresa.
     *
     * @param idEmpresa identificador de la empresa
     * @return sus contactos ordenados por nombre
     */
    public List<Contacto> listarPorEmpresa(int idEmpresa) {
        return sessionFactory.fromSession(session -> session
                .createQuery("select c from Contacto c where c.empresaActual.id = :id order by c.nombre",
                        Contacto.class)
                .setParameter("id", idEmpresa)
                .list());
    }

    /**
     * Guarda un contacto nuevo. Hibernate le asigna el id.
     *
     * @param contacto contacto sin id; su empresa puede ser {@code null}
     */
    public void insertar(Contacto contacto) {
        sessionFactory.inTransaction(session -> {
            contacto.setEmpresaActual(empresaGuardada(session, contacto.getEmpresaActual()));
            session.persist(contacto);
        });
    }

    /**
     * Actualiza un contacto (find + cambiar campos).
     *
     * @param datos contacto con los datos nuevos
     * @return {@code true} si existía
     */
    public boolean actualizar(Contacto datos) {
        return sessionFactory.fromTransaction(session -> {
            Contacto contacto = session.find(Contacto.class, datos.getId());
            if (contacto == null) {
                return false;
            }
            contacto.setNombre(datos.getNombre());
            contacto.setEmail(datos.getEmail());
            contacto.setTelefono(datos.getTelefono());
            contacto.setEmpresaActual(empresaGuardada(session, datos.getEmpresaActual()));
            contacto.setPuesto(datos.getPuesto());
            contacto.setFechaContacto(datos.getFechaContacto());
            contacto.setNotas(datos.getNotas());
            return true;
        });
    }

    /**
     * Borra un contacto.
     *
     * @param id identificador
     * @return {@code true} si existía
     */
    public boolean borrar(int id) {
        return sessionFactory.fromTransaction(session -> {
            Contacto contacto = session.find(Contacto.class, id);
            if (contacto == null) {
                return false;
            }
            session.remove(contacto);
            return true;
        });
    }

    /**
     * Carga en la sesión la empresa elegida en el formulario.
     *
     * @param session sesión abierta
     * @param empresa empresa elegida, o {@code null}
     * @return la empresa cargada, o {@code null} si no se eligió ninguna
     * @throws IllegalArgumentException si la empresa ya no existe
     */
    private Empresa empresaGuardada(Session session, Empresa empresa) {
        if (empresa == null) {
            return null;
        }
        Empresa guardada = session.find(Empresa.class, empresa.getId());
        if (guardada == null) {
            throw new IllegalArgumentException("La empresa elegida ya no existe.");
        }
        return guardada;
    }
}
