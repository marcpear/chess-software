import {HttpChessService} from "./adapters/httpChessService.js";
import {MockChessService} from "./adapters/mockChessService.js";
import {savedSession} from "./adapters/savedSession.js";
import {WebSocketRoomWatcher} from "./adapters/webSocketRoomWatcher.js";
import {GameSession} from "./application/gameSession.js";
import {BACKEND_URL} from "./config.js";
import {onSquareClick} from "./ui/boardView.js";
import {onLobbySubmit} from "./ui/lobbyView.js";
import {renderRoom} from "./ui/roomView.js";

const useMock = new URLSearchParams(window.location.search).has("mock");
const service = useMock ? new MockChessService() : new HttpChessService(BACKEND_URL);
const watcher = useMock ? service : new WebSocketRoomWatcher(BACKEND_URL);
const session = new GameSession(service);
let stopWatching;

const lobby = document.querySelector("#lobby");
const room = document.querySelector("#room");
const error = document.querySelector("#error");

onLobbySubmit(lobby, {
    create: player => run(() => enter(session.create(player))),
    join: (code, player) => run(() => enter(session.join(code, player)))
});
onSquareClick(document.querySelector("#board"), square => run(() => session.clickSquare(square)));
document.querySelector("#refresh").addEventListener("click", () => run(() => session.refresh()));
document.querySelector("#leave").addEventListener("click", () => run(leave));

const saved = savedSession.load();
if (saved) run(() => enter(session.resume(saved.code, saved.player)));

async function enter(entering) {
    await entering;
    savedSession.save(session.room.code, session.player);
    stopWatching = watcher.watch(session.room.code, changedRoom => {
        session.update(changedRoom);
        render();
    });
}

function leave() {
    stopWatching();
    savedSession.clear();
    session.leave();
}

async function run(useCase) {
    error.textContent = "";
    try {
        await useCase();
    } catch (failure) {
        error.textContent = failure.message;
    }
    render();
}

function render() {
    const isInRoom = session.room !== undefined;
    lobby.hidden = isInRoom;
    room.hidden = !isInRoom;
    if (isInRoom) renderRoom(room, session);
}