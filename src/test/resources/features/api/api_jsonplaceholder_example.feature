@api @apiOnly @example
Feature: Validacion de servicio API de ejemplo

  Scenario: Consultar un recurso por API sin abrir navegador
    Given el servicio API base esta configurado
    When envio una solicitud API GET a "/posts/1"
    Then la respuesta API debe tener codigo 200
    And el campo JSON "id" de la respuesta API debe ser "1"
    And guardo el campo JSON "userId" de la respuesta API como "usuarioApi"
