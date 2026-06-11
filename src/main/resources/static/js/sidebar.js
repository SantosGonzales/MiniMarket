// ahi un if que probablemnete genere error
const toggleBtn = document.getElementById("toggleBtn");
const sidebar = document.getElementById("sidebar");
const main = document.getElementById("main");

if (toggleBtn && sidebar && main) {

    toggleBtn.addEventListener("click", () => {

        if (window.innerWidth <= 992) {

            sidebar.classList.toggle("show");

        } else {

            sidebar.classList.toggle("hide");
            main.classList.toggle("full");

        }

    });

}