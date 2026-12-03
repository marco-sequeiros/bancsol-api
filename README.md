# Finanzas API

API REST backend para la prueba técnica de gestión financiera personal. Java 21, Spring Boot 3.5.16, Maven Wrapper 3.9.11, PostgreSQL 16, Spring Data JPA, Bean Validation, Lombok, Flyway, springdoc OpenAPI, JUnit 5 y Mockito. No incluye frontend ni login.

## Requisitos confirmados

Se revisaron las 10 páginas de `Prueba_Tecnica_Fullstack.pdf`, localizado en `C:/Users/Mark Sequeiros/Downloads`. El título interno es «Prueba Técnica Backend - Sistema de Gestión Financiera Personal - Updated».

| Caso del PDF | Implementación |
| --- | --- |
| 1. Registrar ingresos | Monto, descripción, fecha recibida, origen y moneda; identificador único; solo BOB o USD |
| 2. Historial completo | Todos los ingresos del usuario con todos sus detalles |
| 3. Ingreso específico | Consulta por identificador dentro del usuario; 404 si no existe |
| 4. Cambio actual | HexaRate `/api/rates/USD/BOB/latest`, sin tasas fijas ni credenciales |
| 5. Balance consolidado | Fechas inicial y final, moneda BOB/USD y conversión con tasa actual |
| 6. Documentación interactiva | `/swagger` y `/api-docs` |
| 7. Calidad | Pruebas de rechazo de monedas, ambas conversiones, errores y persistencia PostgreSQL |

El PDF también pide repositorio GitHub, despliegue público y envío de enlaces. Esas tareas de publicación no se han realizado como parte de esta implementación local.

**Errata del PDF, página 7:** el ejemplo 2 enumera Bs. 3000 y USD 100 con tasa 6,92, pero espera Bs. 5692. La suma correcta para esos dos ingresos es **3692 BOB**. El ejemplo completo de la página 4 agrega Bs. 2000 y sí da **5692 BOB**. Las pruebas cubren ambos conjuntos y los resultados USD de las páginas 5 y 7 (1350 y 1200).

## Decisiones de implementación

El PDF no fija rutas HTTP, tipos de identificador, esquema de usuario ni límites de campos. Se eligieron las siguientes convenciones, no son requisitos adicionales atribuidos al PDF:

- `User` contiene `id`, `name` (obligatorio, hasta 100 caracteres) y `createDate`, asociado a `create_date DATE NOT NULL`. `POST /api/users` recibe `{ "name": "Ana Pérez" }` y devuelve `userId`, `name` y `createDate`. La API asigna la fecha de registro directamente con `LocalDate.now()`; no se requiere enviarla. Se recortan espacios exteriores del nombre. `Transaction` tiene una relación JPA `ManyToOne` mediante `user_id`; las respuestas la expresan como `userId`.
- Las migraciones iniciales están preparadas para una base nueva: V1 crea el esquema actual, V2 evita duplicar `name` y V3 renombra la columna antigua de fecha del ingreso cuando existe, conservando sus datos. Las bases que aplicaron versiones anteriores de V1/V2 requieren conciliar su historial de Flyway antes del arranque.
- La fecha del ingreso se llama `dateTransaction` en Java y JSON, y `date_transaction` en PostgreSQL. Sigue representando la fecha en que se recibió el ingreso; es distinta de `User.createDate`, que se asigna al registrar al usuario. Las solicitudes de ingresos deben enviar `dateTransaction`.
- El modelo se llama `Transaction` y se guarda en la tabla `transaction`. Las rutas usan `/transactions` y el balance devuelve `transactionCount`. V5 adopta el nombre definitivo de tabla y conserva los registros; si la tabla ya se llama `transaction`, no necesita renombrarla. V1–V4 se conservan porque ya están aplicadas en bases existentes. El alcance funcional continúa siendo el registro de ingresos definido en el PDF.
- Las rutas de ingresos y balance incluyen `userId`; no se devuelven registros de otros usuarios. Sin autenticación, esto permite organizar datos pero no constituye control de acceso.
- Los dos extremos del rango de fechas están incluidos. Historial completo sin paginación, ordenado por fecha descendente e identificador descendente.
- `source` es texto libre (sueldo, freelance, venta, etc.); el PDF no define un catálogo cerrado. No hay restricciones adicionales sobre fechas futuras.
- Montos positivos, máximo 17 dígitos enteros y 2 decimales (`NUMERIC(19,2)`). Descripción hasta 500 caracteres y origen hasta 150, obligatorios, sin blancos. No se usa `double`.
- Monedas estrictas `BOB` y `USD`: minúsculas, espacios, EUR y cualquier otro código producen 400. Bean Validation verifica los campos y el servicio valida la moneda.
- Se suman subtotales por moneda y se convierte una sola vez: USD a BOB multiplicando; BOB a USD dividiendo la misma tasa USD/BOB. Precisión `DECIMAL128` al dividir y redondeo final `HALF_UP` a 2 decimales. Un período vacío devuelve `0.00`.
- Si no se necesita conversión, no se consulta HexaRate y `exchangeRate` es `null`. Si hay conversión, se usa una consulta actual por balance y se devuelve la tasa con su fecha de publicación. No se inventa una tasa de respaldo. 6,92 solo aparece en ejemplos y pruebas.
- Se valida el contrato externo: HTTP correcto, `status_code=200`, par USD/BOB, `unit=1`, tasa positiva y fecha. Tiempo de espera configurable; un fallo o respuesta inválida produce 502 y un timeout 504.
- Las excepciones HTTP del negocio se lanzan desde `FinanzasService` con `ResponseStatusException`. El cliente externo lanza su excepción técnica y el servicio la traduce. Errores HTTP en formato Problem Details, sin exponer trazas.
- Flyway crea el esquema; Hibernate lo valida. No se utiliza `ddl-auto=update` ni H2. Configuración y secretos mediante variables de entorno.

## Arquitectura

```text
com.finanzas
├── FinanzasApplication
├── controller/FinanzasController
├── service
│   ├── FinanzasService
│   └── external
│       ├── HexaRateService
│       └── dto/{RateEnvelope,RateData}
├── repository/{UserRepository,TransactionRepository}
├── entity/{User,Transaction}
├── dto/{request,response}
├── mapper/FinanzasMapper
├── enums/Currency
├── exception/{ApiExceptionHandler,ExchangeRateException}
└── config/{SwaggerConfig,HexaRateConfig}
```

El controlador inyecta directamente el servicio concreto. Solo el servicio accede a repositorios. No hay `FinanzasApi`, interfaz de servicio ni `ServiceImpl`. Las entidades no se exponen en JSON.

Los DTOs públicos de solicitud y respuesta son clases con Lombok (`@Data`, `@NoArgsConstructor`, `@AllArgsConstructor`). Las validaciones y anotaciones de Swagger están en los campos; el código accede mediante getters como `getAmount()`. Los DTOs de mapeo de HexaRate son records públicos en archivos separados dentro de `service/external/dto`: `RateEnvelope` y `RateData`.

## Ejecutar localmente

Requisitos: JDK 21 y PostgreSQL. No hace falta instalar Maven: el Wrapper descarga la versión fijada la primera vez (requiere internet).

1. En IntelliJ, abrir este `pom.xml`, seleccionar Project SDK 21 y Maven Runner JRE 21. En esta máquina se encontró Oracle JDK en `C:/Program Files/Java/jdk-21.0.13.1`. Para la terminal PowerShell:

   ```powershell
   . ./scripts/use-java21.ps1
   ```

   El script cambia únicamente las variables de la sesión actual; no modifica la instalación global de Java. En otro equipo, establecer `JAVA_HOME` a su JDK 21.

2. Crear una base vacía y un usuario dedicado en PostgreSQL, con una contraseña propia. Ejemplo de SQL ejecutado como administrador de PostgreSQL (sustituir la contraseña):

   ```sql
   CREATE ROLE finanzas LOGIN PASSWORD 'CAMBIAR_ESTA_CLAVE';
   CREATE DATABASE finanzas OWNER finanzas;
   ```

3. Configurar la sesión e iniciar:

   ```powershell
   $env:DB_URL = 'jdbc:postgresql://localhost:5432/finanzas'
   $env:DB_USERNAME = 'finanzas'
   $env:DB_PASSWORD = 'SU_CLAVE_LOCAL'
   ./mvnw.cmd spring-boot:run
   ```

   En Linux/macOS usar `./mvnw` (dar permiso de ejecución si el archivo lo necesita). Flyway aplica las migraciones pendientes al arrancar. Una base vacía usa el esquema actual; para una base que aplicó versiones anteriores de V1/V2, revisar la conciliación del historial indicada en «Decisiones de implementación».

4. Abrir [Swagger](http://localhost:8080/swagger) o [OpenAPI JSON](http://localhost:8080/api-docs).

Si IntelliJ muestra «configured for JVM target 5», recargue Maven (`Reload All Maven Projects`) y ejecute `Build > Rebuild Project`. El `pom.xml` fija explícitamente `maven.compiler.release=21` y el compilador Maven 3.14.1. En `Project Structure`, SDK y Language level deben ser 21; en `Settings > Build, Execution, Deployment > Compiler > Java Compiler`, el destino del proyecto y del módulo debe ser 21 (o heredarlo del proyecto). Referencia: [configuración del compilador de IntelliJ](https://www.jetbrains.com/help/idea/java-compiler.html).

| Variable | Valor predeterminado |
| --- | --- |
| `PORT` | `8080` |
| `DB_URL` | `jdbc:postgresql://localhost:5432/finanzas` (formato JDBC obligatorio) |
| `DB_USERNAME` | `postgres` |
| `DB_PASSWORD` | Configurar con la contraseña del usuario de PostgreSQL |
| `HEXARATE_BASE_URL` | `https://hexarate.paikama.co` |
| `HEXARATE_TIMEOUT` | `5s` |

## Endpoints

| Método | Ruta | Resultado |
| --- | --- | --- |
| POST | `/api/users` con `{ "name": "Ana Pérez" }` | 201, `{ "userId": 1, "name": "Ana Pérez", "createDate": "2026-12-01" }` |
| POST | `/api/users/{userId}/transactions` | 201 y cabecera Location |
| GET | `/api/users/{userId}/transactions` | 200, historial completo (array) |
| GET | `/api/users/{userId}/transactions/{transactionId}` | 200, detalle; 404 si no pertenece al usuario o no existe |
| GET | `/api/exchange-rate` | 200, tasa USD/BOB y timestamp del proveedor |
| GET | `/api/users/{userId}/balance?startDate=2025-12-01&endDate=2025-12-31&currency=BOB` | 200, balance, cantidad de ingresos y tasa usada |

Los campos requeridos faltantes, formatos inválidos, identificadores no positivos, rangos invertidos y monedas no admitidas producen 400; usuarios inexistentes producen 404. HexaRate puede producir 502/504. Swagger muestra los esquemas y ejemplos de parámetros y respuestas.

Ejemplo completo en PowerShell, con el servidor iniciado:

```powershell
$userBody = @{ name = 'Ana Pérez' } | ConvertTo-Json
$user = Invoke-RestMethod -Method Post -Uri 'http://localhost:8080/api/users' -ContentType 'application/json; charset=utf-8' -Body ([System.Text.Encoding]::UTF8.GetBytes($userBody))
$userId = $user.userId
$body = @{
    amount = 5000.00
    description = 'Sueldo de diciembre'
    dateTransaction = '2025-12-01'
    source = 'Sueldo'
    currency = 'BOB'
} | ConvertTo-Json
Invoke-RestMethod -Method Post -Uri "http://localhost:8080/api/users/$userId/transactions" -ContentType 'application/json' -Body $body
Invoke-RestMethod -Uri "http://localhost:8080/api/users/$userId/transactions"
Invoke-RestMethod -Uri "http://localhost:8080/api/users/$userId/balance?startDate=2025-12-01&endDate=2025-12-31&currency=BOB"
```

## Pruebas y compilación

```powershell
./mvnw.cmd test
./mvnw.cmd clean verify
```

Las pruebas unitarias, HTTP de controlador y contrato HexaRate se ejecutan sin una base ni internet (después de descargar dependencias). JUnit y Mockito aíslan la tasa para hacer los cálculos reproducibles.

La prueba de integración `FinanzasPostgresIT` se ejecuta durante `verify` **solo cuando existe `TEST_DB_URL`**. Use una base PostgreSQL dedicada a pruebas: Flyway crea tablas y la prueba inserta datos. Nunca apuntar esta variable a producción.

```powershell
$env:TEST_DB_URL = 'jdbc:postgresql://localhost:5432/finanzas_test'
$env:TEST_DB_USERNAME = 'finanzas_test'
$env:TEST_DB_PASSWORD = 'SU_CLAVE_DE_PRUEBAS'
./mvnw.cmd clean verify
```

Comprueba la migración real, Hibernate, creación y consultas HTTP, filtro de fechas inclusivo, separación por usuario, ambas conversiones y disponibilidad de Swagger/OpenAPI. HexaRate se simula únicamente para controlar la tasa. Sin `TEST_DB_URL`, Failsafe informa la integración como omitida; no equivale a haberla verificado.

Informes: `target/surefire-reports` y `target/failsafe-reports`. Ejecutable: `target/finanzas-api-0.0.1-SNAPSHOT.jar`.

## Preparación de despliegue

El JAR se inicia con `java -jar target/finanzas-api-0.0.1-SNAPSHOT.jar` usando Java 21. El proveedor debe configurar PostgreSQL mediante `DB_URL` (JDBC), `DB_USERNAME`, `DB_PASSWORD` y `PORT`. Swagger permanece público, sin login, conforme al alcance solicitado. El despliegue y la publicación en GitHub siguen pendientes; no se han generado URLs públicas.

## Verificación inicial realizada el 1 de diciembre de 2026

- Oracle JDK 21.0.13.1 y Maven Wrapper 3.9.11 utilizados para `clean verify`: **BUILD SUCCESS**.
- 48 pruebas de servicio, controlador y contrato HexaRate: **0 fallos, 0 errores, 0 omitidas**.
- 2 pruebas de integración sobre PostgreSQL 16.16 real: **0 fallos, 0 errores, 0 omitidas**. Flyway aplicó V1 y Hibernate validó el esquema.
- Se inició el JAR en el puerto 18080 contra una base temporal. Swagger respondió HTTP 200 y OpenAPI 3.1.0 expuso las operaciones. Se crearon un usuario y dos ingresos mediante HTTP real.
- El cliente Java consultó HexaRate sin simulación: USD/BOB = 11,925, timestamp del proveedor `2026-12-01T00:07:01.010Z`. Con Bs. 3000 y USD 100, el balance real devolvió **4192,50 BOB**, consistente con la tasa devuelta. Esta observación no fija una tasa para solicitudes futuras.
- Se detuvieron la API de verificación y la instancia PostgreSQL temporal. La base habitual del equipo no respondió en el puerto 5432 durante la revisión; se usó una instancia aislada en 55432, almacenada fuera del proyecto bajo `Banco Sol/tmp/pgdata`.
- Pendiente para el uso habitual: crear/configurar una base dedicada con credenciales propias, siguiendo las instrucciones anteriores. No hay bloqueos de compilación o pruebas. Publicación en GitHub, despliegue público y entrega por correo siguen pendientes.
- No se borraron ni sobrescribieron archivos preexistentes. `Prueba` estaba vacía al comenzar; todo el código nuevo se encuentra en `Prueba/finanzas-api`.

## Verificación del nombre de usuario

El 1 de diciembre de 2026 se ejecutó `clean verify` con Java 21: **BUILD SUCCESS**, 56 pruebas de servicio/controlador/cliente y 2 de integración PostgreSQL, sin fallos, errores ni omisiones. Se verificaron el nombre en la respuesta y en PostgreSQL, el rechazo de nombres ausentes, nulos, vacíos, en blanco o demasiado largos y los esquemas OpenAPI actualizados. La migración de V1 a V2 conservó los 3 usuarios y 8 ingresos previos de la base temporal. La instancia temporal se detuvo al finalizar.

## Verificación de dateTransaction

El 1 de diciembre de 2026 se ejecutó `clean verify`: **BUILD SUCCESS**, 56 pruebas de servicio/controlador/cliente y 2 de integración PostgreSQL, sin fallos, errores ni omisiones. Una base temporal nueva aplicó V1, V2 y V3 correctamente; se verificaron `User.createDate`, `Income.dateTransaction`, los filtros y ordenación por fecha y los esquemas OpenAPI. También se comprobó V3 sobre una tabla con la columna anterior: la fecha almacenada y el índice se conservaron, y repetir V3 sobre una tabla ya renombrada no produjo cambios. La instancia temporal se detuvo al finalizar. Esta verificación no modificó la base habitual del usuario ni reconcilió historiales previos de Flyway.

## Adopción de la base local existente

El 1 de diciembre de 2026 se comprobó que la base local `finanzas`, accesible con el usuario `postgres`, ya contenía `users` e `incomes` con una estructura equivalente a V1 y sin historial de Flyway. Se guardó una copia previa, se registró un baseline en versión 1 y se aplicaron V2 y V3. Las tablas y sus datos se conservaron.

La inicialización del historial se realizó una sola vez, mediante opciones de arranque temporales. No se dejó `baseline-on-migrate` habilitado en la configuración del proyecto. Después se verificó un arranque normal sin esas opciones: Hibernate validó el esquema y Swagger/OpenAPI respondió HTTP 200. La API de verificación, ejecutada en el puerto 18080, se detuvo al finalizar. Puede ejecutarse `FinanzasApplication` desde IntelliJ con la configuración habitual y abrir `/swagger` en el puerto 8080.

Referencia: [baseline de una base existente en Flyway](https://documentation.red-gate.com/fd/baseline-277578867.html).

Fuentes técnicas: [Spring Boot 3.5](https://docs.spring.io/spring-boot/3.5/system-requirements.html), [compatibilidad springdoc](https://springdoc.org/v2/faq.html), [contrato de HexaRate](https://hexarate.paikama.co/).
