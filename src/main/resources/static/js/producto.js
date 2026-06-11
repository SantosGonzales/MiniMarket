// producto.js

document.addEventListener("DOMContentLoaded", () => {

    const inputImagen =
        document.getElementById("archivoImagen");

    const preview =
        document.getElementById("previewImagenes");

    // ===== VALIDAR EXISTENCIA =====

    if (!inputImagen || !preview) {
        return;
    }

    // ===== ARRAY GLOBAL =====

    let archivosAcumulados = [];

    // ===== CHANGE INPUT =====

    inputImagen.addEventListener("change", (event) => {

        const nuevos =
            Array.from(event.target.files);

        // ===== VALIDAR PESO =====

        const LIMITE_MB = 10;

        const LIMITE_BYTES =
            LIMITE_MB * 1024 * 1024;

        for (const file of nuevos) {

            if (file.size > LIMITE_BYTES) {

                alert(
                    `La imagen "${file.name}" supera el límite de ${LIMITE_MB}MB`
                );

                inputImagen.value = "";

                return;
            }
        }

        // ===== VALIDAR CANTIDAD =====

        const MAX_IMAGENES = 10;

        if (
            (archivosAcumulados.length + nuevos.length)
            > MAX_IMAGENES
        ) {

            alert(
                `Solo puedes subir máximo ${MAX_IMAGENES} imágenes`
            );

            inputImagen.value = "";

            return;
        }

        // ===== AGREGAR NUEVAS =====

        archivosAcumulados.push(...nuevos);

        renderizarPreview();

    });

    // ===== RENDERIZAR PREVIEW =====

    function renderizarPreview() {

        preview.innerHTML = "";

        const dataTransfer =
            new DataTransfer();

        archivosAcumulados.forEach((file, index) => {

            dataTransfer.items.add(file);

            const reader =
                new FileReader();

            reader.onload = (e) => {

                // ===== ITEM =====

                const item =
                    document.createElement("div");

                item.className =
                    "preview-item";

                // ===== HTML =====

                item.innerHTML = `

                    <img src="${e.target.result}"
                         alt="preview">

                    <button type="button"
                            class="btn-remove-preview btn-remove"
                            data-index="${index}">

                        <i class="bi bi-x-lg"></i>

                    </button>

                `;

                preview.appendChild(item);

            };

            reader.readAsDataURL(file);

        });

        // ===== ACTUALIZAR INPUT =====

        inputImagen.files =
            dataTransfer.files;

    }

    // ===== ELIMINAR PREVIEW =====

    preview.addEventListener("click", (e) => {

        const boton =
            e.target.closest(".btn-remove");

        if (!boton) {
            return;
        }

        const index =
            boton.getAttribute("data-index");

        archivosAcumulados.splice(index, 1);

        renderizarPreview();

    });

    // ===== ALERTA ELIMINAR IMAGEN =====

    alertaEliminar(
        ".btnEliminarImagen",
        "imagen",
        "/productos/imagen/eliminar"
    );

    // ===== ALERTA ELIMINAR PRODUCTO =====

    alertaEliminar(
        ".btnEliminarProducto",
        "producto",
        "/productos/eliminar"
    );

});

