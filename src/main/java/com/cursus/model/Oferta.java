package com.cursus.model;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;

import java.io.Serializable;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * Candidatura a una oferta de empleo. Entidad mapeada a la tabla OFERTA.
 * <p>
 * Desde la v3.0 las notas ya no son un texto: son una colección de {@link Nota}.
 */
@Entity
@Table(name = "oferta")
public class Oferta implements Serializable {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    /** Empresa que ofrece el puesto (clave ajena id_empresa). */
    @ManyToOne
    @JoinColumn(name = "id_empresa", nullable = false)
    private Empresa empresa;

    @Column(name = "titulo", nullable = false, length = 150)
    private String titulo;

    @Column(name = "descripcion")
    private String descripcion;

    /**
     * Se guarda como texto en minúsculas («pendiente»…), igual que en la tabla.
     * getEstado y setEstado lo convierten al enum {@link Estado}.
     */
    @Column(name = "estado", nullable = false, length = 20)
    private String estado;

    @Column(name = "fechaPostulacion", nullable = false)
    private LocalDate fechaPostulacion;

    @Column(name = "enlace", length = 255)
    private String enlace;

    @Column(name = "salario")
    private Double salario;

    /** Entrevistas de la candidatura. Se guardan y se borran con ella (cascada). */
    @OneToMany(mappedBy = "oferta", cascade = CascadeType.ALL)
    private List<Entrevista> entrevistas = new ArrayList<>();

    /** Notas de la candidatura. Se guardan y se borran con ella. */
    @OneToMany(mappedBy = "oferta", cascade = CascadeType.ALL)
    private List<Nota> notas = new ArrayList<>();

    /**
     * Constructor vacío: lo necesita Hibernate y lo usan los formularios.
     */
    public Oferta() {
    }

    /**
     * Añade una nota a la candidatura y enlaza los dos lados de la relación.
     *
     * @param nota nota nueva
     */
    public void agregarNota(Nota nota) {
        nota.setOferta(this);
        notas.add(nota);
    }

    /** @return el identificador, o {@code null} si todavía no está guardada */
    public Integer getId() {
        return id;
    }

    /** @param id nuevo identificador */
    public void setId(Integer id) {
        this.id = id;
    }

    /** @return la empresa que ofrece el puesto */
    public Empresa getEmpresa() {
        return empresa;
    }

    /** @param empresa empresa que ofrece el puesto */
    public void setEmpresa(Empresa empresa) {
        this.empresa = empresa;
    }

    /** @return el puesto al que se opta */
    public String getTitulo() {
        return titulo;
    }

    /** @param titulo puesto al que se opta */
    public void setTitulo(String titulo) {
        this.titulo = titulo;
    }

    /** @return la descripción de la oferta, o {@code null} */
    public String getDescripcion() {
        return descripcion;
    }

    /** @param descripcion descripción de la oferta */
    public void setDescripcion(String descripcion) {
        this.descripcion = descripcion;
    }

    /** @return el estado del proceso de selección */
    public Estado getEstado() {
        return estado == null ? null : Estado.desdeTexto(estado);
    }

    /** @param estado nuevo estado */
    public void setEstado(Estado estado) {
        this.estado = estado == null ? null : estado.toString();
    }

    /** @return la fecha en la que se envió la candidatura */
    public LocalDate getFechaPostulacion() {
        return fechaPostulacion;
    }

    /** @param fechaPostulacion fecha en la que se envió la candidatura */
    public void setFechaPostulacion(LocalDate fechaPostulacion) {
        this.fechaPostulacion = fechaPostulacion;
    }

    /** @return el enlace a la oferta, o {@code null} */
    public String getEnlace() {
        return enlace;
    }

    /** @param enlace enlace a la oferta */
    public void setEnlace(String enlace) {
        this.enlace = enlace;
    }

    /** @return el salario ofrecido, o {@code null} si no se conoce */
    public Double getSalario() {
        return salario;
    }

    /** @param salario salario ofrecido, o {@code null} */
    public void setSalario(Double salario) {
        this.salario = salario;
    }

    /**
     * Entrevistas de la candidatura. Colección LAZY: la interfaz no la usa,
     * pide las entrevistas al servicio con {@code listarPorOferta}.
     *
     * @return las entrevistas
     */
    public List<Entrevista> getEntrevistas() {
        return entrevistas;
    }

    /**
     * Notas de la candidatura. Colección LAZY, como {@link #getEntrevistas()}.
     *
     * @return las notas
     */
    public List<Nota> getNotas() {
        return notas;
    }
}
