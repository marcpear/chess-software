const KEY = "chess-session";

export const savedSession = {
    load: () => JSON.parse(sessionStorage.getItem(KEY)),
    save: (code, player) => sessionStorage.setItem(KEY, JSON.stringify({code, player})),
    clear: () => sessionStorage.removeItem(KEY)
};