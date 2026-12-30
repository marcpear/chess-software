# Contrato de comunicación

El frontend (`web-client`) y el backend (`game-service`) solo se conocen a través de este contrato.

- **HTTP** sirve para pedir cosas: crear una sala, unirse, mover o consultar.
- **WebSocket** sirve para que el servidor avise a los navegadores de que la sala ha cambiado.

Dirección por defecto: `http://localhost:8080` y `ws://localhost:8080`. El puerto se cambia con la variable `PORT`.
Todos los cuerpos, las respuestas de estas rutas y los mensajes son JSON.

## Rutas HTTP

| Método y ruta | Para qué sirve | Cuerpo | Respuesta |
|---|---|---|---|
| `POST /rooms` | Crear una sala (juega con blancas) | `{"player"}` | `201` y la sala |
| `GET /rooms` | Listar las salas que esperan rival | — | `200` y una lista de salas |
| `GET /rooms/{code}` | Consultar una sala | — | `200` y la sala |
| `GET /rooms/{code}/positions` | Obtener los tableros para la repetición | — | `200` y una lista de tableros |
| `POST /rooms/{code}/join` | Unirse a una sala (juega con negras) | `{"player"}` | `200` y la sala |
| `POST /rooms/{code}/moves` | Hacer una jugada | `{"player", "from", "to", "promotion"}` | `200` y la sala |
| `POST /rooms/{code}/resign` | Abandonar | `{"player"}` | `200` y la sala |
| `POST /rooms/{code}/draw` | Ofrecer tablas, o aceptarlas si las ofreció el rival | `{"player"}` | `200` y la sala |

El código de la sala tiene 6 caracteres y distingue mayúsculas de minúsculas.

### Cuerpo de una jugada

```json
{"player": "ana", "from": "e2", "to": "e4"}
```

| Campo | Significado |
|---|---|
| `player` | Nombre del jugador que mueve |
| `from`, `to` | Casillas de origen y destino, de `a1` a `h8` |
| `promotion` | Opcional, solo al coronar: `q` dama, `r` torre, `b` alfil, `n` caballo. Si falta, dama |

El enroque se envía como el movimiento del rey (`e1` a `g1`), y la captura al paso como el movimiento del peón.

## La sala

Es la respuesta de casi todas las rutas y también el mensaje del WebSocket:

```json
{
  "code": "K7Q2MX",
  "status": "IN_PROGRESS",
  "white": "ana",
  "black": "bob",
  "turn": "bob",
  "situation": "NORMAL",
  "board": "rnbqkbnr/pppppppp/8/8/4P3/8/PPPP1PPP/RNBQKBNR",
  "moves": ["e2e4"],
  "createdAt": "2026-12-30T14:10:55Z",
  "connected": ["ana", "bob"],
  "clock": {"white": 585000, "black": 600000}
}
```

| Campo | Significado |
|---|---|
| `code` | Código que se comparte para unirse |
| `status` | `WAITING` (falta el rival) o `IN_PROGRESS` (ya hay dos jugadores) |
| `white`, `black` | Nombres de los jugadores |
| `turn` | Nombre del jugador al que le toca |
| `situation` | Situación de la partida (tabla siguiente) |
| `winner` | Nombre del ganador |
| `drawOffer` | Nombre del jugador que ha ofrecido tablas |
| `board` | Piezas en notación FEN: de la fila 8 a la 1, mayúsculas para blancas y números para casillas vacías |
| `moves` | Jugadas en orden: origen, destino y pieza de coronación si la hay (`a7b8n`) |
| `createdAt` | Fecha de creación en UTC (ISO 8601) |
| `connected` | Nombres de quienes están conectados ahora por WebSocket |
| `clock` | Milisegundos que le quedan a cada color en el momento de la respuesta |

`black`, `winner`, `drawOffer` y `clock` **no aparecen** mientras no tengan valor.

### El reloj

- Cada jugador tiene **10 minutos** para toda la partida. El reloj empieza cuando se une el rival y solo corre el del jugador que tiene el turno.
- El frontend descuenta el tiempo en pantalla a partir de `clock`. Al llegar a cero consulta la sala, porque **quien decide que el tiempo se ha agotado es el backend**.

### Valores de `situation`

| Valor | Significado | ¿Ha terminado? |
|---|---|---|
| `NORMAL` | Se puede seguir jugando | No |
| `CHECK` | Jaque al jugador que tiene el turno | No |
| `CHECKMATE` | Jaque mate | Sí, con `winner` |
| `RESIGNATION` | Un jugador ha abandonado | Sí, con `winner` |
| `TIMEOUT` | Al jugador que tiene el turno se le ha agotado el tiempo | Sí, con `winner` |
| `STALEMATE` | Tablas por rey ahogado | Sí |
| `INSUFFICIENT_MATERIAL` | Tablas por falta de piezas | Sí |
| `REPETITION` | Tablas por repetir tres veces la posición | Sí |
| `FIFTY_MOVES` | Tablas por 50 jugadas sin capturas ni avances de peón | Sí |
| `AGREEMENT` | Tablas de mutuo acuerdo | Sí |

El final de la partida lo indica `situation`: `status` sigue siendo `IN_PROGRESS`.

## La repetición

`GET /rooms/{code}/positions` devuelve el tablero inicial y uno más por cada jugada:

```json
[
  "rnbqkbnr/pppppppp/8/8/8/8/PPPPPPPP/RNBQKBNR",
  "rnbqkbnr/pppppppp/8/8/4P3/8/PPPP1PPP/RNBQKBNR"
]
```

## Errores

Los errores de la aplicación tienen un código HTTP y este cuerpo:

```json
{"error": "Illegal move: e7-e3"}
```

| Código | Cuándo | Ejemplo de `error` |
|---|---|---|
| `400` | Faltan datos o no son válidos | `Player name is required`, `Invalid square: z9` |
| `400` | Unirse a la propia sala | `You cannot join your own room` |
| `403` | Mover sin tener el turno | `ana cannot move now` |
| `403` | Abandonar u ofrecer tablas sin jugar en la sala | `carla does not play in this room` |
| `404` | La sala no existe | `Room NOPE does not exist` |
| `409` | La sala está llena | `Room K7Q2MX is full` |
| `409` | La partida no ha empezado o ya ha terminado | `The game has not started yet`, `The game is over` |
| `422` | La jugada incumple las reglas | `Illegal move: e7-e3` |

El frontend elige el mensaje que ve el usuario según el código HTTP, no según el texto de `error`.

## WebSocket

`WS /ws/rooms/{code}?player={nombre}`

`player` indica quién se conecta. Sin él también se reciben los avisos, pero no se aparece en `connected`.

| Momento | Qué ocurre |
|---|---|
| Al conectarse un navegador | El servidor envía la sala actual a todos los conectados a ella, también al nuevo |
| Al desconectarse un navegador | El servidor envía la sala actualizada a los que quedan |
| Al unirse el rival, mover, abandonar u ofrecer o aceptar tablas | El servidor envía la sala actualizada a todos los conectados a ella |
| Si la sala no existe | El servidor cierra la conexión con el código `1011` |
| Si se corta la conexión | El frontend vuelve a conectarse a los 2 segundos y recibe la sala actual |

- Hay un solo tipo de mensaje: **la sala completa**, con el mismo formato que en HTTP. Por eso, quien se pierde un aviso se pone al día con el siguiente.
- Cuando se agota el tiempo no se envía ningún aviso: cada navegador lo descubre al llegar su cuenta a cero.
- El canal va solo del servidor al navegador. Las jugadas se envían siempre por HTTP.

## Ejemplo de una partida

| Paso | Ana | Bob | Aviso por WebSocket |
|---|---|---|---|
| 1 | `POST /rooms` y recibe el código | | |
| 2 | Se conecta a `/ws/rooms/K7Q2MX?player=ana` | | Ana recibe la sala en `WAITING` |
| 3 | | `POST /rooms/K7Q2MX/join` | Ana recibe la sala en `IN_PROGRESS` |
| 4 | | Se conecta a `/ws/rooms/K7Q2MX?player=bob` | Los dos reciben la sala, con ambos en `connected` |
| 5 | `POST /rooms/K7Q2MX/moves` | | Los dos reciben la jugada |

## Dónde está en el código

| Parte del contrato | Backend | Frontend |
|---|---|---|
| Rutas y errores | `ChessServer` | `httpChessService.js` |
| Cuerpos de las peticiones | `RoomController` | `httpChessService.js` |
| Formato de la sala | `RoomResponse` | `roomView.js`, `clockView.js` |
| WebSocket | `WebSocketRoomNotifier` | `webSocketRoomWatcher.js` |

`ChessServerTest` comprueba el contrato en el backend.