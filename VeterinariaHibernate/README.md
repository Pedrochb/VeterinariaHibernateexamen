# VeterinariaHibernate

Aplicación Java para la gestión de las mascotas de una clínica veterinaria y de su historial de visitas.
Importa los datos de partida desde un fichero JSON, los persiste en MySQL y permite consultarlos y corregirlos.

## Modelos

| Clase | Tipo | Descripción |
|---|---|---|
| `Mascota` | Entidad | Mascota y datos de su dueño. Tabla `mascota`. |
| `Visita` | Entidad | Visita de una mascota: fecha, motivo e importe. Tabla `visita`. |
| `MascotaDTO` | Record | Refleja la estructura de una mascota en `mascotas.json`. |
| `VisitaDTO` | Record | Refleja la estructura de una visita en `mascotas.json`. |

Los DTO solo sirven para leer el JSON. Para guardar en la base de datos con Hibernate se usan las entidades.

## Main

Llama a los métodos de los tres servicios en orden, de H1 a H9, partiendo de una base de datos vacía.

## Servicios

Cada servicio gestiona su propia conexión y no comparten transacción.

### FicherosService
- `leerMascotas` (H1): lee `mascotas.json` y devuelve la lista de `MascotaDTO`.
- `generarAgenda` (H2): genera un fichero de texto con las visitas de un día, ordenadas por nombre de mascota.

### JdbcService
- `importarMascotas` (H3): inserta las mascotas del JSON que no existan (mismo nombre y mismo dueño).
- `registrarVisita` (H4): inserta la visita y actualiza `ultima_visita` en una única transacción.
- `facturacionPorMascota` (H5): importe total facturado por cada id de mascota.

### HibernateService
- `guardarMascotaConVisitas` (H6): guarda una mascota junto con sus visitas en una sola operación.
- `buscarFichaCompleta` (H7): devuelve una mascota con todas sus visitas.
- `moverVisita` (H8): pasa una visita a otra mascota conservando fecha, motivo e importe.
- `visitasCaras` (H9): lista las visitas con importe superior al indicado, de mayor a menor.

## Relaciones entre clases

```
Main -> FicherosService
Main -> JdbcService -> conexión -> MySQL
Main -> HibernateService -> Repositorios -> SessionFactoryProvider -> MySQL
```

```
MascotaDTO 1 ──> N VisitaDTO
Mascota    1 <──> N Visita
```

Una mascota tiene muchas visitas y cada visita pertenece a una sola mascota. La relación es bidireccional
y el lado propietario es `Visita` (columna `mascota_id`). En `Mascota` se declara con `mappedBy = "mascota"`
y `cascade = PERSIST`, de modo que al guardar una mascota nueva se guardan también sus visitas.

## Otros archivos

- `pom.xml`: dependencias del proyecto (Hibernate, MySQL Connector/J, Jackson y Lombok).
- `hibernate.cfg.xml`: conexión a la base de datos y clases mapeadas (`Mascota` y `Visita`).
- `mascotas.json`: datos de partida.
- `SessionFactoryProvider`: crea la `SessionFactory` una sola vez.
- `Repository`, `MascotaRepository`, `VisitaRepository`: acceso a datos de Hibernate. Las transacciones
  las gestiona `HibernateService`.