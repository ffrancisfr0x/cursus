package com.cursus.ui;
import com.cursus.dao.EmpresaDAO;
import com.cursus.dao.EntrevistaDAO;
import com.cursus.dao.OfertaDAO;
import com.cursus.db.HibernateUtil;
import com.cursus.service.EmpresaService;
import com.cursus.service.EntrevistaService;
import com.cursus.service.OfertaService;

/**
 * Clase de utilidad que crea una sola vez los servicios de la aplicación y los
 * ofrece al resto de controladores de la interfaz.
 */
public final class Servicios {
    private static OfertaService ofertas;
    private static EmpresaService empresas;
    private static EntrevistaService entrevistas;

    /**
     * Constructor privado para impedir que se creen instancias de la clase.
     */
    private Servicios() {
    }

    /**
     * Crea los DAO y los servicios de candidaturas, empresas y entrevistas.
     * Los DAO usan la SessionFactory de {@link HibernateUtil}. Debe llamarse
     * una vez al arrancar la aplicación, antes de usar los métodos de acceso.
     */
    public static void iniciar() {
        ofertas = new OfertaService(new OfertaDAO());
        empresas = new EmpresaService(new EmpresaDAO());
        entrevistas = new EntrevistaService(new EntrevistaDAO());
    }

    /**
     * Cierra la SessionFactory (y con ella las conexiones). Se llama al cerrar la aplicación.
     */
    public static void cerrar() {
        if (ofertas != null) { // si no se llegó a iniciar, no hay nada que cerrar
            HibernateUtil.getSessionFactory().close();
        }
    }

    /**
     * Obtiene el servicio de candidaturas.
     *
     * @return el servicio de candidaturas
     */
    public static OfertaService ofertas() {
        return ofertas;
    }

    /**
     * Obtiene el servicio de empresas.
     *
     * @return el servicio de empresas
     */
    public static EmpresaService empresas() {
        return empresas;
    }

    /**
     * Obtiene el servicio de entrevistas.
     *
     * @return el servicio de entrevistas
     */
    public static EntrevistaService entrevistas() {
        return entrevistas;
    }
}