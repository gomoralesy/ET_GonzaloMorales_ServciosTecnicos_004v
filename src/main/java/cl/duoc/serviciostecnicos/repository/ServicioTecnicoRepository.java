package cl.duoc.serviciostecnicos.repository;

import cl.duoc.serviciostecnicos.dao.ServicioTecnicoDAO;
import cl.duoc.serviciostecnicos.exception.ValidacionException;
import cl.duoc.serviciostecnicos.model.Diagnostico;
import cl.duoc.serviciostecnicos.model.Reparacion;
import cl.duoc.serviciostecnicos.model.ServicioTecnico;

import java.util.List;

public class ServicioTecnicoRepository {

    private final ServicioTecnicoDAO dao;

        public ServicioTecnicoRepository(ServicioTecnicoDAO dao) {
        this.dao = dao;
    }

    public List<ServicioTecnico> obtenerTodos() {
            return dao.obtenerTodos();
    }
    public List<ServicioTecnico> buscar(String texto) {
            return dao.buscar(texto);
    }
    public List<ServicioTecnico> buscar(String texto, String tipo) {
            return dao.buscar(texto, tipo);
    }
    public void insertar(ServicioTecnico servicio) {
            validar(servicio);
            dao.insertar(servicio); }
    public void actualizar(ServicioTecnico servicio) {
            validar(servicio);
            dao.actualizar(servicio);
    }
    public void eliminar(long id) {
            dao.eliminar(id);
    }
    private void validar(ServicioTecnico servicio) {
        if(servicio.getCodigo() == null || servicio.getCodigo().isBlank()) {
            throw new ValidacionException("Código ingresado no es válido.");
        }

        if(servicio.getNombre() == null || servicio.getNombre().isBlank()) {
            throw new ValidacionException("Nombre ingresado no es válido.");
        }

        if(servicio instanceof Diagnostico diagnostico) {
            if((diagnostico.getPrecioFijo() == null) || (diagnostico.getPrecioFijo().signum()<=0)) {
                throw new ValidacionException("El precio fijo ingresado no es válido.");
            }
        } else if(servicio instanceof Reparacion reparacion) {
            if((reparacion.getTarifaHora() == null) || (reparacion.getTarifaHora().signum() <= 0)) {
                throw new ValidacionException("El tarifa horaria ingresada no es válida.");
            }
        } else {
            throw new ValidacionException("Tipo de servicio inválido.");
        }
    }
}
