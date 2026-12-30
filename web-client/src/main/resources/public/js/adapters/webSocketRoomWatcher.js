const RETRY_AFTER_MS = 2000;

export class WebSocketRoomWatcher {
    #baseUrl;
    #open;
    #retryAfter;

    constructor(baseUrl, open = url => new WebSocket(url), retryAfter = RETRY_AFTER_MS) {
        this.#baseUrl = baseUrl.replace(/^http/, "ws");
        this.#open = open;
        this.#retryAfter = retryAfter;
    }

    watch(code, player, onChange) {
        let socket;
        let retry;
        let stopped = false;
        const url = `${this.#baseUrl}/ws/rooms/${encodeURIComponent(code)}?player=${encodeURIComponent(player)}`;
        const connect = () => {
            socket = this.#open(url);
            socket.onmessage = ({data}) => {
                if (!stopped) onChange(JSON.parse(data));
            };
            socket.onclose = () => {
                if (!stopped) retry = setTimeout(connect, this.#retryAfter);
            };
        };
        connect();
        return () => {
            stopped = true;
            clearTimeout(retry);
            socket.close();
        };
    }
}