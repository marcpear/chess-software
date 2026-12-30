# Salas de ajedrez

Aplicación para jugar al ajedrez entre dos personas desde el navegador. Un jugador crea una sala y comparte su código; el otro se une y juegan en tiempo real. Las partidas quedan guardadas y se pueden volver a ver jugada a jugada.

Proyecto individual de Ingeniería del Software II (ULPGC).

El sistema tiene dos aplicaciones independientes:

- **`game-service`**: el backend. Coordina las salas, aplica las reglas y guarda las partidas.
- **`web-client`**: el frontend. Muestra el tablero y habla con el backend.

## Cómo ejecutarlo

**Requisitos:** JDK 25, un navegador actual y conexión a internet la primera vez, para descargar las dependencias. No hace falta instalar Maven ni una base de datos.

**1. Arrancar el backend.** En una terminal, desde la raíz del repositorio:

```powershell
cd game-service
.\mvnw.cmd compile exec:java
```

**2. Arrancar el frontend.** En otra terminal, también desde la raíz:

```powershell
cd web-client
.\mvnw.cmd compile exec:java
```

En Linux o macOS se usa `sh mvnw compile exec:java`.

**3. Jugar.** Abre `http://localhost:8081` en dos pestañas:

1. En la primera, escribe un nombre y pulsa **Crear sala**. Aparece el código.
2. En la segunda, escribe otro nombre y el código, y pulsa **Unirse**.
3. Para mover, haz clic en la pieza y después en la casilla de destino.

Cada jugador tiene 10 minutos para toda la partida.

Cada aplicación se para con `Ctrl+C`.

### Configuración

Se cambia con variables de entorno:

| Variable | Aplicación | Por defecto | Para qué sirve |
|---|---|---|---|
| `PORT` | `game-service` | `8080` | Puerto del backend |
| `DATA_DIR` | `game-service` | `games` | Carpeta donde se guardan las partidas |
| `WEB_PORT` | `web-client` | `8081` | Puerto de la web |

Por ejemplo, para guardar las partidas en otra carpeta:

```powershell
$env:DATA_DIR = "mis-partidas"
.\mvnw.cmd compile exec:java
```

- `DATA_DIR` se crea sola, dentro de la carpeta desde la que se arranca el backend.
- Si se cambia `PORT`, hay que poner el mismo puerto en `web-client/src/main/resources/public/js/config.js`.

### Dependencias

Maven las descarga automáticamente:

| Dependencia | Versión | Uso |
|---|---|---|
| Javalin | 7.2.4 | Servidor HTTP y WebSocket |
| Gson | 2.15.0 | Convertir a JSON y desde JSON |
| SLF4J Simple | 2.0.20 | Mensajes en la consola |
| JUnit | 5.13.4 | Tests de Java |

El frontend usa JavaScript sin librerías. Node.js solo hace falta para ejecutar sus tests.

## Capturas

**Crear una sala o unirse a ella**

![Formularios para crear una sala, unirse y ver una repetición](docs/images/sala.png)

**El tablero en juego, con el código de la sala y los relojes**

![Partida en juego entre Paco y José](docs/images/tablero.png)

**La repetición de una partida guardada**

![Repetición de una partida en la jugada 3 de 5](docs/images/repeticion.png)

## Cómo se conectan los jugadores

Con un **código de sala** de 6 caracteres. Quien crea la sala juega con blancas y comparte el código; quien se une juega con negras. No hace falta registrarse.

El código no usa `O`, `0`, `I` ni `1`, que se confunden al leerlos o dictarlos.

Durante la partida, cada jugador ve un aviso si su rival no está conectado.

## Idea propia: ver la repetición de una partida

Cualquier partida guardada se puede recorrer jugada a jugada, hacia delante y hacia atrás, escribiendo su código o desde la propia sala.

**Por qué encaja en el proyecto:**

- Da utilidad al registro de partidas: sirve para revisar cómo se ganó o se perdió.
- Aprovecha el diseño. Solo se guardan las jugadas, y a partir de ellas se puede calcular cualquier tablero. No ha hecho falta guardar nada más.
- Respeta el reparto de responsabilidades: el backend calcula los tableros y el frontend solo los muestra.

**Dónde está:** `Game` se puede recorrer posición a posición, `GET /rooms/{code}/positions` devuelve los tableros, y `replay.js` y `replayView.js` los enseñan.

## Arquitectura del sistema

```mermaid
flowchart LR
    ana["Navegador de Ana<br/>(frontend)"]
    bob["Navegador de Bob<br/>(frontend)"]
    web["web-client :8081<br/>sirve la página"]
    api["game-service :8080<br/>(backend)"]
    db[("Carpeta games<br/>un JSON por sala")]

    web -. HTML, CSS y JS .-> ana
    web -. HTML, CSS y JS .-> bob
    ana -- "HTTP: crear, mover..." --> api
    bob -- "HTTP: unirse, mover..." --> api
    api -- "WebSocket: sala actualizada" --> ana
    api -- "WebSocket: sala actualizada" --> bob
    api <--> db
```

| Responsabilidad | Frontend | Backend |
|---|---|---|
| Mostrar el tablero y recoger los clics | Sí | |
| Preguntar qué pieza se elige al coronar | Sí | |
| Decidir si una jugada es legal | | Sí |
| Saber de quién es el turno y quién ha ganado | Lo muestra | Lo decide |
| Saber quién está conectado | Lo muestra | Lo decide |
| Controlar el tiempo | Muestra la cuenta atrás | Lo decide |
| Guardar las partidas | | Sí |

El frontend nunca accede a los archivos de las partidas: todo pasa por el backend.

### Contrato de comunicación

| Ruta | Para qué sirve |
|---|---|
| `POST /rooms` | Crear una sala |
| `GET /rooms` | Listar las salas que esperan rival |
| `GET /rooms/{code}` | Consultar una partida |
| `GET /rooms/{code}/positions` | Obtener los tableros para la repetición |
| `POST /rooms/{code}/join` | Unirse a una sala |
| `POST /rooms/{code}/moves` | Mover |
| `POST /rooms/{code}/resign` | Abandonar |
| `POST /rooms/{code}/draw` | Ofrecer o aceptar tablas |
| `WS /ws/rooms/{code}?player={nombre}` | Recibir la sala cada vez que cambia o alguien se conecta o desconecta |

Los cuerpos JSON, las respuestas y los errores están en **[docs/contrato.md](docs/contrato.md)**.

## Arquitectura hexagonal del backend

```mermaid
flowchart TB
    entrada["Adaptador de entrada (HTTP)<br/>ChessServer, RoomController"]
    casos["Casos de uso<br/>CreateRoom, JoinRoom, MakeMove, Resign..."]
    dominio["Dominio y modelo<br/>MoveValidator, Referee, Room, Game"]
    puertos["Puertos de salida<br/>RoomRepository, RoomNotifier, RoomCodeGenerator"]
    salida["Adaptadores de salida<br/>JsonFileRoomRepository, WebSocketRoomNotifier,<br/>RandomRoomCodeGenerator"]

    entrada -- llama --> casos
    casos -- usa --> dominio
    casos -- usa --> puertos
    salida -- implementa --> puertos
```

El código está en `game-service/src/main/java/software/ulpgc/chess`:

| Paquete | Contenido | Clases principales |
|---|---|---|
| `architecture/model` | Los conceptos del juego | `Room`, `Player`, `Game`, `GameClock`, `Move`, `Position`, `Board` |
| `architecture/domain` | Las reglas | `MoveValidator`, `Rule`, `Referee`, `DrawDetector` |
| `architecture/usecases` | Lo que se puede hacer | `CreateRoom`, `JoinRoom`, `MakeMove`, `Resign`, `OfferDraw`, `GetRoom`, `ListWaitingRooms` |
| `architecture/ports` | Lo que la aplicación necesita de fuera | `RoomRepository`, `RoomNotifier`, `RoomCodeGenerator` |
| `infrastructure/adapters` | Tecnología concreta | `http`, `persistence`, `RandomRoomCodeGenerator` |
| `infrastructure/Main` | Crea los objetos y los conecta | `Main` |

- **`architecture` no depende de `infrastructure`**: no conoce HTTP, JSON ni archivos.
- **Los puertos de entrada son los propios casos de uso.** No tienen una interfaz aparte porque solo existiría una implementación de cada uno.
- **Cambiar de tecnología es escribir otro adaptador.** Para usar una base de datos SQL bastaría con otra clase que implemente `RoomRepository` y cambiar una línea de `Main`. Los tests ya sustituyen los archivos por `InMemoryRoomRepository`.
- **La hora se recibe desde fuera**, con un `java.time.Clock`. Así los tests comprueban que se agotan los 10 minutos sin tener que esperarlos.
- **Quién está conectado solo lo sabe el adaptador WebSocket.** No forma parte de la partida, así que no está en el modelo ni se guarda.

## Arquitectura hexagonal del frontend

```mermaid
flowchart TB
    entrada["Adaptador de entrada (interfaz)<br/>main.js y ui/"]
    casos["Casos de uso<br/>GameSession, Replay"]
    dominio["Dominio<br/>board.js, situation.js, clock.js"]
    puerto["Puerto de servicio<br/>createRoom, joinRoom, makeMove..."]
    salida["Adaptadores de comunicación<br/>HttpChessService, MockChessService"]

    entrada -- llama --> casos
    casos -- usa --> dominio
    casos -- usa --> puerto
    salida -- cumple --> puerto
```

El código está en `web-client/src/main/resources/public/js`:

| Carpeta | Contenido |
|---|---|
| `ui` | Pintar la página y recoger los clics |
| `application` | Casos de uso: `gameSession.js` (jugar) y `replay.js` (repetición) |
| `domain` | Leer el tablero, interpretar el final de la partida y dar formato al tiempo |
| `adapters` | Comunicación (`httpChessService.js`, `webSocketRoomWatcher.js`), doble de prueba (`mockChessService.js`) y sesión guardada (`savedSession.js`) |
| `main.js` | Crea los objetos y los conecta |

- **La interfaz no hace peticiones de red**: llama a `GameSession`, que usa el puerto de servicio.
- **JavaScript no tiene interfaces**, así que el puerto es el conjunto de métodos que debe tener un servicio. `chessServicePort.test.mjs` comprueba que los dos adaptadores los cumplen.
- **El adaptador se puede sustituir**: `http://localhost:8081/?mock` abre la web con `MockChessService`, sin backend.

## Modelo de datos

| Concepto | Datos |
|---|---|
| **Usuario** (`Player`) | Nombre |
| **Sala** (`Room`) | Código, jugador con blancas, jugador con negras, partida, fecha de creación, quién ha abandonado, tablas ofrecidas o aceptadas y reloj |
| **Partida** (`Game`) | Lista de jugadas |
| **Reloj** (`GameClock`) | Hora de inicio y hora de cada jugada |
| **Movimiento** (`Move`) | Casilla de origen, casilla de destino y pieza elegida al coronar |

### Persistencia

Cada sala se guarda en un archivo JSON dentro de `DATA_DIR`, por ejemplo `games/K7Q2MX.json`:

```json
{
  "code": "K7Q2MX",
  "white": "ana",
  "black": "bob",
  "createdAt": "2026-12-30T14:10:55Z",
  "moves": [
    { "from": "e2", "to": "e4" }
  ],
  "resigned": "bob",
  "drawAgreed": false,
  "clock": ["2026-12-30T14:11:20Z", "2026-12-30T14:11:35Z"]
}
```

- **Solo se guarda lo que no se puede calcular.** El tablero, el turno y el jaque mate salen de las jugadas, así que no pueden contradecirse con ellas. Un abandono o un acuerdo no se ven en el tablero, y por eso sí se guardan.
- **Del reloj se guardan las horas, no el tiempo restante**: la de inicio y la de cada jugada. Al consultar la sala se calcula cuánto le queda a cada uno, así que una partida abandonada termina por tiempo sin necesidad de un proceso que la vigile.
- **Por qué archivos y no una base de datos SQL:** cada sala se guarda y se lee entera por su código. Un archivo por sala es suficiente, no obliga a instalar nada y se puede leer a simple vista.
- **Se guarda después de cada cambio**, así que las partidas sobreviven a un reinicio del backend.
- **La carpeta `games` no se sube al repositorio.**

## Reglas de ajedrez

El backend valida todas las jugadas:

- Movimiento y captura de cada pieza.
- Enroque corto y largo, captura al paso y coronación con elección de pieza.
- No se puede dejar al propio rey en jaque.
- Jaque, jaque mate y rey ahogado.
- Tablas por repetición, por 50 jugadas sin capturas ni avances de peón, por falta de piezas y de mutuo acuerdo.
- Abandono.
- Derrota al agotar los 10 minutos.

## Verificación

### Pruebas automatizadas

| Qué | Comando | Resultado |
|---|---|---|
| Backend | `.\mvnw.cmd test`, desde `game-service` | 109 tests correctos |
| Frontend | `node --test "src/test/js/*.test.mjs"`, desde `web-client` (con Node.js 24) | 39 tests correctos |

| Qué se comprueba | Test |
|---|---|
| Dos jugadores se unen a una sala y juegan por HTTP | `ChessServerTest` |
| Los avisos por WebSocket, también al conectarse y desconectarse | `ChessServerTest` |
| Las partidas se conservan tras un reinicio | `JsonFileRoomRepositoryTest` |
| Las reglas del ajedrez | `MoveValidatorTest`, `KingSafetyTest`, `EnPassantTest`, `PromotionTest`, `RefereeTest`, `DrawTest` |
| El reloj y la derrota por tiempo | `GameClockTest`, `EndGameTest`, `clock.test.mjs` |
| El frontend vuelve a conectarse si se corta la conexión | `webSocketRoomWatcher.test.mjs` |
| El servicio se puede sustituir por un doble de prueba | `chessServicePort.test.mjs` |

### Comprobaciones manuales

| Prueba | Resultado |
|---|---|
| Crear una sala y unirse desde otra pestaña | La primera pestaña muestra al rival sin recargar |
| Mover en una pestaña | La jugada aparece en la otra |
| Mover con el reloj en marcha | Se para el propio reloj y empieza a correr el del rival |
| Dejar que se agote el tiempo | «Tiempo agotado» y el nombre del ganador en las dos pestañas |
| Cerrar la pestaña de un jugador | El rival ve que no está conectado |
| Intentar una jugada ilegal | «Esa jugada no está permitida» |
| Unirse con un código que no existe | «Esa sala no existe» |
| Unirse a una sala con dos jugadores | «La sala está llena o la partida ya ha terminado» |
| Mover con el backend parado | «No se puede conectar con el servidor» |
| Reiniciar el backend y pulsar **Actualizar** | La partida continúa donde estaba |
| Ver la repetición de una partida terminada | Se recorren todas las jugadas y se muestra el resultado |

### Respuestas a peticiones incorrectas

| Petición | Respuesta |
|---|---|
| Mover de `e7` a `e3` | `422` `{"error": "Illegal move: e7-e3"}` |
| Mover sin tener el turno | `403` `{"error": "ana cannot move now"}` |
| Consultar una sala que no existe | `404` `{"error": "Room NOPE does not exist"}` |
| Crear una sala sin nombre | `400` `{"error": "Player name is required"}` |

## Límites conocidos

- **Usuarios:** no hay contraseñas. Quien conozca el código de una sala y el nombre de un jugador puede actuar en su lugar.
- **Reglas:** las tablas por repetición y por 50 jugadas se aplican solas. En el reglamento, un jugador tiene que reclamarlas.
- **Tiempo:** son siempre 10 minutos por jugador, sin poder elegirlo. Quien agota su tiempo pierde, aunque en el reglamento serían tablas si al rival no le quedan piezas para dar mate. Las partidas guardadas antes de añadir el reloj no lo tienen.
- **Desconexiones:** si se cierra la pestaña, el rival lo ve al momento. Si se corta la red de golpe, el aviso puede tardar. Quien cierra la pestaña no puede volver a entrar en su partida desde una nueva.
- **Salas disponibles:** el backend ofrece la lista de salas en espera, pero la web todavía no la muestra. Hay que conocer el código.
- **Concurrencia:** el backend atiende las peticiones de una en una para que dos jugadas no se pisen. Es suficiente para pocas partidas, pero solo funciona con un único servidor.
- **Persistencia:** para listar las salas en espera se leen todos los archivos, lo que sería lento con miles de partidas.