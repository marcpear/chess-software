const ERRORS = {
    400: "Datos incorrectos: revisa tu nombre y el código (no puedes unirte a tu propia sala)",
    403: "No es tu turno",
    404: "Esa sala no existe",
    409: "La sala está llena o la partida ya ha terminado",
    422: "Esa jugada no está permitida"
};

export class HttpChessService {
    #baseUrl;
    #fetch;

    constructor(baseUrl, fetchFunction = (...args) => fetch(...args)) {
        this.#baseUrl = baseUrl;
        this.#fetch = fetchFunction;
    }

    createRoom(player) {
        return this.#send("POST", "/rooms", {player});
    }

    joinRoom(code, player) {
        return this.#send("POST", `/rooms/${encodeURIComponent(code)}/join`, {player});
    }

    getRoom(code) {
        return this.#send("GET", `/rooms/${encodeURIComponent(code)}`);
    }

    getPositions(code) {
        return this.#send("GET", `/rooms/${encodeURIComponent(code)}/positions`);
    }

    makeMove(code, player, from, to, promotion) {
        return this.#send("POST", `/rooms/${encodeURIComponent(code)}/moves`, {player, from, to, promotion});
    }

    resign(code, player) {
        return this.#send("POST", `/rooms/${encodeURIComponent(code)}/resign`, {player});
    }

    offerDraw(code, player) {
        return this.#send("POST", `/rooms/${encodeURIComponent(code)}/draw`, {player});
    }

    async #send(method, path, body) {
        const response = await this.#request(method, path, body);
        if (!response.ok) throw new Error(ERRORS[response.status] ?? "El servidor ha fallado");
        return response.json();
    }

    async #request(method, path, body) {
        try {
            return await this.#fetch(this.#baseUrl + path, {method, body: JSON.stringify(body)});
        } catch {
            throw new Error("No se puede conectar con el servidor");
        }
    }
}