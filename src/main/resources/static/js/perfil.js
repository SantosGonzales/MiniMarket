// perfil.js
document.addEventListener("DOMContentLoaded", () => {

    const form = document.getElementById("formPerfil");
    const modalElement = document.getElementById("modalPerfil");

    const inputId = document.getElementById("id");
    const inputNombre = document.getElementById("nombre");
    const inputDescripcion = document.getElementById("descripcion");
    const selectEstado = document.getElementById("estado");

    const tituloModal = document.getElementById("tituloModal");
    const btnGuardar = document.getElementById("btnGuardar");

    // CHECKBOXES
    const dashboard = document.getElementById("dashboard");
    const usuarios = document.getElementById("usuarios");
    const perfiles = document.getElementById("perfiles");
    const categorias = document.getElementById("categorias");
    const productos = document.getElementById("productos");


    // LIMPIAR MODAL AL CERRAR
        // =========================
        modalElement.addEventListener('hidden.bs.modal', () => {
            form.reset(); // 🔥 IMPORTANTE

            inputId.value = '';
            inputNombre.value = '';
            inputDescripcion.value = '';

            selectEstado.value = 'true';

            dashboard.checked = false;
            usuarios.checked = false;
            perfiles.checked = false;
            categorias.checked = false;
            productos.checked = false;

            tituloModal.innerText = 'Nuevo Perfil';
            btnGuardar.innerText = 'Guardar Perfil';
        });



    // NUEVO PERFIL
    window.nuevoPerfil = () => {

        inputId.value = '';
        inputNombre.value = '';
        inputDescripcion.value = '';

        selectEstado.value = 'true';

        dashboard.checked = false;
        usuarios.checked = false;
        perfiles.checked = false;
        categorias.checked = false;
        productos.checked = false;

        tituloModal.innerText = 'Nuevo Perfil';

        btnGuardar.innerText = 'Guardar Perfil';
    };

    // EDITAR PERFIL
    window.editarPerfil = (btn) => {

        const data = btn.dataset;

        inputId.value = data.id || '';
        inputNombre.value = data.nombre || '';
        inputDescripcion.value = data.descripcion || '';
        selectEstado.value = data.estado || 'true';

        dashboard.checked = Boolean(data.dashboard === "true");
        usuarios.checked = Boolean(data.usuarios === "true");
        perfiles.checked = Boolean(data.perfiles === "true");
        categorias.checked = Boolean(data.categorias === "true");
        productos.checked = Boolean(data.productos === "true");

        tituloModal.innerText = 'Editar Perfil';
        btnGuardar.innerText = 'Actualizar Perfil';

        document.querySelectorAll(".is-invalid").forEach(input => {
            input.classList.remove("is-invalid");
        });
    };

    alertaConfirmacion(form, btnGuardar, 'perfil');

    alertaEliminar(
        ".btnEliminar",
        'perfil',
        '/perfiles/eliminar'
    );

    limpiarModal(modalElement);

});