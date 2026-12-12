package cl.duoc.serviciostecnicos.dao;

import cl.duoc.serviciostecnicos.model.ServicioTecnico;
import java.util.List;

public interface ServicioTecnicoDAO {

    List<ServicioTecnico> obtenerTodos();
    List<ServicioTecnico> buscar(String texto);
    List<ServicioTecnico> buscar(String texto, String tipo);
    void insertar(ServicioTecnico servicioTecnico);
    void actualizar(ServicioTecnico servicioTecnico);
    void eliminar(long id);
}
