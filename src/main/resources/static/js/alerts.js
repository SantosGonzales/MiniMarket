// alerts.js

// FUNCIÓN CONFIRMACIÓN DE GUARDAR / ACTUALIZAR
function alertaConfirmacion(form, btnGuardar, entidad = 'categoría') {
    if (!form || !btnGuardar) return;

    form.addEventListener("submit", function(event) {
       event.preventDefault(); // evita envío automático

        // VALIDAR FORMULARIO
        if (!form.checkValidity()) {

            form.reportValidity();

            return;
        }

        const accion = btnGuardar.innerText.includes("Actualizar") ? "actualizar" : "guardar";

        Swal.fire({
            title: '¡Confirmación!',
            text: `Vas a ${accion} la ${entidad}`,
            icon: 'success',
            showCancelButton: true,
            confirmButtonText: 'Sí',
            cancelButtonText: 'Cancelar'
        }).then((result) => {
            if (result.isConfirmed) {
                // ENVÍO REAL
                HTMLFormElement.prototype.submit.call(form);
            }
        });
    });
}

// QUITAR is-invalid CUANDO EL USUARIO ESCRIBA
document.querySelectorAll("input, select").forEach(input => {

    input.addEventListener("input", function () {

        this.classList.remove("is-invalid");

    });

    input.addEventListener("change", function () {

        this.classList.remove("is-invalid");

    });

});



// FUNCIÓN CONFIRMACIÓN DE ELIMINAR
function alertaEliminar(selectorBtns = ".btnEliminar", entidad = 'categoría', urlBase = '') {
    document.querySelectorAll(selectorBtns).forEach(btn => {
        btn.addEventListener("click", function(event) {
            event.preventDefault(); // opcional, por seguridad
            const id = btn.dataset.id;
            const nombre = btn.dataset.nombre;

            Swal.fire({
                title: `¿Eliminar "${nombre}"?`,
                text: "Esta acción no se puede deshacer",
                icon: 'warning',
                showCancelButton: true,
                confirmButtonText: 'Sí, eliminar',
                cancelButtonText: 'Cancelar'
            }).then((result) => {
                if (result.isConfirmed) {
                    // Redirigir a la URL de eliminación
                    window.location.href = `${urlBase}/${id}`;
                }
            });
        });
    });
}

// LIMPIEZA DE MODAL BOOTSTRAP GLOBAL
function limpiarModal(modalElement) {

    if (!modalElement) return;

    modalElement.addEventListener('hidden.bs.modal', () => {

        // ELIMINAR BACKDROP RESIDUAL
        document
            .querySelectorAll('.modal-backdrop')
            .forEach(backdrop => backdrop.remove());

        // RESTAURAR BODY
        document.body.classList.remove('modal-open');

        document.body.style.overflow = 'auto';

    });

}