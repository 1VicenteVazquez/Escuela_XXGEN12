# Progreso del proyecto Escuela

## Paso terminado
- Corregido el NPE de actualización: `ServiceUtils.obtenerEntidadOExcepcion` ahora usa `findById` y lanza 404 en vez de devolver `null`.
- Corregido `listar()` del service de maestros para usar la consulta real; eliminado el método duplicado con mayúscula inicial.
- Diagnóstico del arranque recibido de IntelliJ: la aplicación conecta a Oracle, pero `ddl-auto=validate` detecta `MAESTROS.TELEFONO` como `VARCHAR2` mientras la entidad esperaba `NUMBER`. Alineados entidad, mapper y consultas del repositorio al tipo real de Oracle; retirado un método derivado inválido del repositorio.
- Backup de los archivos de prueba retirados y del `pom.xml` previo en `backup/pruebas-eliminadas/`; esa carpeta queda fuera de las rutas Maven activas.
- Implementados `MaestroService` y `MaestroServiceImpl`: registro/actualización con unicidad de email y teléfono, consultas, eliminación protegida por grupos y logs.
- Corregidos `ServiceUtils`, `MaestroRepository` y `MaestroMapper`; añadidos `@EntityGraph` para cargar grupos/cursos de maestros en las lecturas. La unicidad quedó separada en `validarDatosUnicos` y `validarCambiosUnicos`, siguiendo el patrón del profesor.
- Revisión/actualización de entidades, mappers y DTOs para usar asociaciones bidireccionales LAZY con `@Builder.Default` y mappers de respuesta con una sola firma `entidadAResponse(entidad)`.
- Añadidas colecciones inversas para Alumno, Aula, Curso y Grupo; se conservaron las asociaciones existentes de Maestro e Inscripcion. `Calificacion.crear` sincroniza la referencia inversa de Inscripcion.
- Corregido `MaestroMapper.requestAEntidad`; añadidos nombres explícitos `obtenerNombreCompleto` y `entidadADatosX` en las conversiones resumidas.
- Alineados varios mapeos al diagrama: precisión de columnas numéricas, longitud de `HORARIOS.DIA`, fechas obligatorias y nombre de unique constraint. El teléfono se mapea según la tabla Oracle en uso (`VARCHAR2`), que difiere de `ENTIDAD_R.jpeg` (`NUMBER(10)`).
- Corregido formato de fecha a `dd/MM/yyyy` y ejemplo de matrícula a 10 caracteres.
- Revisión inicial del contrato `API Escuela_Requerimientos.txt` en el Escritorio y contraste con el código existente.
- Revisión de DTOs del módulo Aula contra el contrato.
- Creación/ajuste de los DTOs resumidos en `dto/datos`: `DatosAlumno`, `DatosAula`, `DatosCalificacion`, `DatosCurso`, `DatosGrupo`, `DatosInscripcion` y `DatosMaestro`.
- Actualización de los Request y Response de los ocho módulos según las estructuras compartidas por el usuario.
- `CalificacionActualizarRequest.java` eliminado por el usuario; `CalificacionRequest` ahora cubre registro y actualización.
- Creación de `AulaMapper`, `CursoMapper`, `MaestroMapper` y `GrupoMapper`; los nombres de dominio actuales son `obtenerNombreCompleto()` y `descripcionHorario()`.

## Paso en curso
- Revisar y corregir la conexión entre el controller, el servicio de maestros, el repositorio y `ServiceUtils`.

## Pendientes
- Acordar el algoritmo exacto para generar matrícula y email institucional de alumnos.
- Resolver la discrepancia del contrato: matrícula indicada como exactamente 10 caracteres, pero el ejemplo `A2025001` tiene 8.
- Implementar repositories, servicios y controllers de los otros siete módulos.

## Supuestos tomados
- Ninguno.

## Dudas abiertas para el usuario/profesor
- Algoritmo/plantilla y unicidad de matrícula y email institucional.
- Confirmar si `calificacion` permite enteros y decimales; el contrato muestra `8` y `8.5`, sin definir rango ni escala explícitamente.
- Confirmar estrategia de generación de IDs en Oracle, ya que el diagrama no indica si las columnas IDENTITY están configuradas en las tablas existentes.

## Diferencias/errores conocidos
- `pom.xml` usa Java 17; la guía del proyecto exige Java 21.
- `application.properties` usa `DB_USER` y `DB_PASS`; la guía exige `DB_USERNAME` y `DB_PASSWORD` (las credenciales siguen externalizadas).
- El proyecto aún no tiene controllers ni los servicios y repositories de los otros siete módulos; los mappers deben invocarse desde services transaccionales.
- En Aula, `DatosAula` ya representa nombre y capacidad sin id para el aula anidada en `GrupoResponse`.
- Diagrama encontrado en `C:\Users\1vice\Downloads\ENTIDAD_R.jpeg`.
- `MAESTROS.TELEFONO` difiere entre diagrama (`NUMBER(10)`) y tabla real (`VARCHAR2`); el código está alineado con la tabla real y el DTO limita el valor a 10 dígitos.
- El mapeo de nombres de tablas/columnas y las FKs principales parece coincidir visualmente con el diagrama; falta comprobarlo con Hibernate contra Oracle.

## Traspaso
- Archivos consultados: contrato, `pom.xml`, `application.properties` y fuentes de `src/main/java`.
- Se retiró el código y las dependencias de pruebas por indicación del usuario.
- Siguiente paso: corregir los defectos actuales del service de maestros y continuar con los demás módulos según lo que solicite el usuario.
