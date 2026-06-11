document.addEventListener("DOMContentLoaded", () => {

    const form = document.getElementById("formCliente");

    const modalElement =
        document.getElementById("modalCliente");

    const inputId =
        document.getElementById("id");

    const inputNombres =
        document.getElementById("nombres");

    const inputApellidos =
        document.getElementById("apellidos");

    const inputRazonSocial =
        document.getElementById("razonSocial");

    const inputTipoDocumento =
        document.getElementById("tipoDocumento");

    const inputNumeroDocumento =
        document.getElementById("numeroDocumento");

    const inputTelefono =
        document.getElementById("telefono");

    const inputDireccion =
        document.getElementById("direccion");

    const inputCorreo =
        document.getElementById("correo");

    const selectEstado =
        document.getElementById("estado");

    const tituloModal =
        document.getElementById("tituloModal");

    const btnGuardar =
        document.getElementById("btnGuardar");

    const btnBuscarDocumento =
        document.getElementById("btnBuscarDocumento");

    const contenedorNombres =
        document.getElementById("contenedorNombres");

    const contenedorRazonSocial =
        document.getElementById("contenedorRazonSocial");

    const inputEstadoSunat =
        document.getElementById("estadoSunat");

    const inputCondicionSunat =
        document.getElementById("condicionSunat");

    // esto agrege

    window.cambiarCamposDocumento = function (){

        if(inputTipoDocumento.value === "RUC"){

            contenedorRazonSocial.style.display = "block";

            contenedorNombres.style.display = "none";

            document
                .getElementById("apellidos")
                .closest(".col-md-6")
                .style.display = "none";

        }else{

            contenedorRazonSocial.style.display = "none";

            contenedorNombres.style.display = "block";

            document
                .getElementById("apellidos")
                .closest(".col-md-6")
                .style.display = "block";
        }
    }

    // NUEVO CLIENTE

    window.nuevoCliente = () => {

        inputId.value = '';

        inputNombres.value = '';

        inputApellidos.value = '';

        inputRazonSocial.value = '';

        inputTipoDocumento.value = '';

        inputNumeroDocumento.value = '';

        inputTelefono.value = '';

        inputDireccion.value = '';

        inputCorreo.value = '';

        inputEstadoSunat.value = '';

        inputCondicionSunat.value = '';

        selectEstado.value = 'true';

        cambiarCamposDocumento();

        tituloModal.innerText =
            'Nuevo Cliente';

        btnGuardar.innerText =
            'Guardar Cliente';

        document
            .querySelectorAll(".is-invalid")
            .forEach(input => {
                input.classList.remove("is-invalid");
            });

    };

    // EDITAR CLIENTE

    window.editarCliente = (btn) => {

        const {
            id,
            nombres,
            apellidos,
            razonsocial,
            tipodocumento,
            numerodocumento,
            telefono,
            direccion,
            correo,
            estado
        } = btn.dataset;

        inputId.value = id || '';

        inputNombres.value = nombres || '';

        inputApellidos.value = apellidos || '';

        inputRazonSocial.value =
            razonsocial || '';

        inputTipoDocumento.value =
            tipodocumento || '';

        inputNumeroDocumento.value =
            numerodocumento || '';

        inputTelefono.value = telefono || '';

        inputDireccion.value = direccion || '';

        inputCorreo.value = correo || '';

        selectEstado.value = estado || 'true';

        cambiarCamposDocumento();

        tituloModal.innerText =
            'Editar Cliente';

        btnGuardar.innerText =
            'Actualizar Cliente';

        document
            .querySelectorAll(".is-invalid")
            .forEach(input => {
                input.classList.remove("is-invalid");
            });

    };

    // VALIDAR DOCUMENTO SEGUN TIPO

    inputNumeroDocumento.addEventListener("input", function () {

        // SOLO NUMEROS

        this.value = this.value.replace(/\D/g, '');

        // DNI = 8 DIGITOS

        if (inputTipoDocumento.value === "DNI") {

            this.maxLength = 8;

            if (this.value.length > 8) {

                this.value = this.value.substring(0, 8);

            }

        }

        // RUC = 11 DIGITOS

        if (inputTipoDocumento.value === "RUC") {

            this.maxLength = 11;

            if (this.value.length > 11) {

                this.value = this.value.substring(0, 11);

            }

        }

    });

    inputTipoDocumento.addEventListener("change", () => {

        inputNumeroDocumento.value = '';

        cambiarCamposDocumento();

    });

    // SOLO NUMEROS EN TELEFONO

    inputTelefono.addEventListener("input", function () {

        this.value =
            this.value.replace(/\D/g, '');

    });

    //avisos para implementar api

    btnBuscarDocumento.addEventListener("click", async () => {

        const tipo =
            inputTipoDocumento.value;

        const numero =
            inputNumeroDocumento.value;

        if(!tipo){

            Swal.fire(
                "Aviso",
                "Seleccione un tipo de documento",
                "warning"
            );

            return;
        }

        if(tipo === "DNI" && numero.length !== 8){

            Swal.fire(
                "Aviso",
                "El DNI debe tener 8 dígitos",
                "warning"
            );

            return;
        }

        if(tipo === "RUC" && numero.length !== 11){

            Swal.fire(
                "Aviso",
                "El RUC debe tener 11 dígitos",
                "warning"
            );

            return;
        }

        try{

            const response =
                await fetch(
                    `/clientes/buscar-documento?tipo=${tipo}&numero=${numero}`
                );

            const data =
                await response.json();

            // SI YA EXISTE EN BD

            if(data.id){

                if(data.tipoDocumento === "DNI"){

                    inputNombres.value =
                        data.nombres || "";

                    inputApellidos.value =
                        data.apellidos || "";

                }

                if(data.tipoDocumento === "RUC"){

                    inputRazonSocial.value =
                        data.razonSocial || "";

                }

                inputTelefono.value =
                    data.telefono || "";

                inputDireccion.value =
                    data.direccion || "";

                inputCorreo.value =
                    data.correo || "";

                Swal.fire(
                    "Encontrado",
                    "Datos recuperados desde la base de datos",
                    "success"
                );

                return;
            }

            // DATOS DEVUELTOS POR MIAPI

            if(data.success){

                if(tipo === "DNI"){

                    inputNombres.value =
                        data.datos.nombres || "";

                    inputApellidos.value =
                        (data.datos.ape_paterno || "") +
                        " " +
                        (data.datos.ape_materno || "");

                }

                if(tipo === "RUC"){

                    inputRazonSocial.value =
                        data.datos.razon_social || "";

                    if(data.datos.domiciliado){

                        inputDireccion.value =
                            data.datos.domiciliado.direccion || "";

                    }

                    inputEstadoSunat.value =
                        data.datos.estado || "";

                    inputCondicionSunat.value =
                        data.datos.condicion || "";

                }

                Swal.fire(
                    "Correcto",
                    "Datos encontrados",
                    "success"
                );

            }else{

                Swal.fire(
                    "Aviso",
                    "Documento no encontrado",
                    "warning"
                );

            }

        }catch(error){

            Swal.fire(
                "Error",
                "No se pudo consultar",
                "error"
            );
        }

    });

    // ALERTAS

    alertaConfirmacion(
        form,
        btnGuardar,
        'cliente'
    );

    alertaEliminar(
        ".btnEliminar",
        'cliente',
        '/clientes/eliminar'
    );

    limpiarModal(modalElement);

});