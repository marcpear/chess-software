export function onLobbySubmit(lobby, {create, join, replay}) {
    onSubmit(lobby.querySelector("#create-form"), ({player}) => create(player.trim()));
    onSubmit(lobby.querySelector("#join-form"), ({player, code}) => join(code, player.trim()));
    onSubmit(lobby.querySelector("#replay-form"), ({code}) => replay(code));
}

function onSubmit(form, action) {
    form.addEventListener("submit", event => {
        event.preventDefault();
        action(Object.fromEntries(new FormData(form)));
    });
}