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
 * Contacto profesional de la red del usuario. Entidad mapeada a la tabla CONTACTO.
 */
@Entity
@Table(name = "contacto")
public class Contacto implements Serializable {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @Column(name = "nombre", nullable = false, length = 100)
    private String nombre;

    @Column(name = "email", length = 150)
    private String email;

    @Column(name = "telefono", length = 30)
    private String telefono;

    /** Empresa en la que trabaja ahora (clave ajena id_empresa). Puede no tener. */
    @ManyToOne
    @JoinColumn(name = "id_empresa")
    private Empresa empresaActual;

    @Column(name = "puesto", length = 100)
    private String puesto;

    @Column(name = "fechaContacto")
    private LocalDate fechaContacto;

    @Column(name = "notas")
    private String notas;

    /**
     * Constructor vacío: lo necesita Hibernate y lo usan los formularios.
     */
    public Contacto() {
    }

    /** @return el identificador, o {@code null} si todavía no está guardado */
    public Integer getId() {
        return id;
    }

    /** @param id nuevo identificador */
    public void setId(Integer id) {
        this.id = id;
    }

    /** @return el nombre completo */
    public String getNombre() {
        return nombre;
    }

    /** @param nombre nombre completo */
    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    /** @return el correo electrónico, o {@code null} */
    public String getEmail() {
        return email;
    }

    /** @param email correo electrónico */
    public void setEmail(String email) {
        this.email = email;
    }

    /** @return el teléfono, o {@code null} */
    public String getTelefono() {
        return telefono;
    }

    /** @param telefono teléfono */
    public void setTelefono(String telefono) {
        this.telefono = telefono;
    }

    /** @return la empresa en la que trabaja, o {@code null} */
    public Empresa getEmpresaActual() {
        return empresaActual;
    }

    /** @param empresaActual empresa en la que trabaja, o {@code null} */
    public void setEmpresaActual(Empresa empresaActual) {
        this.empresaActual = empresaActual;
    }

    /** @return el puesto que ocupa, o {@code null} */
    public String getPuesto() {
        return puesto;
    }

    /** @param puesto puesto que ocupa */
    public void setPuesto(String puesto) {
        this.puesto = puesto;
    }

    /** @return la fecha del último contacto, o {@code null} */
    public LocalDate getFechaContacto() {
        return fechaContacto;
    }

    /** @param fechaContacto fecha del último contacto */
    public void setFechaContacto(LocalDate fechaContacto) {
        this.fechaContacto = fechaContacto;
    }

    /** @return las notas personales, o {@code null} */
    public String getNotas() {
        return notas;
    }

    /** @param notas notas personales (cómo se conoció, relevancia…) */
    public void setNotas(String notas) {
        this.notas = notas;
    }
}
