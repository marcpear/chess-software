export function choosePromotion(dialog) {
    dialog.returnValue = "";
    dialog.showModal();
    return new Promise(resolve =>
        dialog.addEventListener("close", () => resolve(dialog.returnValue), {once: true}));
}