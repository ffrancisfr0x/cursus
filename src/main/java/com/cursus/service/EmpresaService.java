package com.cursus.service;

import com.cursus.dao.EmpresaDAO;
import com.cursus.model.Empresa;

import java.time.LocalDate;
import java.util.List;

/**
 * Lógica de las empresas: listar, guardar (alta o edición) y borrar.
 */
public class EmpresaService {

    private final EmpresaDAO empresaDAO;

    /**
     * Crea el servicio.
     *
     * @param empresaDAO acceso a las empresas
     */
    public EmpresaService(EmpresaDAO empresaDAO) {
        this.empresaDAO = empresaDAO;
    }

    /**
     * Devuelve todas las empresas ordenadas por nombre.
     *
     * @return lista de empresas
     */
    public List<Empresa> listar() {
        return empresaDAO.listar();
    }

    /**
     * Guarda una empresa: si no tiene ID la crea y, si no, la actualiza.
     *
     * @param empresa empresa con los datos del formulario
     * @throws IllegalArgumentException si algún dato no es válido o ya existe otra empresa con ese nombre
     */
    public void guardar(Empresa empresa) {
        empresa.setNombre(Validacion.limpiar(empresa.getNombre()));
        empresa.setSector(Validacion.limpiar(empresa.getSector()));
        empresa.setWeb(Validacion.limpiar(empresa.getWeb()));
        Validacion.obligatorio(empresa.getNombre(), "nombre", 100);
        Validacion.longitud(empresa.getSector(), "sector", 60);
        Validacion.url(empresa.getWeb(), "web");

        Empresa otra = empresaDAO.buscarPorNombre(empresa.getNombre());
        if (otra != null && !otra.getId().equals(empresa.getId())) {
            throw new IllegalArgumentException("Ya existe una empresa llamada " + otra.getNombre() + ".");
        }
        if (empresa.getId() == null) {
            if (empresa.getFechaRegistro() == null) {
                empresa.setFechaRegistro(LocalDate.now());
            }
            empresaDAO.insertar(empresa);
        } else if (!empresaDAO.actualizar(empresa)) {
            throw new IllegalArgumentException("No existe ninguna empresa con el ID " + empresa.getId() + ".");
        }
    }

    /**
     * Borra una empresa. Por la cascada se borran sus candidaturas con sus entrevistas y notas;
     * sus contactos se quedan sin empresa. Todo en una transacción: o se hace todo o nada.
     *
     * @param id identificador de la empresa
     * @return número de candidaturas que se han borrado con ella
     * @throws IllegalArgumentException si no existe la empresa
     */
    public int borrar(int id) {
        int ofertas = empresaDAO.borrar(id);
        if (ofertas < 0) {
            throw new IllegalArgumentException("No existe ninguna empresa con el ID " + id + ".");
        }
        return ofertas;
    }
}
