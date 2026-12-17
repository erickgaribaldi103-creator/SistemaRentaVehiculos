package mx.axity.rentas.repository;

import mx.axity.rentas.model.Models.*;
import mx.axity.rentas.api.Requests.*;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.http.HttpStatus;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Repository
public class RentasRepository {
    private final JdbcTemplate jdbc;
    public RentasRepository(JdbcTemplate jdbc) { this.jdbc=jdbc; }

    private static final String VEHICULOS = """
        SELECT v.*,c.nombre categoria FROM vehiculo v JOIN categoria c ON c.id=v.categoria_id
        """;
    private static final String RENTAS = """
        SELECT r.*,c.nombre cliente,v.placa || ' - ' || v.marca || ' ' || v.modelo vehiculo,e.nombre empleado
        FROM renta r JOIN cliente c ON c.id=r.cliente_id
        JOIN vehiculo v ON v.id=r.vehiculo_id JOIN empleado e ON e.id=r.empleado_id
        """;
    private static final RowMapper<Cliente> CLIENTE=(rs,n)->new Cliente(rs.getLong("id"),rs.getString("nombre"),
        rs.getString("direccion"),rs.getObject("fecha_nacimiento",LocalDate.class),rs.getString("telefono"));
    private static final RowMapper<Vehiculo> VEHICULO=(rs,n)->new Vehiculo(rs.getLong("id"),rs.getString("placa"),
        rs.getString("marca"),rs.getString("modelo"),rs.getInt("anio"),rs.getLong("categoria_id"),rs.getString("categoria"),
        rs.getBigDecimal("tarifa"),EstadoVehiculo.valueOf(rs.getString("estado")),rs.getString("condicion"));
    private static final RowMapper<Empleado> EMPLEADO=(rs,n)->new Empleado(rs.getLong("id"),rs.getString("numero"),
        rs.getString("nombre"),rs.getObject("fecha_nacimiento",LocalDate.class),rs.getString("telefono"),
        rs.getString("password_hash"),rs.getString("rol"));
    private static final RowMapper<Renta> RENTA=(rs,n)->new Renta(rs.getLong("id"),rs.getLong("cliente_id"),
        rs.getString("cliente"),rs.getLong("vehiculo_id"),rs.getString("vehiculo"),rs.getLong("empleado_id"),
        rs.getString("empleado"),rs.getObject("inicio",LocalDate.class),rs.getObject("fin",LocalDate.class),
        rs.getBigDecimal("tarifa"),rs.getBigDecimal("total"),EstadoRenta.valueOf(rs.getString("estado")),
        rs.getString("condicion_inicial"),rs.getObject("fecha_devolucion",LocalDate.class),rs.getString("condicion_final"),
        rs.getString("estado_devolucion")==null?null:EstadoVehiculo.valueOf(rs.getString("estado_devolucion")));

    private <T> T requerido(List<T> resultado,String mensaje) {
        if(resultado.isEmpty()) throw new ResponseStatusException(HttpStatus.NOT_FOUND,mensaje);
        return resultado.getFirst();
    }
    public Optional<Empleado> empleado(String numero) {
        return jdbc.query("SELECT * FROM empleado WHERE numero=?",EMPLEADO,numero).stream().findFirst();
    }
    public List<Categoria> categorias() {
        return jdbc.query("SELECT id,nombre FROM categoria ORDER BY nombre",(rs,n)->new Categoria(rs.getLong("id"),rs.getString("nombre")));
    }
    public List<Cliente> clientes() {return jdbc.query("SELECT * FROM cliente ORDER BY id",CLIENTE);}
    public Cliente cliente(long id) {return requerido(jdbc.query("SELECT * FROM cliente WHERE id=?",CLIENTE,id),"Cliente no encontrado");}
    public Cliente bloquearCliente(long id) {return requerido(jdbc.query("SELECT * FROM cliente WHERE id=? FOR UPDATE",CLIENTE,id),"Cliente no encontrado");}
    public Cliente crearCliente(ClienteInput x) {
        return jdbc.queryForObject("INSERT INTO cliente(nombre,direccion,fecha_nacimiento,telefono) VALUES(?,?,?,?) RETURNING *",
            CLIENTE,x.nombre().trim(),x.direccion().trim(),x.fechaNacimiento(),x.telefono().trim());
    }
    public Cliente editarCliente(long id,ClienteInput x) {
        return requerido(jdbc.query("UPDATE cliente SET nombre=?,direccion=?,fecha_nacimiento=?,telefono=? WHERE id=? RETURNING *",
            CLIENTE,x.nombre().trim(),x.direccion().trim(),x.fechaNacimiento(),x.telefono().trim(),id),"Cliente no encontrado");
    }
    public void eliminarCliente(long id) {
        if(jdbc.update("DELETE FROM cliente WHERE id=?",id)==0) throw new ResponseStatusException(HttpStatus.NOT_FOUND,"Cliente no encontrado");
    }
    public List<Vehiculo> vehiculos() {return jdbc.query(VEHICULOS+" ORDER BY v.id",VEHICULO);}
    public Vehiculo vehiculo(long id) {return requerido(jdbc.query(VEHICULOS+" WHERE v.id=?",VEHICULO,id),"Vehículo no encontrado");}
    public Vehiculo bloquearVehiculo(long id) {
        return requerido(jdbc.query(VEHICULOS+" WHERE v.id=? FOR UPDATE OF v",VEHICULO,id),"Vehículo no encontrado");
    }
    public Vehiculo crearVehiculo(VehiculoInput x) {
        Long id=jdbc.queryForObject("""
            INSERT INTO vehiculo(placa,marca,modelo,anio,categoria_id,tarifa,estado,condicion) VALUES(?,?,?,?,?,?,?,?) RETURNING id
            """,Long.class,x.placa().trim().toUpperCase(java.util.Locale.ROOT),x.marca().trim(),x.modelo().trim(),x.anio(),x.categoriaId(),x.tarifa(),x.estado().name(),x.condicion().trim());
        return vehiculo(id);
    }
    public Vehiculo editarVehiculo(long id,VehiculoInput x) {
        jdbc.update("""
            UPDATE vehiculo SET placa=?,marca=?,modelo=?,anio=?,categoria_id=?,tarifa=?,estado=?,condicion=? WHERE id=?
            """,x.placa().trim().toUpperCase(java.util.Locale.ROOT),x.marca().trim(),x.modelo().trim(),x.anio(),x.categoriaId(),x.tarifa(),x.estado().name(),x.condicion().trim(),id);
        return vehiculo(id);
    }
    public void eliminarVehiculo(long id) {
        if(jdbc.update("DELETE FROM vehiculo WHERE id=?",id)==0) throw new ResponseStatusException(HttpStatus.NOT_FOUND,"Vehículo no encontrado");
    }
    public List<Renta> rentas(EstadoRenta estado) {
        return estado==null?jdbc.query(RENTAS+" ORDER BY r.id DESC",RENTA):jdbc.query(RENTAS+" WHERE r.estado=? ORDER BY r.id DESC",RENTA,estado.name());
    }
    public Renta renta(long id) {return requerido(jdbc.query(RENTAS+" WHERE r.id=?",RENTA,id),"Renta no encontrada");}
    public Renta bloquearRenta(long id) {return requerido(jdbc.query(RENTAS+" WHERE r.id=? FOR UPDATE OF r",RENTA,id),"Renta no encontrada");}
    public Renta crearRenta(RentaInput x,long empleadoId,Vehiculo v,BigDecimal total) {
        Long id=jdbc.queryForObject("""
            INSERT INTO renta(cliente_id,vehiculo_id,empleado_id,inicio,fin,tarifa,total,estado,condicion_inicial)
            VALUES(?,?,?,?,?,?,?,'ACTIVA',?) RETURNING id
            """,Long.class,x.clienteId(),x.vehiculoId(),empleadoId,x.inicio(),x.fin(),v.tarifa(),total,v.condicion());
        return renta(id);
    }
    public void estadoVehiculo(long id,EstadoVehiculo estado,String condicion) {
        jdbc.update("UPDATE vehiculo SET estado=?,condicion=? WHERE id=?",estado.name(),condicion,id);
    }
    public Renta cerrarRenta(long id,LocalDate fecha,long empleadoId,DevolucionInput x) {
        jdbc.update("""
            UPDATE renta SET estado='DEVUELTA',fecha_devolucion=?,condicion_final=?,estado_devolucion=?,empleado_devolucion_id=? WHERE id=?
            """,fecha,x.condicionFinal().trim(),x.estadoVehiculo().name(),empleadoId,id);
        return renta(id);
    }
    public Reporte reporte() {
        return jdbc.queryForObject("""
            SELECT (SELECT count(*) FROM renta) rentas_total,
            (SELECT count(*) FROM renta WHERE estado='ACTIVA') rentas_activas,
            (SELECT count(*) FROM renta WHERE estado='DEVUELTA') rentas_devueltas,
            (SELECT count(*) FROM vehiculo WHERE estado='DISPONIBLE') disponibles,
            (SELECT count(*) FROM vehiculo WHERE estado='RENTADO') rentados,
            (SELECT count(*) FROM vehiculo WHERE estado='MANTENIMIENTO') mantenimiento,
            (SELECT coalesce(sum(total),0) FROM renta) contratado,
            (SELECT coalesce(sum(total),0) FROM renta WHERE estado='DEVUELTA') devuelto
            """,(rs,n)->new Reporte(rs.getLong("rentas_total"),rs.getLong("rentas_activas"),rs.getLong("rentas_devueltas"),
                rs.getLong("disponibles"),rs.getLong("rentados"),rs.getLong("mantenimiento"),rs.getBigDecimal("contratado"),rs.getBigDecimal("devuelto")));
    }
}
