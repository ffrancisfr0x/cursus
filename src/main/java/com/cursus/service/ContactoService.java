package com.cursus.service;

import com.cursus.dao.ContactoDAO;
import com.cursus.model.Contacto;

import java.time.LocalDate;
import java.util.List;

/**
 * Lógica de los contactos profesionales (HU-16).
 */
public class ContactoService {

    private final ContactoDAO contactoDAO;

    /**
     * Crea el servicio.
     *
     * @param contactoDAO acceso a los contactos
     */
    public ContactoService(ContactoDAO contactoDAO) {
        this.contactoDAO = contactoDAO;
    }

    /**
     * Devuelve todos los contactos con su empresa.
     *
     * @return lista de contactos ordenada por nombre
     */
    public List<Contacto> listar() {
        return contactoDAO.listar();
    }

    /**
     * Devuelve los contactos que trabajan en una empresa. Así se vinculan con sus candidaturas.
     *
     * @param idEmpresa identificador de la empresa
     * @return lista de contactos de esa empresa
     */
    public List<Contacto> listarPorEmpresa(int idEmpresa) {
        return contactoDAO.listarPorEmpresa(idEmpresa);
    }

    /**
     * Guarda un contacto: si no tiene ID lo crea y, si no, lo actualiza.
     *
     * @param contacto contacto con los datos del formulario
     * @throws IllegalArgumentException si algún dato no es válido
     */
    public void guardar(Contacto contacto) {
        validar(contacto);
        if (contacto.getId() == null) {
            contactoDAO.insertar(contacto);
        } else if (!contactoDAO.actualizar(contacto)) {
            throw new IllegalArgumentException("No existe ningún contacto con el ID " + contacto.getId() + ".");
        }
    }

    /**
     * Borra un contacto.
     *
     * @param id identificador
     * @throws IllegalArgumentException si no existe
     */
    public void borrar(int id) {
        if (!contactoDAO.borrar(id)) {
            throw new IllegalArgumentException("No existe ningún contacto con el ID " + id + ".");
        }
    }

    /**
     * Comprueba los datos de un contacto y limpia los textos.
     *
     * @param contacto contacto del formulario
     * @throws IllegalArgumentException si algún dato no es válido
     */
    private void validar(Contacto contacto) {
        contacto.setNombre(Validacion.limpiar(contacto.getNombre()));
        contacto.setEmail(Validacion.limpiar(contacto.getEmail()));
        contacto.setTelefono(Validacion.limpiar(contacto.getTelefono()));
        contacto.setPuesto(Validacion.limpiar(contacto.getPuesto()));
        contacto.setNotas(Validacion.limpiar(contacto.getNotas()));
        Validacion.obligatorio(contacto.getNombre(), "nombre", 100);
        Validacion.email(contacto.getEmail(), "correo");
        if (contacto.getTelefono() != null && !contacto.getTelefono().matches("[+0-9 ()-]{6,30}")) {
            throw new IllegalArgumentException("El teléfono solo puede tener números, espacios y los signos + ( ) -.");
        }
        Validacion.longitud(contacto.getPuesto(), "puesto", 100);
        if (contacto.getFechaContacto() != null && contacto.getFechaContacto().isAfter(LocalDate.now())) {
            throw new IllegalArgumentException("La fecha del último contacto no puede ser futura.");
        }
    }
}
