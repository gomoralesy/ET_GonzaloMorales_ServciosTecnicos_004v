package cl.duoc.serviciostecnicos.dao;

import cl.duoc.serviciostecnicos.conexionsql.ConexionBD;
import cl.duoc.serviciostecnicos.exception.PersistenciaException;
import cl.duoc.serviciostecnicos.model.Diagnostico;
import cl.duoc.serviciostecnicos.model.Reparacion;
import cl.duoc.serviciostecnicos.model.ServicioTecnico;

import java.math.BigDecimal;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class SqlServicioTecnicoDAO implements ServicioTecnicoDAO {

    private static final String SQL_TODOS = """
            SELECT * FROM servicio_tecnico ORDER BY codigo
            """;
    private static final String SQL_INSERTAR = """
            INSERT INTO servicio_tecnico (tipo,codigo,nombre,precio_fijo,tarifa_hora)
                VALUES (?,?,?,?,?)
            """;
    private static final String SQL_ACTUALIZAR = """
            UPDATE servicio_tecnico 
            SET tipo=?,codigo=?,nombre=?,precio_fijo=?,tarifa_hora=? 
            WHERE id_servicio=?
            """;
    private static final String SQL_ELIMINAR = """
            DELETE FROM servicio_tecnico
            WHERE id_servicio=?
            """;
    private static final String SQL_BUSCAR = """
            SELECT * FROM servicio_tecnico
            WHERE LOWER(codigo) LIKE ? OR LOWER(nombre) LIKE ?
            ORDER BY codigo
            """;
    private static final String SQL_BUSCAR_TIPO = """
            SELECT * FROM servicio_tecnico
            WHERE (LOWER(codigo) LIKE ? OR LOWER(nombre) LIKE ?)
            AND tipo=?
            ORDER BY codigo
            """;

    @Override
    public List<ServicioTecnico> obtenerTodos() {
        List<ServicioTecnico> lista = new ArrayList<>();

        try(Connection conexion = ConexionBD.getConnection();
            PreparedStatement sentencia = conexion.prepareStatement(SQL_TODOS);
            ResultSet resultado = sentencia.executeQuery()) {

            while (resultado.next()) {
                lista.add(mapear(resultado));
            }
        } catch (SQLException e) {
            throw new PersistenciaException("No se cargaron los registros", e);
        }
        return lista;
    }

    @Override
    public List<ServicioTecnico> buscar(String texto) {
        List<ServicioTecnico> lista = new ArrayList<>();
        String patron = "%" + texto.toLowerCase() + "%";

        try(Connection conexion = ConexionBD.getConnection();
            PreparedStatement sentencia = conexion.prepareStatement(SQL_BUSCAR)) {

            sentencia.setString(1, patron);
            sentencia.setString(2, patron);

            try(ResultSet resultado = sentencia.executeQuery()){
                while (resultado.next()) {
                    lista.add(mapear(resultado));
                }
            }
        } catch (SQLException e) {
            throw new PersistenciaException("No se cargaron los registros", e);
        }
        return lista;
    }

    @Override
    public List<ServicioTecnico> buscar(String texto, String tipo) {
        List<ServicioTecnico> lista = new ArrayList<>();
        String patron = "%" + texto.toLowerCase() + "%";

        try(Connection conexion = ConexionBD.getConnection();
            PreparedStatement sentencia = conexion.prepareStatement(SQL_BUSCAR_TIPO)) {

            sentencia.setString(1, patron);
            sentencia.setString(2, patron);
            sentencia.setString(3, tipo);

            try(ResultSet resultado = sentencia.executeQuery()){
                while (resultado.next()) {
                    lista.add(mapear(resultado));
                }
            }
        } catch (SQLException e) {
            throw new PersistenciaException("No se cargaron los registros", e);
        }
        return lista;
    }

    @Override
    public void insertar(ServicioTecnico servicio) {
        try(Connection conexion = ConexionBD.getConnection();
            PreparedStatement sentencia = conexion.prepareStatement(SQL_INSERTAR)) {
            completarDatos(sentencia, servicio);
            int filas = sentencia.executeUpdate();
            if (filas != 1) {
                throw new PersistenciaException("Error al insertar el registro");
            }
        } catch (SQLException e) {
            throw traducirError(e," No se pudo crear el servicio tecnico." );
        }
    }

    @Override
    public void actualizar(ServicioTecnico servicio) {
        try(Connection conexion = ConexionBD.getConnection();
            PreparedStatement sentencia = conexion.prepareStatement(SQL_ACTUALIZAR)) {

            completarDatos(sentencia, servicio);
            sentencia.setLong(6,servicio.getId());
            int filas = sentencia.executeUpdate();
            if (filas != 1) {
                throw new PersistenciaException("Error al actualizar el registro");
            }
        } catch (SQLException e) {
            throw traducirError(e," No se pudo actualizar el registro.");
        }
    }

    @Override
    public void eliminar(long id) {
        if (id <= 0) {
            throw new PersistenciaException("Error al eliminar el registro. ID invalido.");
        }

        try(Connection conexion = ConexionBD.getConnection();
            PreparedStatement sentencia = conexion.prepareStatement(SQL_ELIMINAR)) {

            sentencia.setLong(1, id);
            int filas = sentencia.executeUpdate();
            if (filas != 1) {
                throw new PersistenciaException("Error al eliminar el registro. "+id+" no existe.");
            }
        } catch (SQLException e) {
            throw new PersistenciaException("Error al eliminar el registro", e);
        }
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

    private void completarDatos(PreparedStatement sentencia, ServicioTecnico servicio) throws SQLException {
        sentencia.setString(2, servicio.getCodigo());
        sentencia.setString(3, servicio.getNombre());
        if(servicio instanceof Diagnostico diagnostico){
            sentencia.setString(1,"Diagnostico");
            sentencia.setBigDecimal(4,diagnostico.getPrecioFijo());
            sentencia.setNull(5, Types.NUMERIC);
        } else if (servicio instanceof Reparacion reparacion){
            sentencia.setString(1,"Reparacion");
            sentencia.setNull(4,Types.NUMERIC);
            sentencia.setBigDecimal(5,reparacion.getTarifaHora());
        }
    }

    private PersistenciaException traducirError(SQLException e, String mensajeGeneral) {
        String mensaje = switch (e.getErrorCode()) {
            case 1 -> "Ya existe un servicio con ese código.";
            case 12899 -> "Texto demasiado largo. No soportado.";
            case 1438 -> "Número demasiado largo. No soportado.";    // número demasiado grande
            default -> mensajeGeneral;
        };
        return new PersistenciaException(mensaje, e);
    }
}
