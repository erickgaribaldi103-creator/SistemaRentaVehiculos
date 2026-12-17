import { Injectable, inject, signal } from '@angular/core';
import { HttpClient, HttpErrorResponse, HttpHeaders } from '@angular/common/http';
import { firstValueFrom } from 'rxjs';
import { Categoria, Cliente, ClienteInput, DevolucionInput, Login, Perfil, Renta, RentaInput, Reporte, Vehiculo, VehiculoInput } from './models';

@Injectable({providedIn:'root'})
export class ApiService {
  private http=inject(HttpClient);
  readonly token=signal(sessionStorage.getItem('axity_token')||'');
  readonly perfil=signal<Perfil|null>(null);
  private headers(){return new HttpHeaders({Authorization:'Bearer '+this.token()});}
  private get<T>(ruta:string){return firstValueFrom(this.http.get<T>('/api/'+ruta,{headers:this.headers()}));}
  private post<T>(ruta:string,body:unknown){return firstValueFrom(this.http.post<T>('/api/'+ruta,body,{headers:this.headers()}));}
  private put<T>(ruta:string,body:unknown){return firstValueFrom(this.http.put<T>('/api/'+ruta,body,{headers:this.headers()}));}
  private delete(ruta:string){return firstValueFrom(this.http.delete('/api/'+ruta,{headers:this.headers()}));}
  async login(numero:string,password:string){
    const r=await firstValueFrom(this.http.post<Login>('/api/auth/login',{numero,password}));
    sessionStorage.setItem('axity_token',r.token); this.token.set(r.token);
    this.perfil.set({numero:r.numero,nombre:r.nombre,rol:r.rol});
  }
  async recuperar(){if(this.token())this.perfil.set(await this.get<Perfil>('auth/me'));}
  salir(){this.token.set('');this.perfil.set(null);sessionStorage.removeItem('axity_token');}
  clientes(){return this.get<Cliente[]>('clientes');}
  crearCliente(x:ClienteInput){return this.post<Cliente>('clientes',x);}
  editarCliente(id:number,x:ClienteInput){return this.put<Cliente>('clientes/'+id,x);}
  eliminarCliente(id:number){return this.delete('clientes/'+id);}
  categorias(){return this.get<Categoria[]>('categorias');}
  vehiculos(){return this.get<Vehiculo[]>('vehiculos');}
  crearVehiculo(x:VehiculoInput){return this.post<Vehiculo>('vehiculos',x);}
  editarVehiculo(id:number,x:VehiculoInput){return this.put<Vehiculo>('vehiculos/'+id,x);}
  eliminarVehiculo(id:number){return this.delete('vehiculos/'+id);}
  rentas(){return this.get<Renta[]>('rentas');}
  rentar(x:RentaInput){return this.post<Renta>('rentas',x);}
  devolver(id:number,x:DevolucionInput){return this.post<Renta>('rentas/'+id+'/devolucion',x);}
  reportes(){return this.get<Reporte>('reportes');}
}
export function mensajeError(error:unknown):string {
  if(error instanceof HttpErrorResponse){
    if(error.status===0)return 'No hay conexión con el backend. Comprueba que Spring Boot esté iniciado.';
    if(error.status===401)return 'Credenciales incorrectas o sesión caducada.';
    if(error.status===403)return 'Tu sesión no tiene permiso para realizar esta acción.';
    const mensaje=error.error?.mensaje||error.error?.detail||'No se pudo completar la operación.';
    return error.error?.detalle ? mensaje+': '+error.error.detalle : mensaje;
  }
  return error instanceof Error?error.message:'Ocurrió un error inesperado.';
}
