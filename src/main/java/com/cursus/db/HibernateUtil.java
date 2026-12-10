package com.cursus.db;

import org.hibernate.HibernateException;
import org.hibernate.SessionFactory;
import org.hibernate.cfg.Configuration;

import java.io.FileReader;
import java.io.IOException;
import java.io.Reader;
import java.nio.charset.StandardCharsets;
import java.util.Properties;

/**
 * Gestiona la única {@link SessionFactory} de la aplicación (patrón Singleton).
 * <p>
 * La configuración de Hibernate está en {@code hibernate.cfg.xml}. La URL, el usuario y la
 * contraseña de la base de datos se leen de {@code config.properties}, para tener la
 * conexión fuera del código, como en la v2.
 */
public class HibernateUtil {

    /** Archivo con los datos de conexión, en la carpeta desde la que se ejecuta la aplicación. */
    public static final String CONFIGURACION = "config.properties";

    private static final SessionFactory sessionFactory;

    static {
        try {
            Properties config = leerConfiguracion(CONFIGURACION);
            sessionFactory = new Configuration()
                    .configure()
                    .setProperty("hibernate.connection.url", config.getProperty("db.url"))
                    .setProperty("hibernate.connection.username", config.getProperty("db.usuario"))
                    .setProperty("hibernate.connection.password", config.getProperty("db.password", ""))
                    .buildSessionFactory();
        } catch (IOException | HibernateException ex) {
            System.err.println("No se ha podido crear la SessionFactory: " + ex.getMessage());
            throw new ExceptionInInitializerError(ex);
        }
    }

    private HibernateUtil() {
    }

    /**
     * Devuelve la SessionFactory de la aplicación.
     *
     * @return la única SessionFactory
     */
    public static SessionFactory getSessionFactory() {
        return sessionFactory;
    }

    /**
     * Comprueba que la base de datos responde y que las entidades están bien mapeadas,
     * lanzando una consulta HQL sencilla.
     *
     * @throws HibernateException si no se puede consultar la base de datos
     */
    public static void comprobarConexion() {
        sessionFactory.inSession(session ->
                session.createQuery("select count(e) from Empresa e", Long.class).getSingleResult());
    }

    /**
     * Lee un archivo de propiedades en UTF-8 (también lo usa la interfaz para los datos de Ollama).
     *
     * @param ruta ruta del archivo
     * @return las propiedades leídas
     * @throws IOException si el archivo no existe o no se puede leer
     */
    public static Properties leerConfiguracion(String ruta) throws IOException {
        Properties config = new Properties();
        try (Reader lector = new FileReader(ruta, StandardCharsets.UTF_8)) {
            config.load(lector);
        }
        if (config.getProperty("db.url") == null || config.getProperty("db.usuario") == null) {
            throw new IOException("Faltan db.url o db.usuario en " + ruta + ".");
        }
        return config;
    }
}
