import { TestBed } from '@angular/core/testing';
import { signal } from '@angular/core';
import { describe,it,expect,vi,beforeEach } from 'vitest';
import { App } from './app';
import { ApiService } from './api.service';
import { Perfil,Reporte,Cliente,Vehiculo,Categoria,Renta } from './models';

describe('Navegación de la aplicación (API simulada)',()=>{
  const perfil={numero:'EMP001',nombre:'Empleado Demo',rol:'EMPLOYEE'};
  const reporte:Reporte={rentasRealizadas:0,rentasActivas:0,rentasDevueltas:0,vehiculosDisponibles:1,vehiculosRentados:0,vehiculosMantenimiento:0,importeContratado:0,importeDevuelto:0};
  const vehiculo:Vehiculo={id:1,placa:'DEMO-101',marca:'Toyota',modelo:'Yaris',anio:2024,categoriaId:1,categoria:'Económico',tarifa:650,estado:'DISPONIBLE',condicion:'Sin daños'};
  const cliente:Cliente={id:1,nombre:'Cliente Demo',direccion:'Dirección ficticia',fechaNacimiento:'1998-01-01',telefono:'5550100100'};
  let api:any;
  beforeEach(async()=>{
    api={token:signal(''),perfil:signal<Perfil|null>(null),clientes:vi.fn(async()=>[cliente]),vehiculos:vi.fn(async()=>[vehiculo]),categorias:vi.fn(async():Promise<Categoria[]>=>[{id:1,nombre:'Económico'}]),rentas:vi.fn(async():Promise<Renta[]>=>[]),reportes:vi.fn(async()=>reporte),login:vi.fn(async()=>{api.perfil.set(perfil);api.token.set('prueba');}),salir:vi.fn(()=>{api.perfil.set(null);api.token.set('');})};
    await TestBed.configureTestingModule({imports:[App],providers:[{provide:ApiService,useValue:api}]}).compileComponents();
  });
  it('muestra login y resumen al autenticarse',async()=>{
    const fixture=TestBed.createComponent(App);fixture.detectChanges();
    expect(fixture.nativeElement.textContent).toContain('Iniciar sesión');
    fixture.componentInstance.password='demo';await fixture.componentInstance.ingresar();
    fixture.detectChanges();await fixture.whenStable();
    expect(fixture.nativeElement.textContent).toContain('Vehículos disponibles');
    expect(api.login).toHaveBeenCalledWith('EMP001','demo');
  });
  it('muestra solo vehículos disponibles en la renta y calcula total de un día',async()=>{
    const fixture=TestBed.createComponent(App);fixture.detectChanges();
    await fixture.componentInstance.ingresar();fixture.componentInstance.ir('rentas');fixture.componentInstance.abrirRenta();fixture.detectChanges();await fixture.whenStable();
    expect(fixture.componentInstance.vehiculoSeleccionado()?.placa).toBe('DEMO-101');
    expect(fixture.componentInstance.total()).toBe(650);
    expect(fixture.nativeElement.textContent).toContain('Condición inicial');
  });
});
