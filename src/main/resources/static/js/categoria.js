document.addEventListener("DOMContentLoaded", () => {
    //simplemente para ver si se craga el JS
    //alert("JS cargado correctamente");

    // ELEMENTOS DEL DOM
    const form = document.getElementById("formCategoria");
    const modalElement = document.getElementById("modalCategoria");
    const inputId = document.getElementById("id");
    const inputNombre = document.getElementById("nombre");
    const inputDescripcion = document.getElementById("descripcion");
    const selectEstado = document.getElementById("estado");
    const tituloModal = document.getElementById("tituloModal");
    const btnGuardar = document.getElementById("btnGuardar");

    // NUEVA CATEGORÍA
    window.nuevaCategoria = () => {

        // LIMPIAR FORMULARIO
        //form.reset();

        // LIMPIAR CAMPOS
        inputId.value = '';
        inputNombre.value = '';
        inputDescripcion.value = '';

        // LIMPIAR VALIDACIONES
        document.querySelectorAll(".is-invalid").forEach(input => {
            input.classList.remove("is-invalid");
        });

        // VALOR POR DEFECTO
        selectEstado.value = 'true';

        // CAMBIAR TEXTO DEL MODAL
        tituloModal.innerText = 'Nueva Categoría';
        btnGuardar.innerText = 'Guardar Categoría';
    };

    // EDITAR CATEGORÍA
    window.editarCategoria = (btn) => {

        const {
            id,
            nombre,
            descripcion,
            estado
        } = btn.dataset;

        // LLENAR FORMULARIO
        inputId.value = id || '';
        inputNombre.value = nombre || '';
        inputDescripcion.value = descripcion || '';
        selectEstado.value = estado || 'true';

        // CAMBIAR TEXTO DEL MODAL
        tituloModal.innerText = 'Editar Categoría';
        btnGuardar.innerText = 'Actualizar Categoría';

        // LIMPIAR VALIDACIONES
        document.querySelectorAll(".is-invalid").forEach(input => {
            input.classList.remove("is-invalid");
        });
    };

     // ALERTAS DE Confirmación de guardar/actualizar
     alertaConfirmacion(form, btnGuardar, 'categoría');

     // ALERTAS DE eliminar
     alertaEliminar(".btnEliminar", 'categoría', '/categorias/eliminar');

    // LIMPIEZA SEGURA DE LOS IMPUTS
    limpiarModal(modalElement);

});