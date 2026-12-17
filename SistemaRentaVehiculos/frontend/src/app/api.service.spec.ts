import { TestBed } from '@angular/core/testing';
import { provideHttpClient } from '@angular/common/http';
import { provideHttpClientTesting,HttpTestingController } from '@angular/common/http/testing';
import { describe,it,expect,beforeEach,afterEach } from 'vitest';
import { ApiService } from './api.service';
describe('ApiService',()=>{
  beforeEach(()=>{sessionStorage.clear();TestBed.configureTestingModule({providers:[provideHttpClient(),provideHttpClientTesting()]});});
  afterEach(()=>{TestBed.inject(HttpTestingController).verify();sessionStorage.clear();});
  it('envía token al consultar vehículos',async()=>{
    const api=TestBed.inject(ApiService);api.token.set('token-prueba');
    const promesa=api.vehiculos();
    const req=TestBed.inject(HttpTestingController).expectOne('/api/vehiculos');
    expect(req.request.headers.get('Authorization')).toBe('Bearer token-prueba');
    req.flush([]);expect(await promesa).toEqual([]);
  });
  it('guarda el perfil y permite cerrar sesión',async()=>{
    const api=TestBed.inject(ApiService);const promesa=api.login('EMP001','demo');
    TestBed.inject(HttpTestingController).expectOne('/api/auth/login').flush({token:'token',tokenType:'Bearer',expiresIn:3600,numero:'EMP001',nombre:'Demo',rol:'EMPLOYEE'});
    await promesa;expect(api.perfil()?.rol).toBe('EMPLOYEE');api.salir();expect(api.token()).toBe('');expect(sessionStorage.getItem('axity_token')).toBeNull();
  });
});
