export function onLobbySubmit(form, {create, join}) {
    const {player, code, join: joinButton} = form.elements;

    form.addEventListener("submit", event => {
        event.preventDefault();
        if (event.submitter === joinButton) join(code.value, player.value.trim());
        else create(player.value.trim());
    });

    code.addEventListener("keydown", event => {
        if (event.key !== "Enter") return;
        event.preventDefault();
        form.requestSubmit(joinButton);
    });
}