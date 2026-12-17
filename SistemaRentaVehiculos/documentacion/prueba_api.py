"""Prueba REST contra el sistema local de demostración. Crea historial de prueba."""
import json
from urllib import request, error
from datetime import datetime, timezone, timedelta
from zoneinfo import ZoneInfo, ZoneInfoNotFoundError
from uuid import uuid4

BASE="http://127.0.0.1:8080/api"
TOKEN=""
def llamada(metodo,ruta,cuerpo=None,esperado=200,autorizada=True):
    headers={"Content-Type":"application/json"}
    if autorizada and TOKEN:headers["Authorization"]="Bearer "+TOKEN
    datos=json.dumps(cuerpo).encode() if cuerpo is not None else None
    req=request.Request(BASE+ruta,data=datos,method=metodo,headers=headers)
    try:
        with request.urlopen(req,timeout=12) as resp:
            status=resp.status;body=resp.read()
    except error.HTTPError as e:
        status=e.code;body=e.read()
    assert status==esperado,f"{metodo} {ruta}: esperado {esperado}, recibido {status}, {body[:400]}"
    print(f"OK {metodo} {ruta}: {status}")
    return json.loads(body) if body and body.startswith((b"{",b"[")) else None

def main():
    global TOKEN
    llamada("GET","/clientes",esperado=401,autorizada=False)
    llamada("POST","/auth/login",{"numero":"EMP001","password":"incorrecta"},esperado=401,autorizada=False)
    TOKEN=llamada("POST","/auth/login",{"numero":"EMP001","password":"AxityDemo2026!"},autorizada=False)["token"]
    assert llamada("GET","/auth/me")["rol"]=="EMPLOYEE"
    categoria=llamada("GET","/categorias")[0]["id"]
    c=llamada("POST","/clientes",{"nombre":"Cliente integración "+uuid4().hex[:6],"direccion":"Dirección ficticia","fechaNacimiento":"1995-01-01","telefono":"5550100199"},201)
    entrada={"placa":"TEST-"+uuid4().hex[:10].upper(),"marca":"Marca Demo","modelo":"Modelo Demo","anio":2024,"categoriaId":categoria,"tarifa":650,"estado":"DISPONIBLE","condicion":"Correcto"}
    v=llamada("POST","/vehiculos",entrada,201)
    llamada("POST","/vehiculos",entrada,409)
    try:
        zona=ZoneInfo("America/Mexico_City")
    except ZoneInfoNotFoundError:
        zona=timezone(timedelta(hours=-6))  # Windows sin tzdata: hora de CDMX (UTC-6).
    hoy=datetime.now(zona).date().isoformat()
    renta_input={"clienteId":c["id"],"vehiculoId":v["id"],"inicio":hoy,"fin":hoy}
    renta=llamada("POST","/rentas",renta_input,201)
    assert renta["total"]==650 and renta["estado"]=="ACTIVA"
    llamada("POST","/rentas",renta_input,409)
    devolucion={"estadoVehiculo":"DISPONIBLE","condicionFinal":"Correcto"}
    assert llamada("POST",f"/rentas/{renta['id']}/devolucion",devolucion)["estado"]=="DEVUELTA"
    llamada("POST",f"/rentas/{renta['id']}/devolucion",devolucion,409)
    renta2=llamada("POST","/rentas",renta_input,201)
    llamada("POST",f"/rentas/{renta2['id']}/devolucion",{"estadoVehiculo":"MANTENIMIENTO","condicionFinal":"Falla de prueba"})
    llamada("POST","/rentas",renta_input,409)
    vehiculos=llamada("GET","/vehiculos")
    assert next(x for x in vehiculos if x["id"]==v["id"])["estado"]=="MANTENIMIENTO"
    llamada("DELETE",f"/clientes/{c['id']}",esperado=409)
    reporte=llamada("GET","/reportes")
    assert reporte["rentasDevueltas"]>=2
    print("Todas las comprobaciones de API e integridad pasaron.")

if __name__=="__main__":main()
