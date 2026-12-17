package mx.axity.rentas.api;

import jakarta.validation.Valid;
import mx.axity.rentas.api.Requests.*;
import mx.axity.rentas.model.Models.*;
import mx.axity.rentas.repository.RentasRepository;
import mx.axity.rentas.service.RentasService;
import mx.axity.rentas.security.AuthService;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api")
public class ApiController {
    private final RentasRepository repo;
    private final RentasService servicio;
    private final AuthService auth;
    public ApiController(RentasRepository repo,RentasService servicio,AuthService auth){this.repo=repo;this.servicio=servicio;this.auth=auth;}
    @PostMapping("/auth/login") public LoginResponse login(@Valid @RequestBody Login x){return auth.login(x);}
    @GetMapping("/auth/me") public Perfil perfil(@AuthenticationPrincipal Jwt jwt){return auth.perfil(jwt.getSubject());}
    @GetMapping("/clientes") public List<Cliente> clientes(){return repo.clientes();}
    @PostMapping("/clientes") @ResponseStatus(HttpStatus.CREATED)
    public Cliente crearCliente(@Valid @RequestBody ClienteInput x){return repo.crearCliente(x);}
    @PutMapping("/clientes/{id}") public Cliente editarCliente(@PathVariable long id,@Valid @RequestBody ClienteInput x){return repo.editarCliente(id,x);}
    @DeleteMapping("/clientes/{id}") @ResponseStatus(HttpStatus.NO_CONTENT)
    public void eliminarCliente(@PathVariable long id){repo.eliminarCliente(id);}
    @GetMapping("/categorias") public List<Categoria> categorias(){return repo.categorias();}
    @GetMapping("/vehiculos") public List<Vehiculo> vehiculos(){return repo.vehiculos();}
    @PostMapping("/vehiculos") @ResponseStatus(HttpStatus.CREATED)
    public Vehiculo crearVehiculo(@Valid @RequestBody VehiculoInput x){return servicio.crearVehiculo(x);}
    @PutMapping("/vehiculos/{id}") public Vehiculo editarVehiculo(@PathVariable long id,@Valid @RequestBody VehiculoInput x){return servicio.editarVehiculo(id,x);}
    @DeleteMapping("/vehiculos/{id}") @ResponseStatus(HttpStatus.NO_CONTENT)
    public void eliminarVehiculo(@PathVariable long id){servicio.eliminarVehiculo(id);}
    @GetMapping("/rentas") public List<Renta> rentas(@RequestParam(required=false) EstadoRenta estado){return repo.rentas(estado);}
    @PostMapping("/rentas") @ResponseStatus(HttpStatus.CREATED)
    public Renta rentar(@Valid @RequestBody RentaInput x,@AuthenticationPrincipal Jwt jwt){return servicio.crearRenta(x,jwt.getSubject());}
    @PostMapping("/rentas/{id}/devolucion") public Renta devolver(@PathVariable long id,@Valid @RequestBody DevolucionInput x,@AuthenticationPrincipal Jwt jwt){
        return servicio.devolver(id,x,jwt.getSubject());
    }
    @GetMapping("/reportes") public Reporte reporte(){return repo.reporte();}
}
