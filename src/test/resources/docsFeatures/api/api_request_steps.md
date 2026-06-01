# API requests para preparar datos de escenarios web

Esta estructura esta pensada para tu caso principal: un escenario web necesita datos de entrada que se generan antes con un flujo de API, por ejemplo `login -> cotizacion -> emision`, y la respuesta de `emision` devuelve el numero de poliza que luego se usa en la pantalla.

## Tags recomendados

- Usa `@api` en escenarios web que preparan datos por API y despues abren/navegan la web.
- Usa `@apiOnly` o `@api-only` solo para escenarios que prueban API sin navegador.
- No necesitas `@ui`: por defecto los escenarios siguen creando navegador; solo `@apiOnly` lo evita.

## Configuracion

- La URL base sale de `global.properties` por ambiente (`api.base.url.dev`, `api.base.url.qa`, `api.base.url.prod`).
- `api.timeout.ms` controla el timeout y `api.max.retries` reintenta errores transitorios de red soportados por Playwright.
- En CI puedes sobrescribir cualquier propiedad con `-Dapi.base.url.qa=...` o variable de entorno `API_BASE_URL_QA`.

## Flujo API en una tabla

La forma mas mantenible para preparar data es una sola tabla `genero datos con el flujo API:`. Cada fila ejecuta un endpoint y puede guardar valores JSON en `ScenarioContext` para que filas posteriores o pasos web los usen con `{nombreDato}`.

Columnas soportadas:

| columna | uso |
| --- | --- |
| `alias` | Nombre opcional para guardar la respuesta completa como `alias.response` y el body como `alias.body`. |
| `method` | Metodo HTTP: `GET`, `POST`, `PUT`, `PATCH`, `DELETE`, `HEAD`. |
| `endpoint` | Ruta relativa o absoluta. Puede usar placeholders, por ejemplo `/cotizaciones/{cotizacionId}`. |
| `body` | JSON inline. Puede usar placeholders como `{token}` o `{cotizacionId}`. |
| `headers` | Headers solo para esa fila en formato `Header=valor;Otro=valor`. Puede usar placeholders. |
| `status` | Codigo esperado. Si no coincide, el escenario falla mostrando el body. |
| `save` | Valores a guardar desde JSON en formato `clave=json.path;otraClave=data.id`. |

## Ejemplo: login, cotizacion y emision para obtener una poliza

```gherkin
@regresion @soat @api
Scenario: Descargar PDF usando una poliza generada por API
  Given el servicio API base esta configurado
  And genero datos con el flujo API:
    | alias      | method | endpoint       | headers                        | body                                                | status | save                              |
    | login      | POST   | /login         |                                | {"usuario":"WEBMASTER","password":"***"}     | 200    | token=access_token                |
    | cotizacion | POST   | /cotizaciones  | Authorization=Bearer {token}   | {"producto":"SOAT","placa":"ABC123"}         | 201    | cotizacionId=data.id              |
    | emision    | POST   | /emisiones     | Authorization=Bearer {token}   | {"cotizacionId":"{cotizacionId}"}               | 201    | numeroPoliza=data.numeroPoliza    |
  When desde la pagina Home selecciona el modulo Polizas
  And en la pagina Polizas selecciona la opcion Soat
  And en la pagina Soat selecciona la opcion Consulta documentos de Soat
  And en la pagina Documentos SOAT ingresa el numero de poliza "{numeroPoliza}" con estado activo
```

## Flujo paso a paso

Tambien puedes escribirlo paso a paso si necesitas bodies grandes en docstrings:

```gherkin
Given el servicio API base esta configurado
When envio una solicitud API POST a "/login" con body:
  """
  {"usuario":"WEBMASTER","password":"***"}
  """
Then la respuesta API debe tener codigo 200
And guardo el campo JSON "access_token" de la respuesta API como "token"
And agrego el header API "Authorization" con valor "Bearer {token}"
When envio una solicitud API POST a "/cotizaciones" con body:
  """
  {"producto":"SOAT","placa":"ABC123"}
  """
Then la respuesta API debe tener codigo 201
And guardo el campo JSON "data.id" de la respuesta API como "cotizacionId"
When envio una solicitud API POST a "/emisiones" con body:
  """
  {"cotizacionId":"{cotizacionId}"}
  """
Then la respuesta API debe tener codigo 201
And guardo el campo JSON "data.numeroPoliza" de la respuesta API como "numeroPoliza"
```

## Uso en pasos web

Los valores guardados se resuelven con placeholders `{clave}`. Por ejemplo, el step de SOAT ya resuelve:

```gherkin
And en la pagina Documentos SOAT ingresa el numero de poliza "{numeroPoliza}" con estado activo
```
