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

const formLink = document.querySelector(".auth-link a");
if (formLink) {
    const content = formLink.closest(".auth-content");
    let fade;
    formLink.addEventListener("click", async event => {
        if (!content.animate || event.defaultPrevented || event.button !== 0 || event.ctrlKey || event.metaKey ||
            event.shiftKey || event.altKey || matchMedia("(prefers-reduced-motion: reduce)").matches) {
            return;
        }
        event.preventDefault();
        if (fade) return;
        fade = content.animate({ opacity: 0 }, { duration: 160, easing: "ease-in", fill: "forwards" });
        await fade.finished;
        location.assign(formLink.href);
    });
    // Restore the form when the browser reuses this page from its back/forward cache.
    window.addEventListener("pageshow", event => {
        if (!event.persisted) return;
        fade?.cancel();
        fade = null;
    });
}

for (const reveal of document.querySelectorAll(".reveal")) {
    const password = document.getElementById(reveal.getAttribute("aria-controls"));
    reveal.hidden = false;
    reveal.addEventListener("click", () => {
        const show = password.type === "password";
        password.type = show ? "text" : "password";
        reveal.setAttribute("aria-label", (show ? "Hide " : "Show ") + reveal.dataset.description);
    });
}

const confirmation = document.getElementById("confirmPassword");
if (confirmation) {
    const password = document.getElementById("password");
    const checkMatch = () => {
        const mismatch = confirmation.value && confirmation.value !== password.value;
        confirmation.setCustomValidity(mismatch ? "Passwords do not match. Please try again." : "");
    };
    password.addEventListener("input", checkMatch);
    confirmation.addEventListener("input", checkMatch);
}
