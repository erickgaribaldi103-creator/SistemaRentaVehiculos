export type EstadoVehiculo = 'DISPONIBLE' | 'RENTADO' | 'MANTENIMIENTO';
export type EstadoRenta = 'ACTIVA' | 'DEVUELTA';
export interface Perfil {numero:string;nombre:string;rol:string;}
export interface Login extends Perfil {token:string;tokenType:string;expiresIn:number;}
export interface Categoria {id:number;nombre:string;}
export interface Cliente {id:number;nombre:string;direccion:string;fechaNacimiento:string;telefono:string;}
export type ClienteInput=Omit<Cliente,'id'>;
export interface Vehiculo {
  id:number;placa:string;marca:string;modelo:string;anio:number;categoriaId:number;categoria:string;
  tarifa:number;estado:EstadoVehiculo;condicion:string;
}
export type VehiculoInput=Omit<Vehiculo,'id'|'categoria'>;
export interface Renta {
  id:number;clienteId:number;cliente:string;vehiculoId:number;vehiculo:string;empleadoId:number;empleado:string;
  inicio:string;fin:string;tarifa:number;total:number;estado:EstadoRenta;condicionInicial:string;
  fechaDevolucion:string|null;condicionFinal:string|null;estadoDevolucion:EstadoVehiculo|null;
}
export interface RentaInput {clienteId:number;vehiculoId:number;inicio:string;fin:string;}
export interface DevolucionInput {estadoVehiculo:EstadoVehiculo;condicionFinal:string;}
export interface Reporte {
  rentasRealizadas:number;rentasActivas:number;rentasDevueltas:number;vehiculosDisponibles:number;vehiculosRentados:number;
  vehiculosMantenimiento:number;importeContratado:number;importeDevuelto:number;
}
export function hoyMexico():string {
  const partes=new Intl.DateTimeFormat('en-CA',{timeZone:'America/Mexico_City',year:'numeric',month:'2-digit',day:'2-digit'}).formatToParts(new Date());
  const p=(tipo:string)=>partes.find(x=>x.type===tipo)?.value;
  return p('year')+'-'+p('month')+'-'+p('day');
}
export function diasRenta(inicio:string,fin:string):number {
  const a=Date.parse(inicio+'T00:00:00Z'),b=Date.parse(fin+'T00:00:00Z');
  if(!Number.isFinite(a)||!Number.isFinite(b)||b<a)return 0;
  return Math.round((b-a)/86400000)+1;
}
