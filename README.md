# Policy Management API

API REST para gestionar ciclo de vida de polizas (emision, consulta, endosos, renovacion y consulta por estado) usando Java 17 + Spring Boot 3.

## Arquitectura elegida

Se usa arquitectura por capas:

- `domain`: enums, excepciones y servicios de dominio (calculo de prima y numeracion de poliza).
- `application`: casos de uso y reglas de negocio en `PolicyService`, DTOs de entrada/salida.
- `infrastructure`: persistencia JPA (entidades y repositorios).
- `interfaces`: controladores REST, mapeo y manejo global de errores.

Esta separacion facilita pruebas, mantenibilidad y extension de reglas.

## Requisitos implementados

- RF-01 Emision de poliza con numero autogenerado `POL-YYYYMMDD-NNNN`.
- RF-02 Consulta de poliza por numero con endosos aplicados.
- RF-03 Registro de endosos (`AUMENTO_SUMA`, `CAMBIO_BENEFICIARIO`, `EXCLUSION_COBERTURA`).
- RF-04 Renovacion de poliza (proxima a vencer y renovacion tardia hasta 90 dias).
- RF-05 Consulta de polizas por estado con paginacion.

Reglas RN-01 a RN-04 implementadas:

- Calculo de prima mensual por factores de cobertura y edad.
- Restricciones de emision por edad, suma minima, maximo para `VIDA_BASICA` en COP y limite de 3 polizas activas por documento.
- Transiciones de estado y estados validos.
- Validaciones de endosos: solo en `ACTIVA`, `AUMENTO_SUMA` creciente y maximo 5 del mismo tipo.

## Endpoints principales

- `POST /api/policies`
- `GET /api/policies/{policyNumber}`
- `POST /api/policies/{policyNumber}/endorsements`
- `POST /api/policies/{policyNumber}/renew`
- `PATCH /api/policies/{policyNumber}/cancel`
- `GET /api/policies?state=ACTIVA&page=0&size=10`

## Ejecucion local

> El proyecto usa H2 en memoria por defecto (`application.yml`).
> Requiere Java 17+ con `JAVA_HOME` configurado.

```powershell
Set-Location "C:\Poryecto_Ceiba\policy-management"
.\mvnw.cmd spring-boot:run
```

Si necesitas configurar `JAVA_HOME` solo para la sesion actual de PowerShell:

```powershell
$env:JAVA_HOME="C:\Program Files\Java\jdk-17"
```

## Ejecutar pruebas

```powershell
Set-Location "C:\Poryecto_Ceiba\policy-management"
.\mvnw.cmd test
```

## Supuestos documentados

- Para `VIDA_BASICA`, el tope de suma asegurada se valida cuando la moneda es COP.
- En `AUMENTO_SUMA`, la prima se recalcula con la edad al momento del endoso.
- Renovacion extiende vigencia tomando como base la fecha de fin anterior.

## Casos borde cubiertos en tests

- Emision para edad 71 (rechazo).
- Emision de cuarta poliza activa para mismo documento (rechazo).
- Endoso `AUMENTO_SUMA` con valor menor al actual (rechazo).
- Renovacion de poliza cancelada (rechazo).

