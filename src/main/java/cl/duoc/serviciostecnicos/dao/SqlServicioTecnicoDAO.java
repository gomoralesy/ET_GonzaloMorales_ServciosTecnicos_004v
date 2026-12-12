package cl.duoc.serviciostecnicos.dao;

import cl.duoc.serviciostecnicos.conexionsql.ConexionBD;
import cl.duoc.serviciostecnicos.exception.PersistenciaException;
import cl.duoc.serviciostecnicos.model.Diagnostico;
import cl.duoc.serviciostecnicos.model.Reparacion;
import cl.duoc.serviciostecnicos.model.ServicioTecnico;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class SqlServicioTecnicoDAO implements ServicioTecnicoDAO {

    @Override
    public List<ServicioTecnico> obtenerTodos() {
        String sql = "SELECT * FROM servicio_tecnico ORDER BY codigo";
        List<ServicioTecnico> lista = new ArrayList<>();

        try(Connection conexion =  ConexionBD.getConnection();
            PreparedStatement sentencia = conexion.prepareStatement(sql);
            ResultSet resultado = sentencia.executeQuery()) {

            while (resultado.next()) {
                lista.add(mapear(resultado));
            }
        } catch (SQLException e) {
            throw new PersistenciaException("No se cargaron los registros", e);
        }
        return lista;
    }

    private ServicioTecnico mapear(ResultSet resultado) throws SQLException {
        long id = resultado.getLong("id_servicio");
        String tipo = resultado.getString("tipo");
        String codigo = resultado.getString("codigo");
        String nombre = resultado.getString("nombre");
        BigDecimal precioFijo = resultado.getBigDecimal("precio_fijo");
        BigDecimal tarifaHora = resultado.getBigDecimal("tarifa_hora");

        if(tipo.equals("Diagnostico")) {
            return new Diagnostico(id,codigo,nombre,precioFijo);
        } else {
            return new Reparacion(id,codigo,nombre,tarifaHora);
        }
    }

    @Override
    public List<ServicioTecnico> buscar(String texto) {
        return List.of();
    }

    @Override
    public List<ServicioTecnico> buscar(String texto, String tipo) {
        return List.of();
    }

    @Override
    public void insertar(ServicioTecnico servicioTecnico) {

    }

    @Override
    public void actualizar(ServicioTecnico servicioTecnico) {

    }

    @Override
    public void eliminar(long id) {

    }
}
