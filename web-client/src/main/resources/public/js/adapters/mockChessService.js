const STARTING_BOARD = "rnbqkbnr/pppppppp/8/8/8/8/PPPPPPPP/RNBQKBNR";

export class MockChessService {
    #rooms = new Map();

    async createRoom(player) {
        const code = `MOCK${this.#rooms.size + 1}`;
        return this.#save({code, status: "WAITING", white: player, turn: player, board: STARTING_BOARD, moves: [],
            connected: [player]});    }

    async joinRoom(code, player) {
        const room = await this.getRoom(code);
        if (room.black) throw new Error("La sala está llena");
        return this.#save({...room, status: "IN_PROGRESS", black: player, connected: [room.white, player]});
    }

    async getRoom(code) {
        if (!this.#rooms.has(code)) throw new Error("Esa sala no existe");
        return this.#rooms.get(code);
    }

    async getPositions(code) {
        const boards = [STARTING_BOARD];
        for (const move of (await this.getRoom(code)).moves)
            boards.push(movePiece(boards.at(-1), move.slice(0, 2), move.slice(2, 4), move[4]));
        return boards;
    }

    async makeMove(code, player, from, to, promotion = "") {
        const room = await this.getRoom(code);
        return this.#save({
            ...room,
            turn: player === room.white ? room.black : room.white,
            board: movePiece(room.board, from, to, promotion),
            moves: [...room.moves, from + to + promotion]
        });
    }
    async resign(code, player) {
        const room = await this.getRoom(code);
        const winner = player === room.white ? room.black : room.white;
        return this.#save({...room, situation: "RESIGNATION", winner});
    }

    async offerDraw(code, player) {
        const room = await this.getRoom(code);
        const isAccepted = room.drawOffer && room.drawOffer !== player;
        return this.#save(isAccepted ? {...room, situation: "AGREEMENT"} : {...room, drawOffer: player});
    }

    #save(room) {
        this.#rooms.set(room.code, room);
        return room;
    }

    watch() {
        return () => {};
    }
}

function movePiece(board, from, to, promotion) {
    const ranks = board.replace(/\d/g, empty => ".".repeat(empty)).split("/").map(rank => [...rank]);
    const [fromRank, fromFile] = positionOf(from);
    const [toRank, toFile] = positionOf(to);
    const piece = ranks[fromRank][fromFile];
    ranks[toRank][toFile] = promotion ? promoted(piece, promotion) : piece;
    ranks[fromRank][fromFile] = ".";
    return ranks.map(rank => rank.join("")).join("/").replace(/\.+/g, empty => empty.length);
}

function promoted(pawn, promotion) {
    return pawn === "P" ? promotion.toUpperCase() : promotion;
}

function positionOf(square) {
    return [8 - square[1], "abcdefgh".indexOf(square[0])];
}