package mx.axity.rentas.service;

import mx.axity.rentas.api.Requests.*;
import mx.axity.rentas.model.Models.*;
import mx.axity.rentas.repository.RentasRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.http.HttpStatus;
import java.math.BigDecimal;
import java.time.Clock;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

@Service
public class RentasService {
    private final RentasRepository repo;
    private final Clock clock;
    public RentasService(RentasRepository repo,Clock clock){this.repo=repo;this.clock=clock;}
    private ResponseStatusException conflicto(String mensaje){return new ResponseStatusException(HttpStatus.CONFLICT,mensaje);}
    private ResponseStatusException invalido(String mensaje){return new ResponseStatusException(HttpStatus.BAD_REQUEST,mensaje);}
    private Empleado empleado(String numero){
        return repo.empleado(numero).orElseThrow(()->new ResponseStatusException(HttpStatus.UNAUTHORIZED,"Empleado inválido"));
    }
    private void validarEstadoManual(EstadoVehiculo estado){
        if(estado==EstadoVehiculo.RENTADO) throw invalido("El estado RENTADO se asigna únicamente al crear una renta");
    }
    @Transactional public Vehiculo crearVehiculo(VehiculoInput x){validarEstadoManual(x.estado());return repo.crearVehiculo(x);}
    @Transactional public Vehiculo editarVehiculo(long id,VehiculoInput x){
        validarEstadoManual(x.estado());
        if(repo.bloquearVehiculo(id).estado()==EstadoVehiculo.RENTADO)throw conflicto("Devuelve el vehículo antes de editarlo");
        return repo.editarVehiculo(id,x);
    }
    @Transactional public void eliminarVehiculo(long id){
        if(repo.bloquearVehiculo(id).estado()==EstadoVehiculo.RENTADO)throw conflicto("No se puede eliminar un vehículo rentado");
        repo.eliminarVehiculo(id);
    }
    public static BigDecimal calcularTotal(BigDecimal tarifa,LocalDate inicio,LocalDate fin){
        if(fin.isBefore(inicio))throw new IllegalArgumentException("Fin anterior al inicio");
        return tarifa.multiply(BigDecimal.valueOf(ChronoUnit.DAYS.between(inicio,fin)+1));
    }
    @Transactional public Renta crearRenta(RentaInput x,String numero){
        LocalDate hoy=LocalDate.now(clock);
        if(!x.inicio().equals(hoy))throw invalido("La renta inicia hoy; esta versión no incluye reservaciones");
        if(x.fin().isBefore(x.inicio()))throw invalido("La fecha final no puede ser anterior a la inicial");
        if(ChronoUnit.DAYS.between(x.inicio(),x.fin())>364)throw invalido("La duración máxima es de 365 días");
        Empleado e=empleado(numero);
        repo.bloquearCliente(x.clienteId());
        Vehiculo v=repo.bloquearVehiculo(x.vehiculoId());
        if(v.estado()!=EstadoVehiculo.DISPONIBLE)throw conflicto("El vehículo no está disponible");
        Renta renta=repo.crearRenta(x,e.id(),v,calcularTotal(v.tarifa(),x.inicio(),x.fin()));
        repo.estadoVehiculo(v.id(),EstadoVehiculo.RENTADO,v.condicion());
        return renta;
    }
    @Transactional public Renta devolver(long id,DevolucionInput x,String numero){
        validarEstadoManual(x.estadoVehiculo());
        Empleado e=empleado(numero);
        Renta renta=repo.bloquearRenta(id);
        if(renta.estado()!=EstadoRenta.ACTIVA)throw conflicto("Esta renta ya fue devuelta");
        Vehiculo v=repo.bloquearVehiculo(renta.vehiculoId());
        if(v.estado()!=EstadoVehiculo.RENTADO)throw conflicto("Estado del vehículo inconsistente");
        Renta resultado=repo.cerrarRenta(id,LocalDate.now(clock),e.id(),x);
        repo.estadoVehiculo(v.id(),x.estadoVehiculo(),x.condicionFinal().trim());
        return resultado;
    }
}
