import {HttpChessService} from "./adapters/httpChessService.js";
import {MockChessService} from "./adapters/mockChessService.js";
import {savedSession} from "./adapters/savedSession.js";
import {WebSocketRoomWatcher} from "./adapters/webSocketRoomWatcher.js";
import {GameSession} from "./application/gameSession.js";
import {Replay} from "./application/replay.js";
import {BACKEND_URL} from "./config.js";
import {onSquareClick} from "./ui/boardView.js";
import {renderClocks} from "./ui/clockView.js";
import {ask} from "./ui/dialogView.js";
import {onLobbySubmit} from "./ui/lobbyView.js";
import {onReplayControls, renderReplay} from "./ui/replayView.js";
import {renderRoom} from "./ui/roomView.js";

const CLOCK_TICK_MS = 250;

const useMock = new URLSearchParams(window.location.search).has("mock");
const service = useMock ? new MockChessService() : new HttpChessService(BACKEND_URL);
const watcher = useMock ? service : new WebSocketRoomWatcher(BACKEND_URL);
const session = new GameSession(service, () => ask(document.querySelector("#promotion")));
let stopWatching;
let replay;

const lobby = document.querySelector("#lobby");
const room = document.querySelector("#room");
const replaySection = document.querySelector("#replay");
const clocks = document.querySelector("#clocks");
const error = document.querySelector("#error");

onLobbySubmit(lobby, {
    create: player => run(() => enter(session.create(player))),
    join: (code, player) => run(() => enter(session.join(code, player))),
    replay: code => run(() => openReplay(code))
});
onSquareClick(document.querySelector("#board"), square => run(() => session.clickSquare(square)));
document.querySelector("#refresh").addEventListener("click", () => run(() => session.refresh()));
document.querySelector("#replay-room").addEventListener("click", () => run(() => openReplay(session.room.code)));
onReplayControls(replaySection, {
    goTo: step => run(() => replay.goTo(step)),
    move: steps => run(() => replay.goTo(replay.step + steps)),
    close: () => run(() => replay = undefined)
});
document.querySelector("#draw").addEventListener("click", () => run(() => session.offerDraw()));
document.querySelector("#resign").addEventListener("click", () => run(resign));
document.querySelector("#leave").addEventListener("click", () => run(leave));

const saved = savedSession.load();
if (saved) run(() => enter(session.resume(saved.code, saved.player)));
tick();

async function enter(entering) {
    await entering;
    savedSession.save(session.room.code, session.player);
    stopWatching = watcher.watch(session.room.code, session.player, changedRoom => {
        session.update(changedRoom);
        render();
    });
}

async function tick() {
    if (session.room) {
        if (session.isTimeUp) await run(() => session.refresh());
        else renderClocks(clocks, session);
    }
    setTimeout(tick, CLOCK_TICK_MS);
}

async function openReplay(code) {
    replay = await Replay.load(service, code);
}

async function resign() {
    if (await ask(document.querySelector("#confirm-resign"))) await session.resign();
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
    lobby.hidden = isInRoom || replay !== undefined;
    room.hidden = !isInRoom || replay !== undefined;
    replaySection.hidden = replay === undefined;
    if (replay) renderReplay(replaySection, replay);
    else if (isInRoom) {
        renderRoom(room, session);
        renderClocks(clocks, session);
    }
}