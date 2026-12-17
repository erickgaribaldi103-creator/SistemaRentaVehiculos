package mx.axity.rentas.model;

import java.math.BigDecimal;
import java.time.LocalDate;

public final class Models {
    private Models() {}
    public enum EstadoVehiculo { DISPONIBLE, RENTADO, MANTENIMIENTO }
    public enum EstadoRenta { ACTIVA, DEVUELTA }
    public record Categoria(long id, String nombre) {}
    public record Cliente(long id, String nombre, String direccion, LocalDate fechaNacimiento, String telefono) {}
    public record Vehiculo(long id, String placa, String marca, String modelo, int anio,
                           long categoriaId, String categoria, BigDecimal tarifa, EstadoVehiculo estado, String condicion) {}
    public record Empleado(long id, String numero, String nombre, LocalDate fechaNacimiento, String telefono,
                          String passwordHash, String rol) {}
    public record Perfil(String numero, String nombre, String rol) {}
    public record Renta(long id, long clienteId, String cliente, long vehiculoId, String vehiculo,
                        long empleadoId, String empleado, LocalDate inicio, LocalDate fin,
                        BigDecimal tarifa, BigDecimal total, EstadoRenta estado, String condicionInicial,
                        LocalDate fechaDevolucion, String condicionFinal, EstadoVehiculo estadoDevolucion) {}
    public record Reporte(long rentasRealizadas, long rentasActivas, long rentasDevueltas,
                          long vehiculosDisponibles, long vehiculosRentados, long vehiculosMantenimiento,
                          BigDecimal importeContratado, BigDecimal importeDevuelto) {}
}
