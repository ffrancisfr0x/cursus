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
import java.util.List;

/**
 * Entrevista de una candidatura. Entidad mapeada a la tabla ENTREVISTA.
 */
@Entity
@Table(name = "entrevista")
public class Entrevista implements Serializable {

    /** Tipos de entrevista permitidos. */
    public static final List<String> TIPOS = List.of("telefónica", "técnica", "presencial", "online");

    /** Resultados de entrevista permitidos. */
    public static final List<String> RESULTADOS = List.of("pendiente", "positivo", "negativo");

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    /** Candidatura a la que pertenece (clave ajena id_oferta). */
    @ManyToOne
    @JoinColumn(name = "id_oferta", nullable = false)
    private Oferta oferta;

    @Column(name = "fecha", nullable = false)
    private LocalDate fecha;

    @Column(name = "tipo", nullable = false, length = 20)
    private String tipo;

    @Column(name = "notas")
    private String notas;

    @Column(name = "resultado", nullable = false, length = 20)
    private String resultado;

    /**
     * Constructor vacío: lo necesita Hibernate y lo usan los formularios.
     */
    public Entrevista() {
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

    /** @return la fecha de la entrevista */
    public LocalDate getFecha() {
        return fecha;
    }

    /** @param fecha fecha de la entrevista */
    public void setFecha(LocalDate fecha) {
        this.fecha = fecha;
    }

    /** @return el tipo: telefónica, técnica, presencial u online */
    public String getTipo() {
        return tipo;
    }

    /** @param tipo tipo de entrevista */
    public void setTipo(String tipo) {
        this.tipo = tipo;
    }

    /** @return las notas, o {@code null} */
    public String getNotas() {
        return notas;
    }

    /** @param notas notas sobre la entrevista */
    public void setNotas(String notas) {
        this.notas = notas;
    }

    /** @return el resultado: pendiente, positivo o negativo */
    public String getResultado() {
        return resultado;
    }

    /** @param resultado resultado de la entrevista */
    public void setResultado(String resultado) {
        this.resultado = resultado;
    }
}
