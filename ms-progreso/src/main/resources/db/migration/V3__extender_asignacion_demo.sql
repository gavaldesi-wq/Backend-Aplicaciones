-- La asignación demo del OA 31 vencía el 2026-12-15, antes del período de defensas.
-- Se extiende hasta fin del primer semestre 2027 para que la demo siga vigente.
UPDATE asignacion
SET disponible_hasta = '2027-06-30 23:59:59.000000'
WHERE id = 1 AND disponible_hasta < '2027-06-30 23:59:59.000000';
