-- Datos ficticios de demostración. Contraseña local: AxityDemo2026!
-- La contraseña se almacena como hash BCrypt, no como texto plano.
BEGIN;
INSERT INTO categoria(nombre) VALUES ('Económico'),('Sedán'),('SUV');
INSERT INTO empleado(numero,nombre,fecha_nacimiento,telefono,password_hash,rol)
VALUES ('EMP001','Empleado Demostración','1995-01-01','5550100100','$2b$12$szH4H3kWXpesfkN/3vWv.Owes0/q/MhjFxh/fIfMNZXhYyU4i.shW','EMPLOYEE');
INSERT INTO cliente(nombre,direccion,fecha_nacimiento,telefono)
VALUES ('Vanessa Demo','Dirección ficticia 100','1998-05-15','5550100101'),
       ('Arly Demo','Dirección ficticia 200','1997-08-21','5550100102');
INSERT INTO vehiculo(placa,marca,modelo,anio,categoria_id,tarifa,estado,condicion)
VALUES ('DEMO-101','Toyota','Yaris',2024,(SELECT id FROM categoria WHERE nombre='Económico'),650.00,'DISPONIBLE','Buen estado, sin daños visibles'),
       ('DEMO-202','Nissan','Sentra',2023,(SELECT id FROM categoria WHERE nombre='Sedán'),850.00,'DISPONIBLE','Buen estado'),
       ('DEMO-303','Kia','Sportage',2025,(SELECT id FROM categoria WHERE nombre='SUV'),1250.00,'MANTENIMIENTO','Revisión de frenos pendiente');
COMMIT;
