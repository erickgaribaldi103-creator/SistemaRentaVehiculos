package mx.axity.rentas.api;

import jakarta.validation.constraints.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import mx.axity.rentas.model.Models.EstadoVehiculo;

public final class Requests {
    private Requests() {}
    public record Login(@NotBlank @Size(max=30) String numero, @NotBlank @Size(max=128) String password) {}
    public record LoginResponse(String token, String tokenType, long expiresIn, String numero, String nombre, String rol) {}
    public record ClienteInput(@NotBlank @Size(max=150) String nombre,
                               @NotBlank @Size(max=250) String direccion,
                               @NotNull @Past LocalDate fechaNacimiento,
                               @NotBlank @Pattern(regexp="[+0-9 ()-]{7,30}") String telefono) {}
    public record VehiculoInput(@NotBlank @Size(max=20) String placa,
                                @NotBlank @Size(max=70) String marca,
                                @NotBlank @Size(max=70) String modelo,
                                @Min(1900) @Max(2100) int anio,
                                @Positive long categoriaId,
                                @NotNull @DecimalMin("0.01") @Digits(integer=10,fraction=2) BigDecimal tarifa,
                                @NotNull EstadoVehiculo estado,
                                @NotBlank @Size(max=300) String condicion) {}
    public record RentaInput(@Positive long clienteId, @Positive long vehiculoId,
                             @NotNull LocalDate inicio, @NotNull LocalDate fin) {}
    public record DevolucionInput(@NotNull EstadoVehiculo estadoVehiculo,
                                  @NotBlank @Size(max=300) String condicionFinal) {}
}
