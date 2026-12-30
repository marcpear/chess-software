import {timeText} from "../domain/clock.js";

export function renderClocks(container, session) {
    container.hidden = !session.hasClock;
    if (container.hidden) return;
    for (const color of ["white", "black"]) {
        const clock = container.querySelector(`#${color}-clock`);
        clock.textContent = `${session.room[color]} ${timeText(session.timeLeft(color))}`;
        clock.classList.toggle("running", session.room.turn === session.room[color]);
    }
}