export class Replay {
    #room;
    #boards;
    #step = 0;

    constructor(room, boards) {
        this.#room = room;
        this.#boards = boards;
    }

    static async load(service, code) {
        const roomCode = code.trim().toUpperCase();
        if (!roomCode) throw new Error("Escribe el código de la sala");
        return new Replay(await service.getRoom(roomCode), await service.getPositions(roomCode));
    }

    goTo(step) {
        this.#step = Math.max(0, Math.min(step, this.lastStep));
    }

    get room() {
        return this.#room;
    }

    get step() {
        return this.#step;
    }

    get lastStep() {
        return this.#boards.length - 1;
    }

    get board() {
        return this.#boards[this.#step];
    }

    get move() {
        return this.#room.moves[this.#step - 1] ?? "";
    }
}