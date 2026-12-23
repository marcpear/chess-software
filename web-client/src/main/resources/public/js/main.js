import {HttpChessService} from "./adapters/httpChessService.js";
import {MockChessService} from "./adapters/mockChessService.js";
import {GameSession} from "./application/gameSession.js";
import {BACKEND_URL} from "./config.js";
import {onLobbySubmit} from "./ui/lobbyView.js";
import {renderRoom} from "./ui/roomView.js";

const useMock = new URLSearchParams(window.location.search).has("mock");
const session = new GameSession(useMock ? new MockChessService() : new HttpChessService(BACKEND_URL));

const lobby = document.querySelector("#lobby");
const room = document.querySelector("#room");
const error = document.querySelector("#error");

onLobbySubmit(lobby, {
    create: player => run(() => session.create(player)),
    join: (code, player) => run(() => session.join(code, player))
});
document.querySelector("#refresh").addEventListener("click", () => run(() => session.refresh()));

async function run(useCase) {
    error.textContent = "";
    try {
        await useCase();
        lobby.hidden = true;
        renderRoom(room, session);
    } catch (failure) {
        error.textContent = failure.message;
    }
}