const STARTING_BOARD = "rnbqkbnr/pppppppp/8/8/8/8/PPPPPPPP/RNBQKBNR";

export class MockChessService {
    #rooms = new Map();

    async createRoom(player) {
        const code = `MOCK${this.#rooms.size + 1}`;
        return this.#save({code, status: "WAITING", white: player, turn: player, board: STARTING_BOARD, moves: []});
    }

    async joinRoom(code, player) {
        const room = await this.getRoom(code);
        if (room.black) throw new Error("La sala está llena");
        return this.#save({...room, status: "IN_PROGRESS", black: player});
    }

    async getRoom(code) {
        if (!this.#rooms.has(code)) throw new Error("Esa sala no existe");
        return this.#rooms.get(code);
    }

    #save(room) {
        this.#rooms.set(room.code, room);
        return room;
    }
}