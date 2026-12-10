package com.cursus.model;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;

import java.io.Serializable;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * Empresa a la que se han enviado candidaturas. Entidad mapeada a la tabla EMPRESA.
 */
@Entity
@Table(name = "empresa")
public class Empresa implements Serializable {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @Column(name = "nombre", nullable = false, unique = true, length = 100)
    private String nombre;

    @Column(name = "sector", length = 60)
    private String sector;

    @Column(name = "web", length = 255)
    private String web;

    @Column(name = "fechaRegistro", nullable = false)
    private LocalDate fechaRegistro;

    /** Ofertas de la empresa. Al borrar la empresa se borran también (cascada). */
    @OneToMany(mappedBy = "empresa", cascade = CascadeType.REMOVE)
    private List<Oferta> ofertas = new ArrayList<>();

    /** Contactos que trabajan en la empresa. */
    @OneToMany(mappedBy = "empresaActual")
    private List<Contacto> contactos = new ArrayList<>();

    /**
     * Constructor vacío: lo necesita Hibernate y lo usan los formularios.
     */
    public Empresa() {
    }

    /**
     * Crea una empresa con todos sus datos.
     *
     * @param id            identificador ({@code null} si todavía no está guardada)
     * @param nombre        nombre de la empresa
     * @param sector        sector de actividad, o {@code null}
     * @param web           web corporativa, o {@code null}
     * @param fechaRegistro fecha en la que se registró en el sistema
     */
    public Empresa(Integer id, String nombre, String sector, String web, LocalDate fechaRegistro) {
        this.id = id;
        this.nombre = nombre;
        this.sector = sector;
        this.web = web;
        this.fechaRegistro = fechaRegistro;
    }

    /** @return el identificador, o {@code null} si la empresa todavía no está guardada */
    public Integer getId() {
        return id;
    }

    /** @param id nuevo identificador */
    public void setId(Integer id) {
        this.id = id;
    }

    /** @return el nombre de la empresa */
    public String getNombre() {
        return nombre;
    }

    /** @param nombre nuevo nombre */
    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    /** @return el sector de actividad, o {@code null} */
    public String getSector() {
        return sector;
    }

    /** @param sector nuevo sector */
    public void setSector(String sector) {
        this.sector = sector;
    }

    /** @return la web corporativa, o {@code null} */
    public String getWeb() {
        return web;
    }

    /** @param web nueva web */
    public void setWeb(String web) {
        this.web = web;
    }

    /** @return la fecha de registro */
    public LocalDate getFechaRegistro() {
        return fechaRegistro;
    }

    /** @param fechaRegistro nueva fecha de registro */
    public void setFechaRegistro(LocalDate fechaRegistro) {
        this.fechaRegistro = fechaRegistro;
    }

    /**
     * Ofertas de la empresa. Es una colección LAZY: solo se puede recorrer
     * mientras la sesión que cargó la empresa está abierta.
     *
     * @return las ofertas de la empresa
     */
    public List<Oferta> getOfertas() {
        return ofertas;
    }

    /**
     * Contactos de la empresa. Colección LAZY, como {@link #getOfertas()}.
     *
     * @return los contactos de la empresa
     */
    public List<Contacto> getContactos() {
        return contactos;
    }

    /**
     * Devuelve el nombre. Así se muestra la empresa en los desplegables (ComboBox).
     *
     * @return el nombre de la empresa
     */
    @Override
    public String toString() {
        return nombre;
    }
}
