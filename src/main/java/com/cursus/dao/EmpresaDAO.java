package com.cursus.dao;

import com.cursus.db.HibernateUtil;
import com.cursus.model.Empresa;
import org.hibernate.SessionFactory;

import java.util.List;

/**
 * Acceso a datos de las empresas (tabla EMPRESA) con Hibernate. Cada método abre y cierra su propia sesión.
 */
public class EmpresaDAO {

    private final SessionFactory sessionFactory;

    /**
     * Crea el DAO con la SessionFactory de la aplicación.
     */
    public EmpresaDAO() {
        this(HibernateUtil.getSessionFactory());
    }

    /**
     * Crea el DAO con otra SessionFactory (la usan las pruebas con H2).
     *
     * @param sessionFactory fábrica de sesiones
     */
    public EmpresaDAO(SessionFactory sessionFactory) {
        this.sessionFactory = sessionFactory;
    }

    /**
     * Lista todas las empresas.
     *
     * @return las empresas ordenadas por nombre
     */
    public List<Empresa> listar() {
        return sessionFactory.fromSession(session ->
                session.createQuery("select e from Empresa e order by e.nombre", Empresa.class).list());
    }

    /**
     * Busca una empresa por su nombre, sin distinguir mayúsculas.
     *
     * @param nombre nombre exacto
     * @return la empresa, o {@code null} si no hay ninguna con ese nombre
     */
    public Empresa buscarPorNombre(String nombre) {
        return sessionFactory.fromSession(session -> session
                .createQuery("select e from Empresa e where lower(e.nombre) = :nombre", Empresa.class)
                .setParameter("nombre", nombre.toLowerCase())
                .uniqueResult());
    }

    /**
     * Guarda una empresa nueva. Hibernate le asigna el id.
     *
     * @param empresa empresa sin id
     */
    public void insertar(Empresa empresa) {
        sessionFactory.inTransaction(session -> session.persist(empresa));
    }

    /**
     * Actualiza los datos de una empresa (find + cambiar campos: dirty checking).
     *
     * @param datos empresa con los datos nuevos
     * @return {@code true} si existía y se ha actualizado
     */
    public boolean actualizar(Empresa datos) {
        return sessionFactory.fromTransaction(session -> {
            Empresa empresa = session.find(Empresa.class, datos.getId());
            if (empresa == null) {
                return false;
            }
            empresa.setNombre(datos.getNombre());
            empresa.setSector(datos.getSector());
            empresa.setWeb(datos.getWeb());
            return true;
        });
    }

    /**
     * Borra una empresa en una sola transacción:
     * <ol>
     *   <li>sus contactos se quedan sin empresa (UPDATE en HQL);</li>
     *   <li>se borra la empresa, y con ella sus ofertas (cascada REMOVE), que a su vez
     *       borran sus entrevistas y notas.</li>
     * </ol>
     *
     * @param id identificador
     * @return cuántas candidaturas se han borrado con ella, o -1 si la empresa no existe
     */
    public int borrar(int id) {
        return sessionFactory.fromTransaction(session -> {
            Empresa empresa = session.find(Empresa.class, id);
            if (empresa == null) {
                return -1;
            }
            // La colección es LAZY, pero aquí la sesión sigue abierta: se puede recorrer
            int ofertas = empresa.getOfertas().size();
            session.createQuery("update Contacto c set c.empresaActual = null where c.empresaActual.id = :id")
                    .setParameter("id", id)
                    .executeUpdate();
            session.remove(empresa);
            return ofertas;
        });
    }
}
