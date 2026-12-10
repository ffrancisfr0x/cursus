package com.cursus.service;

import com.cursus.dao.ContactoDAO;
import com.cursus.dao.EmpresaDAO;
import com.cursus.dao.EntrevistaDAO;
import com.cursus.dao.EstadisticaDAO;
import com.cursus.dao.NotaDAO;
import com.cursus.dao.OfertaDAO;
import com.cursus.model.Contacto;
import com.cursus.model.Empresa;
import com.cursus.model.Entrevista;
import com.cursus.model.Estado;
import com.cursus.model.FiltroOferta;
import com.cursus.model.Nota;
import com.cursus.model.Oferta;
import com.cursus.model.Recuento;
import jakarta.persistence.PersistenceException;
import org.hibernate.SessionFactory;
import org.hibernate.cfg.Configuration;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Pruebas de integración: servicios, DAO y mapeo de Hibernate contra una base de datos H2 en memoria.
 * <p>
 * Se usa el mismo hibernate.cfg.xml cambiando la conexión con {@code setProperty}, y Hibernate
 * crea las tablas a partir de las entidades ({@code hbm2ddl.auto = create-drop}).
 */
class HibernateH2Test {

    private static final String CSV = """
            id;titulo;empresa;estado;fechaPostulacion;enlace;notas
            1;Desarrollador Java;Indra;pendiente;15/10/2026;https://indra.es/1;Repasar Spring Boot
            2;Analista de Datos;DataSoft;entrevista;05/09/2026;;Llamada del reclutador
            3;Full Stack Developer;Indra;entrevista;18/08/2026;;
            4;QA Engineer;TechCorp;rechazado;02/08/2026;;Buscaban más experiencia
            5;Business Analyst;DataSoft;aceptado;20/09/2026;;
            """;

    private SessionFactory sessionFactory;
    private OfertaDAO ofertaDAO;
    private OfertaService ofertas;
    private EmpresaService empresas;
    private EntrevistaService entrevistas;
    private NotaService notas;
    private ContactoService contactos;
    private EstadisticaService estadisticas;

    @BeforeEach
    void preparar() {
        sessionFactory = new Configuration()
                .configure()
                .setProperty("hibernate.connection.driver_class", "org.h2.Driver")
                .setProperty("hibernate.connection.url", "jdbc:h2:mem:" + UUID.randomUUID() + ";MODE=MySQL")
                .setProperty("hibernate.connection.username", "sa")
                .setProperty("hibernate.connection.password", "")
                .setProperty("hibernate.hbm2ddl.auto", "create-drop")
                .buildSessionFactory();

        ofertaDAO = new OfertaDAO(sessionFactory);
        ofertas = new OfertaService(ofertaDAO);
        empresas = new EmpresaService(new EmpresaDAO(sessionFactory));
        entrevistas = new EntrevistaService(new EntrevistaDAO(sessionFactory));
        notas = new NotaService(new NotaDAO(sessionFactory));
        contactos = new ContactoService(new ContactoDAO(sessionFactory));
        estadisticas = new EstadisticaService(new EstadisticaDAO(sessionFactory));
    }

    @AfterEach
    void cerrar() {
        sessionFactory.close();
    }

    private File csv(String contenido) throws IOException {
        Path archivo = Files.createTempFile("cursus", ".csv");
        Files.writeString(archivo, contenido, StandardCharsets.UTF_8);
        archivo.toFile().deleteOnExit();
        return archivo.toFile();
    }

    private int importarEjemplo() throws IOException {
        return ofertas.importar(csv(CSV), new ArrayList<>());
    }

    private Empresa empresa(String nombre) {
        return empresas.listar().stream().filter(e -> e.getNombre().equals(nombre)).findFirst().orElseThrow();
    }

    private Oferta oferta(String titulo) {
        return ofertas.buscar(new FiltroOferta()).stream()
                .filter(o -> o.getTitulo().equals(titulo)).findFirst().orElseThrow();
    }

    @Test
    void importarCreaEmpresasOfertasYNotas() throws IOException {
        assertEquals(5, importarEjemplo());
        assertEquals(3, empresas.listar().size());
        // La columna «notas» del CSV se convierte en una Nota de la candidatura
        List<Nota> suyas = notas.listarPorOferta(oferta("Desarrollador Java").getId());
        assertEquals(1, suyas.size());
        assertEquals("Repasar Spring Boot", suyas.get(0).getContenido());
    }

    @Test
    void filtroCombinadoPorEmpresaYEstado() throws IOException {
        importarEjemplo();
        FiltroOferta filtro = new FiltroOferta();
        filtro.setEmpresa("indra");
        filtro.setEstado(Estado.ENTREVISTA);
        List<Oferta> resultado = ofertas.buscar(filtro);
        assertEquals(1, resultado.size());
        assertEquals("Full Stack Developer", resultado.get(0).getTitulo());
        // @ManyToOne es EAGER: la empresa se puede leer con la sesión ya cerrada
        assertEquals("Indra", resultado.get(0).getEmpresa().getNombre());
    }

    @Test
    void filtroPorFechas() throws IOException {
        importarEjemplo();
        FiltroOferta filtro = new FiltroOferta();
        filtro.setFechaDesde(LocalDate.of(2026, 9, 1));
        filtro.setFechaHasta(LocalDate.of(2026, 9, 30));
        assertEquals(2, ofertas.buscar(filtro).size());
    }

    @Test
    void editarUnaOfertaGuardaLosCambios() throws IOException {
        importarEjemplo();
        Oferta oferta = oferta("QA Engineer");
        oferta.setSalario(25000.0);
        oferta.setTitulo("QA Engineer Junior");
        ofertas.guardar(oferta);
        Oferta guardada = ofertas.ver(oferta.getId());
        assertEquals("QA Engineer Junior", guardada.getTitulo());
        assertEquals(25000.0, guardada.getSalario());
    }

    @Test
    void anadirEntrevistaAUnaOfertaPendienteLaPasaAEntrevista() throws IOException {
        importarEjemplo();
        Oferta pendiente = oferta("Desarrollador Java");

        Entrevista entrevista = new Entrevista();
        entrevista.setOferta(pendiente);
        entrevista.setFecha(LocalDate.now());
        entrevista.setTipo("técnica");
        entrevista.setResultado("pendiente");
        entrevistas.guardar(entrevista);

        assertEquals(Estado.ENTREVISTA, ofertas.ver(pendiente.getId()).getEstado());
        assertEquals(1, entrevistas.listarPorOferta(pendiente.getId()).size());
    }

    @Test
    void crearEditarYBorrarNotas() throws IOException {
        importarEjemplo();
        int id = oferta("Full Stack Developer").getId();

        Nota nota = new Nota("Llamar el lunes", LocalDate.now());
        notas.guardar(nota, id);
        assertEquals(1, notas.listarPorOferta(id).size());

        nota.setContenido("Llamar el martes");
        notas.guardar(nota, id);
        assertEquals("Llamar el martes", notas.listarPorOferta(id).get(0).getContenido());

        notas.borrar(nota.getId());
        assertEquals(0, notas.listarPorOferta(id).size());
        assertThrows(IllegalArgumentException.class, () -> notas.guardar(new Nota("  ", null), id));
    }

    @Test
    void contactosConYSinEmpresa() throws IOException {
        importarEjemplo();
        Empresa indra = empresa("Indra");
        Contacto lucia = new Contacto();
        lucia.setNombre("Lucía Pérez");
        lucia.setEmail("lucia@indra.es");
        lucia.setEmpresaActual(indra);
        contactos.guardar(lucia);
        Contacto ana = new Contacto();
        ana.setNombre("Ana Torres");
        contactos.guardar(ana);

        assertEquals(2, contactos.listar().size());
        assertEquals(1, contactos.listarPorEmpresa(indra.getId()).size());

        Contacto mal = new Contacto();
        mal.setNombre("Sin arroba");
        mal.setEmail("correo-mal");
        assertThrows(IllegalArgumentException.class, () -> contactos.guardar(mal));
    }

    @Test
    void borrarEmpresaBorraSusOfertasEnCascadaYDesvinculaSusContactos() throws IOException {
        importarEjemplo();
        Empresa indra = empresa("Indra");
        Contacto lucia = new Contacto();
        lucia.setNombre("Lucía Pérez");
        lucia.setEmpresaActual(indra);
        contactos.guardar(lucia);
        int notaDeIndra = notas.listarPorOferta(oferta("Desarrollador Java").getId()).get(0).getId();

        assertEquals(2, empresas.borrar(indra.getId()));
        assertEquals(3, ofertas.buscar(new FiltroOferta()).size());
        // El contacto sigue existiendo, pero ya sin empresa
        assertNull(contactos.listar().get(0).getEmpresaActual());
        // La nota de la oferta borrada se ha borrado con ella (cascada)
        assertThrows(IllegalArgumentException.class, () -> notas.borrar(notaDeIndra));
    }

    @Test
    void empresaConNombreRepetidoLanzaError() throws IOException {
        importarEjemplo();
        Empresa copia = new Empresa();
        copia.setNombre("INDRA");
        assertThrows(IllegalArgumentException.class, () -> empresas.guardar(copia));
    }

    @Test
    void estadisticasPorEmpresaEstadoYMes() throws IOException {
        importarEjemplo();
        List<Recuento> porEmpresa = estadisticas.porEmpresa();
        assertEquals(3, porEmpresa.size());
        assertEquals(2, porEmpresa.get(0).cantidad());

        List<Recuento> porEstado = estadisticas.porEstado();
        assertEquals(4, porEstado.size());
        assertEquals(20.0, EstadisticaService.tasaExito(porEstado));

        List<Recuento> porMes = estadisticas.porMes();
        assertEquals(3, porMes.size());
        assertEquals(2, porMes.get(0).cantidad()); // agosto: 2
    }

    @Test
    void siFallaUnaOfertaAlImportarNoSeGuardaNinguna() {
        Oferta buena = new Oferta();
        buena.setTitulo("Buena");
        buena.setEmpresa(new Empresa(null, "Nueva SL", null, null, null));
        buena.setEstado(Estado.PENDIENTE);
        buena.setFechaPostulacion(LocalDate.now());
        Oferta sinTitulo = new Oferta();   // el título es obligatorio en la tabla
        sinTitulo.setEmpresa(new Empresa(null, "Nueva SL", null, null, null));
        sinTitulo.setEstado(Estado.PENDIENTE);
        sinTitulo.setFechaPostulacion(LocalDate.now());

        assertThrows(PersistenceException.class, () -> ofertaDAO.insertarTodas(List.of(buena, sinTitulo)));
        // Rollback: ni la primera oferta ni la empresa nueva se han guardado
        assertTrue(ofertas.buscar(new FiltroOferta()).isEmpty());
        assertTrue(empresas.listar().isEmpty());
    }
}
