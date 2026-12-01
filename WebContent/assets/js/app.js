"use strict";

// JavaScript chỉ bổ sung trình phát trailer; dữ liệu phim được xử lý ở Java MVC.
const trailerDialog = document.querySelector("#trailer-dialog");
if (trailerDialog && typeof trailerDialog.showModal === "function") {
    const player = document.querySelector("#trailer-player");
    const title = document.querySelector("#trailer-title");
    const external = document.querySelector("#trailer-external");
    document.querySelectorAll("[data-trailer]").forEach(link => {
        link.addEventListener("click", event => {
            const videoId = link.dataset.trailer;
            if (!/^[A-Za-z0-9_-]{11}$/.test(videoId)) return;
            event.preventDefault();
            title.textContent = "Trailer · " + link.dataset.title;
            external.href = "https://www.youtube.com/watch?v=" + videoId;
            const frame = document.createElement("iframe");
            frame.src = "https://www.youtube-nocookie.com/embed/" + videoId + "?autoplay=1&rel=0";
            frame.title = "Trailer " + link.dataset.title;
            frame.allow = "autoplay; encrypted-media; picture-in-picture; fullscreen";
            frame.allowFullscreen = true;
            frame.referrerPolicy = "strict-origin-when-cross-origin";
            player.replaceChildren(frame);
            trailerDialog.showModal();
        });
    });
    trailerDialog.querySelector("[data-close-dialog]").addEventListener("click", () => trailerDialog.close());
    trailerDialog.addEventListener("click", event => {
        if (event.target !== trailerDialog) return;
        const rect = trailerDialog.getBoundingClientRect();
        if (event.clientX < rect.left || event.clientX > rect.right || event.clientY < rect.top || event.clientY > rect.bottom) trailerDialog.close();
    });
    trailerDialog.addEventListener("close", () => player.replaceChildren());
}
