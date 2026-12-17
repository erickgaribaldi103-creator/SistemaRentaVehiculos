package mx.axity.rentas.service;

import mx.axity.rentas.api.Requests.*;
import mx.axity.rentas.model.Models.*;
import mx.axity.rentas.repository.RentasRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.web.server.ResponseStatusException;
import java.time.*;
import java.math.BigDecimal;
import java.util.Optional;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

class RentasServiceTest {
    private RentasRepository repo;
    private RentasService servicio;
    private final LocalDate hoy=LocalDate.of(2026,12,17);
    private final RentaInput solicitud=new RentaInput(1,2,hoy,hoy.plusDays(2));
    private Vehiculo v(EstadoVehiculo estado){return new Vehiculo(2,"DEMO","Toyota","Yaris",2024,1,"Económico",new BigDecimal("650.00"),estado,"Sin daños");}
    private Renta renta(EstadoRenta estado){return new Renta(3,1,"Cliente Demo",2,"DEMO",1,"Empleado",hoy,hoy.plusDays(2),new BigDecimal("650"),new BigDecimal("1950"),estado,"Sin daños",null,null,null);}
    @BeforeEach void iniciar(){
        repo=mock(RentasRepository.class);
        servicio=new RentasService(repo,Clock.fixed(Instant.parse("2026-12-17T18:00:00Z"),ZoneId.of("America/Mexico_City")));
        when(repo.empleado("EMP001")).thenReturn(Optional.of(new Empleado(1,"EMP001","Empleado",hoy.minusYears(30),"5550100100","hash","EMPLOYEE")));
    }
    @Test void calculaDiasInclusivos(){assertEquals(new BigDecimal("1950.00"),RentasService.calcularTotal(new BigDecimal("650.00"),hoy,hoy.plusDays(2)));}
    @Test void rentaDisponible(){
        when(repo.bloquearVehiculo(2)).thenReturn(v(EstadoVehiculo.DISPONIBLE));
        Renta creada=renta(EstadoRenta.ACTIVA);
        when(repo.crearRenta(eq(solicitud),eq(1L),any(),any())).thenReturn(creada);
        assertEquals(creada,servicio.crearRenta(solicitud,"EMP001"));
        verify(repo).estadoVehiculo(2,EstadoVehiculo.RENTADO,"Sin daños");
    }
    @Test void rechazaMantenimiento(){
        when(repo.bloquearVehiculo(2)).thenReturn(v(EstadoVehiculo.MANTENIMIENTO));
        assertEquals(409,assertThrows(ResponseStatusException.class,()->servicio.crearRenta(solicitud,"EMP001")).getStatusCode().value());
        verify(repo,never()).crearRenta(any(),anyLong(),any(),any());
    }
    @Test void rechazaFechaInvalida(){
        assertEquals(400,assertThrows(ResponseStatusException.class,
            ()->servicio.crearRenta(new RentaInput(1,2,hoy,hoy.minusDays(1)),"EMP001")).getStatusCode().value());
    }
    @Test void devolverConFalla(){
        when(repo.bloquearRenta(3)).thenReturn(renta(EstadoRenta.ACTIVA));
        when(repo.bloquearVehiculo(2)).thenReturn(v(EstadoVehiculo.RENTADO));
        var x=new DevolucionInput(EstadoVehiculo.MANTENIMIENTO,"Revisión de frenos");
        when(repo.cerrarRenta(3,hoy,1,x)).thenReturn(renta(EstadoRenta.DEVUELTA));
        assertEquals(EstadoRenta.DEVUELTA,servicio.devolver(3,x,"EMP001").estado());
        verify(repo).estadoVehiculo(2,EstadoVehiculo.MANTENIMIENTO,"Revisión de frenos");
    }
    @Test void rechazaDobleDevolucion(){
        when(repo.bloquearRenta(3)).thenReturn(renta(EstadoRenta.DEVUELTA));
        assertEquals(409,assertThrows(ResponseStatusException.class,
            ()->servicio.devolver(3,new DevolucionInput(EstadoVehiculo.DISPONIBLE,"Correcto"),"EMP001")).getStatusCode().value());
    }
}
