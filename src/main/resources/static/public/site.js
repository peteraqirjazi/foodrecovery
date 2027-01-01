const menu = document.querySelector(".menu");
if (menu) {
    const navigation = document.getElementById("navigation");
    const setOpen = open => {
        menu.setAttribute("aria-expanded", String(open));
        navigation.classList.toggle("open", open);
    };
    menu.hidden = false;
    navigation.classList.add("collapsible");
    menu.addEventListener("click", () => setOpen(!navigation.classList.contains("open")));
    navigation.addEventListener("click", () => setOpen(false));
    document.addEventListener("keydown", event => {
        if (event.key === "Escape" && navigation.classList.contains("open")) {
            setOpen(false);
            menu.focus();
        }
    });
}

const reveal = document.querySelector(".reveal");
if (reveal) {
    const password = document.getElementById("password");
    reveal.hidden = false;
    reveal.addEventListener("click", () => {
        const show = password.type === "password";
        password.type = show ? "text" : "password";
        reveal.setAttribute("aria-label", show ? "Hide password" : "Show password");
    });
}
