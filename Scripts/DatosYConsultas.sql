-- MediCentro: datos de ejemplo y consultas de lectura.
-- Las inserciones omiten códigos/RUT ya existentes, por lo que se puede volver a ejecutar.

USE medicentro;

-- Pacientes de ejemplo
INSERT INTO paciente (rut, nombre_completo, fono)
SELECT '12345678-5', 'Camila Soto', '912345678'
WHERE NOT EXISTS (SELECT 1 FROM paciente WHERE rut = '12345678-5');

INSERT INTO paciente (rut, nombre_completo, fono)
SELECT '98765432-1', 'Matías Rojas', '998765432'
WHERE NOT EXISTS (SELECT 1 FROM paciente WHERE rut = '98765432-1');

INSERT INTO paciente (rut, nombre_completo, fono)
SELECT '11222333-4', 'Valentina Pérez', '987654321'
WHERE NOT EXISTS (SELECT 1 FROM paciente WHERE rut = '11222333-4');

-- Un registro por tipo de producto; los siguientes tienen otros estados para probar el seguimiento.
INSERT INTO farmaco (tipo, codigo_interno, nombre_comercial, lab_fabricante, precio_base, stock_disponible, paciente_id, estado, principio_activo, dosis_mg, condicion_venta)
SELECT 'Medicamento con receta', 'MED-1001', 'Amoxicilina', 'Laboratorio Andino', 5990, 24, p.id, 'Ingresado', 'Amoxicilina', 500, 'Receta simple'
FROM paciente p WHERE p.rut = '12345678-5'
AND NOT EXISTS (SELECT 1 FROM farmaco WHERE codigo_interno = 'MED-1001');

INSERT INTO farmaco (tipo, codigo_interno, nombre_comercial, lab_fabricante, precio_base, stock_disponible, paciente_id, estado, principio_activo, dosis_mg, condicion_venta)
SELECT 'Medicamento con receta', 'MED-1002', 'Losartán', 'FarmaSur', 4290, 8, p.id, 'Listo para retiro', 'Losartán potásico', 50, 'Receta retenida'
FROM paciente p WHERE p.rut = '98765432-1'
AND NOT EXISTS (SELECT 1 FROM farmaco WHERE codigo_interno = 'MED-1002');

INSERT INTO farmaco (tipo, codigo_interno, nombre_comercial, lab_fabricante, precio_base, stock_disponible, paciente_id, estado, forma_farmaceutica, dias_vigencia)
SELECT 'Fórmula magistral', 'MED-1003', 'Crema dermatológica', 'Preparaciones MediCentro', 8500, 3, p.id, 'En preparación', 'Crema', 30
FROM paciente p WHERE p.rut = '11222333-4'
AND NOT EXISTS (SELECT 1 FROM farmaco WHERE codigo_interno = 'MED-1003');

INSERT INTO farmaco (tipo, codigo_interno, nombre_comercial, lab_fabricante, precio_base, stock_disponible, paciente_id, estado, forma_farmaceutica, dias_vigencia)
SELECT 'Fórmula magistral', 'MED-1004', 'Jarabe preparado', 'Preparaciones MediCentro', 7200, 0, p.id, 'Entregado', 'Jarabe', 14
FROM paciente p WHERE p.rut = '12345678-5'
AND NOT EXISTS (SELECT 1 FROM farmaco WHERE codigo_interno = 'MED-1004');

INSERT INTO farmaco (tipo, codigo_interno, nombre_comercial, lab_fabricante, precio_base, stock_disponible, paciente_id, estado, tipo_piel, contenido)
SELECT 'Producto dermocosmético', 'MED-1005', 'Crema hidratante', 'Dermalab', 10990, 15, p.id, 'Listo para retiro', 'Sensible', 250
FROM paciente p WHERE p.rut = '98765432-1'
AND NOT EXISTS (SELECT 1 FROM farmaco WHERE codigo_interno = 'MED-1005');

INSERT INTO farmaco (tipo, codigo_interno, nombre_comercial, lab_fabricante, precio_base, stock_disponible, paciente_id, estado, tipo_piel, contenido)
SELECT 'Producto dermocosmético', 'MED-1006', 'Gel limpiador', 'Piel Sana', 6990, 2, p.id, 'Entregado', 'Grasa', 150
FROM paciente p WHERE p.rut = '11222333-4'
AND NOT EXISTS (SELECT 1 FROM farmaco WHERE codigo_interno = 'MED-1006');

-- Consultas de ejemplo (ejecutar por separado en el cliente SQL).

-- 1. Todos los pacientes
SELECT id, rut, nombre_completo, fono
FROM paciente
ORDER BY nombre_completo;

-- 2. Productos asociados a cada paciente
SELECT f.codigo_interno, f.nombre_comercial, f.tipo, f.estado,
       p.nombre_completo AS paciente, f.precio_base, f.stock_disponible
FROM farmaco f
JOIN paciente p ON p.id = f.paciente_id
ORDER BY p.nombre_completo, f.codigo_interno;

-- 3. Cantidad de productos por estado
SELECT estado, COUNT(*) AS cantidad
FROM farmaco
GROUP BY estado
ORDER BY FIELD(estado, 'Ingresado', 'En preparación', 'Listo para retiro', 'Entregado');

-- 4. Productos con stock bajo o agotado
SELECT codigo_interno, nombre_comercial, stock_disponible
FROM farmaco
WHERE stock_disponible <= 5
ORDER BY stock_disponible, nombre_comercial;

-- 5. Resumen de stock por tipo
SELECT tipo, COUNT(*) AS productos, SUM(stock_disponible) AS unidades_disponibles
FROM farmaco
GROUP BY tipo
ORDER BY tipo;
