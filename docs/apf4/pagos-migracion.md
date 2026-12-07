# Restricción de pagos por periodo

Antes de fusionar este cambio, ejecutar en la base MySQL de Aiven, con acceso autorizado:

```sql
SELECT cliente_id, mes, anio, COUNT(*) AS cantidad
FROM pagos
GROUP BY cliente_id, mes, anio
HAVING COUNT(*) > 1;
```

Debe devolver cero filas. Si existen duplicados, revisar y conciliar los registros con
el equipo antes de aplicar la restricción; no borrar datos automáticamente.
Hacer una copia de seguridad. El mapeo JPA incluye la restricción
`uk_pagos_cliente_periodo`; verificar que Hibernate la cree correctamente en
producción, consultando `SHOW CREATE TABLE pagos;`. Si el índice no existe y no hay
duplicados, el administrador de la base puede ejecutar:

```sql
ALTER TABLE pagos ADD CONSTRAINT uk_pagos_cliente_periodo
UNIQUE (cliente_id, mes, anio);
```

No ejecutar el ALTER si ya existe una restricción equivalente. La prueba de
persistencia H2 demuestra el rechazo de duplicados para cliente, mes y año.
