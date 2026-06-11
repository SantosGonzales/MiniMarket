document.addEventListener("DOMContentLoaded", () => {

    // =========================
    // ELEMENTOS DEL DOM
    // =========================
    const form = document.getElementById("formUsuario");
    const modalElement = document.getElementById("modalUsuario");

    const inputId = document.getElementById("id");
    const inputNombre = document.getElementById("nombre");
    const inputUsername = document.getElementById("username");
    const inputPassword = document.getElementById("password");
    const inputEmail = document.getElementById("email");

    const selectPerfil = document.getElementById("perfil");
    const selectEstado = document.getElementById("estado");

    const tituloModal = document.getElementById("tituloModal");
    const btnGuardar = document.getElementById("btnGuardar");


    // =========================
    // NUEVO USUARIO
    // =========================
    window.nuevoUsuario = () => {

        //aqui si funciono esa reset , en otro js no funcina
        // RESETEAR FORMULARIO COMPLETO
        form.reset();

        // LIMPIAR CAMPOS
        inputId.value = '';
        inputNombre.value = '';
        inputUsername.value = '';
        inputPassword.value = '';
        inputEmail.value = '';

        inputPassword.placeholder = '';

        // RESETEAR SELECTS
        selectPerfil.value = '';
        selectEstado.value = 'true';

        // CAMBIAR TEXTOS
        tituloModal.innerText = 'Nuevo Usuario';
        btnGuardar.innerText = 'Guardar Usuario';
    };


    // =========================
    // EDITAR USUARIO
    // =========================
    window.editarUsuario = (btn) => {
        console.log(btn.dataset);

        const {
            id,
            nombre,
            username,
            email,
            perfil,
            estado
        } = btn.dataset;

        // LLENAR FORMULARIO
        inputId.value = id || '';
        inputNombre.value = nombre || '';
        inputUsername.value = username || '';
        inputEmail.value = email || '';

        // PASSWORD VACÍO POR SEGURIDAD
        inputPassword.value = '';
        inputPassword.placeholder = "Dejar vacío para mantener contraseña";

        // SELECTS
        selectPerfil.value = perfil || '';
        selectEstado.value = estado || 'true';

        // CAMBIAR TEXTOS
        tituloModal.innerText = 'Editar Usuario';
        btnGuardar.innerText = 'Actualizar Usuario';
    };


    // =========================
    // ALERTA GUARDAR / ACTUALIZAR
    // =========================
    alertaConfirmacion(
        form,
        btnGuardar,
        'usuario'
    );


    // =========================
    // ALERTA ELIMINAR
    // =========================
    alertaEliminar(
        ".btnEliminar",
        'usuario',
        '/usuarios/eliminar'
    );


    // =========================
    // LIMPIEZA SEGURA DEL MODAL
    // =========================
    limpiarModal(modalElement);

});