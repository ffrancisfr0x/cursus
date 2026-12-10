package com.cursus.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

import java.io.Serializable;
import java.time.LocalDate;

/**
 * Anotación con fecha asociada a una candidatura. Entidad mapeada a la tabla NOTA.
 * Sustituye al campo notas de tipo texto de las versiones anteriores.
 */
@Entity
@Table(name = "nota")
public class Nota implements Serializable {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    /** Candidatura a la que pertenece (clave ajena id_oferta). */
    @ManyToOne
    @JoinColumn(name = "id_oferta", nullable = false)
    private Oferta oferta;

    @Column(name = "contenido", nullable = false, length = 2000)
    private String contenido;

    @Column(name = "fecha", nullable = false)
    private LocalDate fecha;

    /**
     * Constructor vacío: lo necesita Hibernate y lo usan los formularios.
     */
    public Nota() {
    }

    /**
     * Crea una nota con su contenido y su fecha.
     *
     * @param contenido texto de la nota
     * @param fecha     fecha de la nota
     */
    public Nota(String contenido, LocalDate fecha) {
        this.contenido = contenido;
        this.fecha = fecha;
    }

    /** @return el identificador, o {@code null} si todavía no está guardada */
    public Integer getId() {
        return id;
    }

    /** @param id nuevo identificador */
    public void setId(Integer id) {
        this.id = id;
    }

    /** @return la candidatura a la que pertenece */
    public Oferta getOferta() {
        return oferta;
    }

    /** @param oferta candidatura a la que pertenece */
    public void setOferta(Oferta oferta) {
        this.oferta = oferta;
    }

    /** @return el texto de la nota */
    public String getContenido() {
        return contenido;
    }

    /** @param contenido texto de la nota */
    public void setContenido(String contenido) {
        this.contenido = contenido;
    }

    /** @return la fecha de la nota */
    public LocalDate getFecha() {
        return fecha;
    }

    /** @param fecha fecha de la nota */
    public void setFecha(LocalDate fecha) {
        this.fecha = fecha;
    }
}
