import { Component, computed, inject, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { CurrencyPipe } from '@angular/common';
import { HttpErrorResponse } from '@angular/common/http';
import { ApiService, mensajeError } from './api.service';
import { Categoria, Cliente, ClienteInput, DevolucionInput, diasRenta, hoyMexico, Renta, RentaInput, Reporte, Vehiculo, VehiculoInput } from './models';

type Pagina='resumen'|'clientes'|'vehiculos'|'rentas'|'reportes';
const nuevoCliente=():ClienteInput=>({nombre:'',direccion:'',fechaNacimiento:'',telefono:''});
const nuevoVehiculo=():VehiculoInput=>({placa:'',marca:'',modelo:'',anio:2026,categoriaId:0,tarifa:0,estado:'DISPONIBLE',condicion:''});
const nuevaRenta=():RentaInput=>({clienteId:0,vehiculoId:0,inicio:hoyMexico(),fin:hoyMexico()});

@Component({selector:'app-root',standalone:true,imports:[FormsModule,CurrencyPipe],templateUrl:'./app.html'})
export class App {
  api=inject(ApiService);
  pagina=signal<Pagina>('resumen');
  ocupada=signal(false);error=signal('');exito=signal('');
  clientes=signal<Cliente[]>([]);vehiculos=signal<Vehiculo[]>([]);categorias=signal<Categoria[]>([]);
  rentas=signal<Renta[]>([]);reporte=signal<Reporte|null>(null);
  disponibles=computed(()=>this.vehiculos().filter(v=>v.estado==='DISPONIBLE'));
  activas=computed(()=>this.rentas().filter(r=>r.estado==='ACTIVA'));
  numero='EMP001';password='';
  clienteForm=nuevoCliente();clienteId:number|null=null;mostrarCliente=false;
  vehiculoForm=nuevoVehiculo();vehiculoId:number|null=null;mostrarVehiculo=false;
  rentaForm=nuevaRenta();mostrarRenta=false;
  devolucionForm:DevolucionInput={estadoVehiculo:'DISPONIBLE',condicionFinal:''};
  devolverId:number|null=null;
  filtroRenta:'TODAS'|'ACTIVA'|'DEVUELTA'='TODAS';
  hoy=hoyMexico();
  readonly menus:{id:Pagina;label:string}[]=[
    {id:'resumen',label:'Resumen'},{id:'clientes',label:'Clientes'},{id:'vehiculos',label:'Vehículos'},
    {id:'rentas',label:'Rentas y devoluciones'},{id:'reportes',label:'Reportes'}
  ];
  tituloPagina(){return this.menus.find(m=>m.id===this.pagina())?.label||'';}
  actualizar(){void this.hacer(()=>this.cargar());}
  constructor(){if(this.api.token())void this.recuperar();}
  async recuperar(){await this.hacer(async()=>{await this.api.recuperar();await this.cargar();});}
  async ingresar(){
    await this.hacer(async()=>{await this.api.login(this.numero,this.password);this.password='';await this.cargar();});
  }
  salir(){this.api.salir();this.clientes.set([]);this.vehiculos.set([]);this.categorias.set([]);this.rentas.set([]);this.reporte.set(null);this.pagina.set('resumen');this.cerrarFormularios();this.error.set('');this.exito.set('');}
  cerrarFormularios(){this.mostrarCliente=false;this.mostrarVehiculo=false;this.mostrarRenta=false;this.devolverId=null;}
  ir(p:Pagina){this.pagina.set(p);this.error.set('');this.exito.set('');this.cerrarFormularios();}
  async cargar(){
    const [clientes,vehiculos,categorias,rentas,reporte]=await Promise.all([this.api.clientes(),this.api.vehiculos(),this.api.categorias(),this.api.rentas(),this.api.reportes()]);
    this.clientes.set(clientes);this.vehiculos.set(vehiculos);this.categorias.set(categorias);this.rentas.set(rentas);this.reporte.set(reporte);
  }
  async hacer(accion:()=>Promise<void>,notificacion=''){
    if(this.ocupada())return;
    this.ocupada.set(true);this.error.set('');this.exito.set('');
    try{await accion();if(notificacion)this.exito.set(notificacion);}
    catch(e){if(e instanceof HttpErrorResponse&&e.status===401&&this.api.token())this.salir();this.error.set(mensajeError(e));}
    finally{this.ocupada.set(false);}
  }
  abrirCliente(c?:Cliente){this.clienteId=c?.id??null;this.clienteForm=c?{nombre:c.nombre,direccion:c.direccion,fechaNacimiento:c.fechaNacimiento,telefono:c.telefono}:nuevoCliente();this.mostrarCliente=true;}
  guardarCliente(){void this.hacer(async()=>{if(this.clienteId===null)await this.api.crearCliente(this.clienteForm);else await this.api.editarCliente(this.clienteId,this.clienteForm);this.mostrarCliente=false;await this.cargar();},'Cliente guardado.');}
  eliminarCliente(c:Cliente){if(confirm('¿Eliminar el cliente '+c.nombre+'?'))void this.hacer(async()=>{await this.api.eliminarCliente(c.id);await this.cargar();},'Cliente eliminado.');}
  abrirVehiculo(v?:Vehiculo){
    this.vehiculoId=v?.id??null;
    this.vehiculoForm=v?{placa:v.placa,marca:v.marca,modelo:v.modelo,anio:v.anio,categoriaId:v.categoriaId,tarifa:v.tarifa,estado:v.estado,condicion:v.condicion}:nuevoVehiculo();
    if(!v)this.vehiculoForm.categoriaId=this.categorias()[0]?.id||0;this.mostrarVehiculo=true;
  }
  guardarVehiculo(){void this.hacer(async()=>{if(this.vehiculoId===null)await this.api.crearVehiculo(this.vehiculoForm);else await this.api.editarVehiculo(this.vehiculoId,this.vehiculoForm);this.mostrarVehiculo=false;await this.cargar();},'Vehículo guardado.');}
  eliminarVehiculo(v:Vehiculo){if(confirm('¿Eliminar el vehículo '+v.placa+'?'))void this.hacer(async()=>{await this.api.eliminarVehiculo(v.id);await this.cargar();},'Vehículo eliminado.');}
  abrirRenta(){this.rentaForm=nuevaRenta();this.hoy=this.rentaForm.inicio;this.rentaForm.clienteId=this.clientes()[0]?.id||0;this.rentaForm.vehiculoId=this.disponibles()[0]?.id||0;this.mostrarRenta=true;this.devolverId=null;}
  vehiculoSeleccionado(){return this.disponibles().find(v=>v.id===this.rentaForm.vehiculoId);}
  dias(){return diasRenta(this.rentaForm.inicio,this.rentaForm.fin);}
  total(){return this.dias()*(this.vehiculoSeleccionado()?.tarifa||0);}
  guardarRenta(){void this.hacer(async()=>{await this.api.rentar(this.rentaForm);this.mostrarRenta=false;await this.cargar();},'Renta registrada. Vehículo no disponible.');}
  abrirDevolucion(r:Renta){this.devolverId=r.id;this.mostrarRenta=false;this.devolucionForm={estadoVehiculo:'DISPONIBLE',condicionFinal:''};}
  guardarDevolucion(){if(this.devolverId===null)return;const id=this.devolverId;void this.hacer(async()=>{await this.api.devolver(id,this.devolucionForm);this.devolverId=null;await this.cargar();},'Devolución registrada.');}
  rentasFiltradas(){return this.filtroRenta==='TODAS'?this.rentas():this.rentas().filter(r=>r.estado===this.filtroRenta);}
  etiqueta(estado:string){return ({DISPONIBLE:'Disponible',RENTADO:'Rentado',MANTENIMIENTO:'Mantenimiento',ACTIVA:'Activa',DEVUELTA:'Devuelta'} as Record<string,string>)[estado]||estado;}
}
