package com.cursus.dao;

import com.cursus.db.HibernateUtil;
import com.cursus.model.Empresa;
import com.cursus.model.Estado;
import com.cursus.model.FiltroOferta;
import com.cursus.model.Oferta;
import org.hibernate.SessionFactory;
import org.hibernate.query.Query;

import java.time.LocalDate;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Acceso a datos de las candidaturas (tabla OFERTA) con Hibernate.
 * <p>
 * Cada método abre su propia sesión con {@code fromSession} (lecturas) o
 * {@code fromTransaction} (escrituras): Hibernate hace el commit al terminar,
 * o el rollback si algo falla, y cierra la sesión.
 */
public class OfertaDAO {

    private final SessionFactory sessionFactory;

    /**
     * Crea el DAO con la SessionFactory de la aplicación.
     */
    public OfertaDAO() {
        this(HibernateUtil.getSessionFactory());
    }

    /**
     * Crea el DAO con otra SessionFactory (la usan las pruebas con H2).
     *
     * @param sessionFactory fábrica de sesiones
     */
    public OfertaDAO(SessionFactory sessionFactory) {
        this.sessionFactory = sessionFactory;
    }

    /**
     * Busca las candidaturas que cumplen todos los criterios rellenos del filtro (HQL dinámico).
     *
     * @param filtro criterios de búsqueda; los que valen {@code null} no se aplican
     * @return las candidaturas, de la más reciente a la más antigua
     */
    public List<Oferta> buscar(FiltroOferta filtro) {
        StringBuilder hql = new StringBuilder("select o from Oferta o where 1 = 1");
        Map<String, Object> parametros = new HashMap<>();

        if (filtro.getTitulo() != null) {
            hql.append(" and lower(o.titulo) like :titulo");
            parametros.put("titulo", "%" + filtro.getTitulo().toLowerCase() + "%");
        }
        if (filtro.getEmpresa() != null) {
            hql.append(" and lower(o.empresa.nombre) like :empresa");
            parametros.put("empresa", "%" + filtro.getEmpresa().toLowerCase() + "%");
        }
        if (filtro.getEstado() != null) {
            hql.append(" and o.estado = :estado");
            parametros.put("estado", filtro.getEstado().toString());
        }
        if (filtro.getSalarioMinimo() != null) {
            hql.append(" and o.salario >= :salarioMinimo");
            parametros.put("salarioMinimo", filtro.getSalarioMinimo());
        }
        if (filtro.getSalarioMaximo() != null) {
            hql.append(" and o.salario <= :salarioMaximo");
            parametros.put("salarioMaximo", filtro.getSalarioMaximo());
        }
        if (filtro.getFechaDesde() != null) {
            hql.append(" and o.fechaPostulacion >= :fechaDesde");
            parametros.put("fechaDesde", filtro.getFechaDesde());
        }
        if (filtro.getFechaHasta() != null) {
            hql.append(" and o.fechaPostulacion <= :fechaHasta");
            parametros.put("fechaHasta", filtro.getFechaHasta());
        }
        hql.append(" order by o.fechaPostulacion desc, o.id desc");

        return sessionFactory.fromSession(session -> {
            Query<Oferta> consulta = session.createQuery(hql.toString(), Oferta.class);
            for (Map.Entry<String, Object> parametro : parametros.entrySet()) {
                consulta.setParameter(parametro.getKey(), parametro.getValue());
            }
            return consulta.list();
        });
    }

    /**
     * Busca una candidatura por su identificador.
     *
     * @param id identificador
     * @return la candidatura (con su empresa), o {@code null} si no existe
     */
    public Oferta buscarPorId(int id) {
        return sessionFactory.fromSession(session -> session.find(Oferta.class, id));
    }

    /**
     * Guarda una candidatura nueva. Hibernate le asigna el id.
     *
     * @param oferta candidatura sin id
     * @throws IllegalArgumentException si su empresa ya no existe
     */
    public void insertar(Oferta oferta) {
        sessionFactory.inTransaction(session -> {
            Empresa empresa = session.find(Empresa.class, oferta.getEmpresa().getId());
            if (empresa == null) {
                throw new IllegalArgumentException("La empresa elegida ya no existe.");
            }
            oferta.setEmpresa(empresa);
            session.persist(oferta);
        });
    }

    /**
     * Guarda una lista de candidaturas importadas en <b>una sola transacción</b>: o se guardan
     * todas o ninguna. Las empresas que no existen se crean.
     *
     * @param ofertas candidaturas nuevas; su empresa solo trae el nombre
     * @return cuántas empresas se han creado
     */
    public int insertarTodas(List<Oferta> ofertas) {
        return sessionFactory.fromTransaction(session -> {
            Map<String, Empresa> empresas = new HashMap<>();
            int creadas = 0;
            for (Oferta oferta : ofertas) {
                String nombre = oferta.getEmpresa().getNombre();
                Empresa empresa = empresas.get(nombre.toLowerCase());
                if (empresa == null) {
                    List<Empresa> encontradas = session
                            .createQuery("select e from Empresa e where lower(e.nombre) = :nombre", Empresa.class)
                            .setParameter("nombre", nombre.toLowerCase())
                            .list();
                    if (encontradas.isEmpty()) {
                        empresa = new Empresa(null, nombre, null, null, LocalDate.now());
                        session.persist(empresa);
                        creadas++;
                    } else {
                        empresa = encontradas.get(0);
                    }
                    empresas.put(nombre.toLowerCase(), empresa);
                }
                oferta.setEmpresa(empresa);
                // Cascade ALL: al guardar la oferta se guardan también sus notas
                session.persist(oferta);
            }
            return creadas;
        });
    }

    /**
     * Actualiza los datos de una candidatura.
     * <p>
     * Se carga la oferta con {@code find} (queda persistente) y se copian los campos:
     * Hibernate detecta los cambios (dirty checking) y hace el UPDATE en el commit.
     *
     * @param datos candidatura con los datos nuevos
     * @return {@code true} si existía y se ha actualizado
     */
    public boolean actualizar(Oferta datos) {
        return sessionFactory.fromTransaction(session -> {
            Oferta oferta = session.find(Oferta.class, datos.getId());
            if (oferta == null) {
                return false;
            }
            Empresa empresa = session.find(Empresa.class, datos.getEmpresa().getId());
            if (empresa == null) {
                throw new IllegalArgumentException("La empresa elegida ya no existe.");
            }
            oferta.setEmpresa(empresa);
            oferta.setTitulo(datos.getTitulo());
            oferta.setDescripcion(datos.getDescripcion());
            oferta.setEstado(datos.getEstado());
            oferta.setFechaPostulacion(datos.getFechaPostulacion());
            oferta.setEnlace(datos.getEnlace());
            oferta.setSalario(datos.getSalario());
            return true;
        });
    }

    /**
     * Cambia solo el estado de una candidatura.
     *
     * @param id     identificador
     * @param estado nuevo estado
     * @return {@code true} si existía
     */
    public boolean cambiarEstado(int id, Estado estado) {
        return sessionFactory.fromTransaction(session -> {
            Oferta oferta = session.find(Oferta.class, id);
            if (oferta == null) {
                return false;
            }
            oferta.setEstado(estado);
            return true;
        });
    }

    /**
     * Borra una candidatura. Sus entrevistas y notas se borran con ella (cascada).
     *
     * @param id identificador
     * @return {@code true} si existía y se ha borrado
     */
    public boolean borrar(int id) {
        return sessionFactory.fromTransaction(session -> {
            Oferta oferta = session.find(Oferta.class, id);
            if (oferta == null) {
                return false;
            }
            session.remove(oferta);
            return true;
        });
    }
}
