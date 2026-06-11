    document.addEventListener("DOMContentLoaded", () => {

        let ventaActual = null;

        const detalleVenta =
            document.getElementById("detalleVenta");

        const totalVenta =
            document.getElementById("totalVenta");


        let productosVenta = [];

        const documentoCliente =
            document.getElementById(
                "documentoCliente"
            );

        if(documentoCliente){

            documentoCliente.addEventListener(
                "input",
                function(){

                    this.value =
                        this.value
                            .replace(/\D/g, "")
                            .substring(0,11);

                }
            );

        }



        // =====================================
        // BUSCADOR PRODUCTOS
        // =====================================

        const buscador =
            document.getElementById("buscarProducto");

        if(buscador){

            buscador.addEventListener("keyup", function(){

                const texto =
                    this.value.toLowerCase();

                document
                    .querySelectorAll("#tablaProductos tr")
                    .forEach(fila => {

                        fila.style.display =
                            fila.innerText
                                .toLowerCase()
                                .includes(texto)
                                ? ""
                                : "none";

                    });

            });

        }

        // =====================================
        // AGREGAR PRODUCTO
        // =====================================

        document
            .querySelectorAll(".btnAgregarProducto")
            .forEach(btn => {

                btn.addEventListener("click", () => {

                    const id = btn.dataset.id;
                    const nombre = btn.dataset.nombre;
                    const precio = parseFloat(btn.dataset.precio);
                    const stock = parseInt(btn.dataset.stock);
                    const imagen = btn.dataset.imagen;

                    const existe =
                        productosVenta.find(
                            p => p.id === id
                        );

                    if(existe){

                        existe.cantidad++;

                    }else{

                        productosVenta.push({

                            id,
                            nombre,
                            precio,
                            stock,
                            imagen,
                            cantidad: 1

                        });

                    }

                    renderizarDetalle();

                    const modalProductos =
                        bootstrap.Modal.getInstance(
                            document.getElementById("modalProductos")
                        );

                    modalProductos.hide();

                    const modalVenta =
                        new bootstrap.Modal(
                            document.getElementById("modalVenta")
                        );

                    modalVenta.show();

                });

            });

        // =====================================
        // RENDERIZAR DETALLE

        function renderizarDetalle(){

            detalleVenta.innerHTML = "";

            let total = 0;

            productosVenta.forEach((producto,index)=>{

                const subtotal =
                    producto.precio *
                    producto.cantidad;

                total += subtotal;

                detalleVenta.innerHTML += `

                    <tr>

                        <td>

                            ${
                                producto.imagen
                                ?
                                `<img src="/${producto.imagen}"
                                 class="img-producto">`
                                :
                                '-'
                            }

                        </td>

                        <td>

                            ${producto.nombre}

                        </td>

                        <td>

                            S/ ${producto.precio.toFixed(2)}

                        </td>

                        <td>

                            <input
                                type="number"
                                min="1"
                                max="${producto.stock}"
                                value="${producto.cantidad}"
                                class="form-control cantidadInput"
                                data-index="${index}">

                        </td>

                        <td>

                            S/ ${subtotal.toFixed(2)}

                        </td>

                        <td>

                            <button
                                type="button"
                                class="btn btn-danger btnEliminarFila"
                                data-index="${index}">

                                <i class="bi bi-trash"></i>

                            </button>

                        </td>

                        <!-- DATOS PARA SPRING -->

                        <input
                            type="hidden"
                            name="detalles[${index}].producto.id"
                            value="${producto.id}">

                        <input
                            type="hidden"
                            name="detalles[${index}].cantidad"
                            value="${producto.cantidad}">

                    </tr>

                `;

            });

            totalVenta.innerText =
                total.toFixed(2);

            actualizarCredito();

            eventosCantidad();

            eventosEliminar();

        }

        // =====================================
        // CAMBIAR CANTIDAD
        // =====================================

        function eventosCantidad(){

            document
                .querySelectorAll(".cantidadInput")
                .forEach(input => {

                    input.addEventListener(
                        "change",
                        () => {

                            const index =
                                input.dataset.index;

                            let cantidad =
                                parseInt(input.value);

                            const stock =
                                productosVenta[index].stock;

                            if(cantidad <= 0){

                                cantidad = 1;

                            }

                            if(cantidad > stock){

                                cantidad = stock;

                                Swal.fire(
                                    "Stock insuficiente",
                                    "No hay suficiente stock disponible",
                                    "warning"
                                );

                            }

                            productosVenta[index].cantidad =
                                cantidad;

                            renderizarDetalle();

                        }
                    );

                });

        }

        // =====================================
        // ELIMINAR PRODUCTO
        // =====================================

        function eventosEliminar(){

            document
                .querySelectorAll(".btnEliminarFila")
                .forEach(btn => {

                    btn.addEventListener("click", ()=>{

                        const index =
                            btn.dataset.index;

                        productosVenta.splice(index,1);

                        renderizarDetalle();

                    });

                });

        }

        // =====================================
        // BUSCAR CLIENTE
        // =====================================

        const btnBuscarCliente =
            document.getElementById(
                "btnBuscarCliente"
            );

        if(btnBuscarCliente){

            btnBuscarCliente.addEventListener(
                "click",
                async ()=>{

                    const documento =
                        document
                            .getElementById(
                                "documentoCliente"
                            )
                            .value;

                    if(!documento){

                        Swal.fire(
                            "Aviso",
                            "Ingrese un documento",
                            "warning"
                        );

                        return;
                    }

                    // VALIDAR QUE SOLO SEAN NÚMEROS

                    if(!/^\d+$/.test(documento)){

                        Swal.fire(
                            "Documento inválido",
                            "Solo se permiten números",
                            "warning"
                        );

                        return;
                    }

                    // VALIDAR LONGITUD

                    if(
                        documento.length !== 8 &&
                        documento.length !== 11
                    ){

                        Swal.fire(
                            "Documento inválido",
                            "El DNI debe tener 8 dígitos y el RUC 11 dígitos",
                            "warning"
                        );

                        return;
                    }

                    try{

                        let tipo = "";

                        if(documento.length === 8){

                            tipo = "DNI";

                        }

                        if(documento.length === 11){

                            tipo = "RUC";

                        }

                        const response =
                            await fetch(
                                `/clientes/buscar-documento?tipo=${tipo}&numero=${documento}`
                            );

                        const data =
                            await response.json();

                        if(data.numeroDocumento){

                            document.getElementById("clienteId").value =
                                data.id || "";

                                console.log("CLIENTE ID:", data.id);

                            if(data.tipoDocumento === "RUC"){

                                document.getElementById("nombreCliente").value =
                                    data.razonSocial || "";

                            }else{

                                document.getElementById("nombreCliente").value =
                                    (data.nombres || "") +
                                    " " +
                                    (data.apellidos || "");

                            }

                            document.getElementById("documentoCliente")
                                .readOnly = true;

                            document.getElementById("nombreCliente")
                                .readOnly = true;

                            document.getElementById("btnBuscarCliente")
                                .style.display = "none";

                            document.getElementById("btnCambiarCliente")
                                .style.display = "block";

                            Swal.fire(
                                "Correcto",
                                "Datos encontrados",
                                "success"
                            );

                        }else{

                            Swal.fire(
                                "Aviso",
                                "No se encontraron datos",
                                "warning"
                            );

                        }

                        if (tipo === "DNI" && (!data.nombres || !data.apellidos)) {
                            Swal.fire("Error", "DNI incompleto desde API", "error");
                            return;
                        }

                        if (tipo === "RUC" && !data.razonSocial) {
                            Swal.fire("Error", "RUC incompleto desde API", "error");
                            return;
                        }

                    }catch(e){

                        Swal.fire(
                            "Error",
                            "No se pudo buscar cliente",
                            "error"
                        );

                    }

                }
            );

        }

        // =====================================
        // CAMBIAR CLIENTE
        // =====================================

        const btnCambiarCliente =
            document.getElementById(
                "btnCambiarCliente"
            );

        if(btnCambiarCliente){

            btnCambiarCliente.addEventListener(
                "click",
                () => {

                    document
                        .getElementById("documentoCliente")
                        .readOnly = false;

                    document
                        .getElementById("documentoCliente")
                        .value = "";

                    document
                        .getElementById("nombreCliente")
                        .value = "";

                    document
                        .getElementById("clienteId")
                        .value = "";

                    document
                        .getElementById("btnBuscarCliente")
                        .style.display = "block";

                    document
                        .getElementById("btnCambiarCliente")
                        .style.display = "none";

                    document
                        .getElementById("documentoCliente")
                        .focus();

                }
            );

        }


        // =====================================
        // DETALLE VENTA
        // =====================================

        window.verDetalleVenta = async function(btn){

            const id = btn.dataset.id;

            try{

                const response =
                    await fetch(
                        `/ventas/detalle/${id}`
                    );

                const venta =
                    await response.json();

                document.getElementById(
                    "detalleNumeroVenta"
                ).innerText =
                    venta.numeroVenta || "-";



                document.getElementById(
                    "detalleClienteTexto"
                ).innerText =
                    venta.cliente
                        ? (
                            venta.cliente.razonSocial ||
                            venta.cliente.nombres + " " +
                            venta.cliente.apellidos
                          )
                        : "-";

                document.getElementById(
                    "detalleDocumento"
                ).innerText =
                    venta.cliente?.numeroDocumento || "-";

                document.getElementById(
                    "detalleCorreoTexto"
                ).innerText =
                    venta.cliente?.correo || "-";

                document.getElementById(
                    "detalleFechaTexto"
                ).innerText =
                    venta.fecha || "-";

                document.getElementById(
                    "detalleTipoPago"
                ).innerText =
                    venta.tipoPago || "-";

                document.getElementById(
                    "detalleEstadoVenta"
                ).innerText =
                    venta.estadoVenta || "-";


                const tbody =
                    document.getElementById(
                        "detalleVentaBody"
                    );

                const tbodyCuotas =
                    document.getElementById(
                        "detalleCuotasBody"
                    );

                tbodyCuotas.innerHTML = "";

                tbody.innerHTML = "";

                let total = 0;

                venta.detalles.forEach(detalle => {

                    const subtotal =
                        detalle.subtotal ??
                        (detalle.precioUnitario * detalle.cantidad);

                    total += subtotal;

                    tbody.innerHTML += `
                        <tr>
                            <td>${detalle.producto.nombre}</td>
                            <td>S/ ${detalle.precioUnitario.toFixed(2)}</td>
                            <td>${detalle.cantidad}</td>
                            <td>S/ ${subtotal.toFixed(2)}</td>
                        </tr>
                    `;

                });

                if(
                    venta.cuotas &&
                    venta.cuotas.length > 0
                ){

                    const pagadas =
                        venta.cuotas.filter(
                            c => c.estado === "PAGADA"
                        ).length;

                    document.getElementById(
                        "detalleProgresoCuotas"
                    ).innerText =
                        `${pagadas}/${venta.cuotas.length}`;

                    venta.cuotas.forEach(cuota => {

                        tbodyCuotas.innerHTML += `

                            <div class="col-md-6">

                                <div class="card bg-secondary border-0 h-100">

                                    <div class="card-header d-flex justify-content-between">

                                        <strong>

                                            Cuota ${cuota.numeroCuota}

                                        </strong>

                                        <span class="badge ${
                                            cuota.estado === "PAGADA"
                                                ? "bg-success"
                                                : cuota.estado === "VENCIDA"
                                                    ? "bg-danger"
                                                    : "bg-warning text-dark"
                                        }">

                                            ${cuota.estado}

                                        </span>

                                    </div>

                                    <div class="card-body">

                                        <p class="mb-2">

                                            <i class="bi bi-calendar-event"></i>

                                            <strong>Vence:</strong>

                                            ${cuota.fechaVencimiento}

                                        </p>

                                        <p class="mb-2">

                                            <i class="bi bi-cash"></i>

                                            <strong>Monto:</strong>

                                            S/ ${cuota.monto.toFixed(2)}

                                        </p>

                                        ${
                                            cuota.fechaPago
                                                ? `
                                                <p class="mb-2">

                                                    <i class="bi bi-check-circle"></i>

                                                    <strong>Pagada:</strong>

                                                    ${cuota.fechaPago}

                                                </p>

                                                <p class="mb-2">

                                                    <i class="bi bi-credit-card"></i>

                                                    <strong>Método:</strong>

                                                    ${cuota.formaPago || "-"}

                                                </p>
                                                `
                                                : ""
                                        }

                                        ${
                                            cuota.estado === "PENDIENTE"
                                                ? `
                                                <button
                                                    class="btn btn-success btn-sm btnPagarCuota"
                                                    data-id="${cuota.id}">

                                                    <i class="bi bi-cash-coin"></i>

                                                    Pagar cuota

                                                </button>
                                                `
                                                : ""
                                        }

                                    </div>

                                </div>

                            </div>

                        `;
                    });

                }else{

                    document.getElementById(
                        "detalleProgresoCuotas"
                    ).innerText = "0/0";

                    tbodyCuotas.innerHTML = `

                        <div class="col-12">

                            <div class="alert alert-secondary text-center mb-0">

                                Esta venta no tiene cuotas registradas.

                            </div>

                        </div>

                    `;
                }

                document.getElementById(
                    "detalleTotalVenta"
                ).innerText =
                    total.toFixed(2);

                document.getElementById(
                    "detalleDeuda"
                ).innerText =
                    (venta.deuda || 0).toFixed(2);

                document.getElementById(
                    "detalleProgreso"
                ).innerText =
                    venta.tipoPago === "CREDITO"
                        ? `${venta.cuotasPagadas}/${venta.numeroCuotas}`
                        : "N/A";

                const btnPagar =
                    document.getElementById(
                        "btnPagarVenta"
                    );

                if(
                    venta.estadoVenta === "PAGADA"
                ){

                    btnPagar.style.display =
                        "none";

                }else{

                    btnPagar.style.display =
                        "inline-block";

                    btnPagar.dataset.id =
                        venta.id;
                }

            }catch(error){

                console.error("ERROR DETALLE:", error);

                    Swal.fire(
                        "Error",
                        error.message,
                        "error"
                );

            }

        };

        // =====================================
        // ENVIAR COMPROBANTE
        // =====================================

        window.enviarComprobante =
            function(btn){

                document
                    .getElementById(
                        "correoDestino"
                    )
                    .value =
                    btn.dataset.correo;

            };

        // =====================================
        // ALERTA GUARDAR
        // =====================================

        const formVenta =
            document.getElementById(
                "formVenta"
            );

        const btnGuardarVenta =
            document.getElementById(
                "btnGuardarVenta"
            );

        // =====================================
        // CREDITO
        // =====================================

        const tipoPago =
            document.getElementById("tipoPago");

        const bloqueCredito =
            document.getElementById("bloqueCredito");

        const pagoInicial =
            document.getElementById("pagoInicial");

        const interes =
            document.getElementById("interes");

        const resumenTotalVenta =
            document.getElementById("resumenTotalVenta");

        const resumenPagoInicial =
            document.getElementById("resumenPagoInicial");

        const resumenDeudaInicial =
            document.getElementById("resumenDeudaInicial");

        const resumenInteres =
            document.getElementById("resumenInteres");

        const resumenMontoFinanciar =
            document.getElementById("resumenMontoFinanciar");

        const bloqueCreditoTotal =
            document.getElementById("bloqueCreditoTotal");

        const totalFinanciado =
            document.getElementById("totalFinanciado");

        const bloqueContado =
            document.getElementById("bloqueContado");

        const totalVentaCredito =
            document.getElementById("totalVentaCredito");

        const resumenCantidadCuotas =
            document.getElementById("resumenCantidadCuotas");

        const resumenMontoCuota =
            document.getElementById("resumenMontoCuota");

        const numeroCuotas =
            document.getElementById("numeroCuotas");

        const intervaloPago =
            document.getElementById("intervaloPago");

        const tbodyCronograma =
            document.getElementById("tbodyCronograma");

        if(tipoPago){

            tipoPago.addEventListener(
                "change",
                actualizarCredito
            );

            pagoInicial.addEventListener(
                "input",
                actualizarCredito
            );

            interes.addEventListener(
                "input",
                actualizarCredito
            );

            numeroCuotas.addEventListener(
                "input",
                actualizarCredito
            );

            intervaloPago.addEventListener(
                "change",
                actualizarCredito
            );

        }
        function actualizarCredito() {

        if (tipoPago.value !== "CREDITO") {

            bloqueCredito.style.display = "none";

            bloqueCreditoTotal.style.display = "none";

            bloqueContado.style.display = "block";

            return;
        }

        bloqueCredito.style.display = "block";

        let total =
            parseFloat(totalVenta.innerText) || 0;

        let inicial =
            parseFloat(pagoInicial.value) || 0;

        let porcentaje =
            parseFloat(interes.value) || 0;

        if (inicial < 0) {

            inicial = 0;

            pagoInicial.value = 0;
        }

        if (porcentaje < 0) {

            porcentaje = 0;

            interes.value = 0;
        }

        let cuotas =
            parseInt(numeroCuotas.value) || 1;

        let intervalo =
            parseInt(intervaloPago.value) || 30;

        if (inicial > total) {

            inicial = total;

            pagoInicial.value = total;
        }

        let deudaInicial =
            total - inicial;

        let montoInteres =
            deudaInicial * porcentaje / 100;

        let montoFinanciar =
            deudaInicial + montoInteres;

        let montoCuota =
            cuotas > 0
                ? montoFinanciar / cuotas
                : 0;

        // =========================
        // RESUMEN
        // =========================

        resumenTotalVenta.innerText =
            total.toFixed(2);

        resumenPagoInicial.innerText =
            inicial.toFixed(2);

        resumenDeudaInicial.innerText =
            deudaInicial.toFixed(2);

        resumenInteres.innerText =
            montoInteres.toFixed(2);

        resumenMontoFinanciar.innerText =
            montoFinanciar.toFixed(2);

        bloqueContado.style.display = "none";

        bloqueCreditoTotal.style.display = "block";

        totalVentaCredito.innerText =
            total.toFixed(2);

        totalFinanciado.innerText =
            montoFinanciar.toFixed(2);

        resumenCantidadCuotas.innerText =
            cuotas;

        resumenMontoCuota.innerText =
            montoCuota.toFixed(2);

        // =========================
        // CRONOGRAMA
        // =========================

        tbodyCronograma.innerHTML = "";

        const fechaBase = new Date();

        for (let i = 1; i <= cuotas; i++) {

            let fechaPago =
                new Date(fechaBase);

            fechaPago.setDate(
                fechaPago.getDate() +
                (intervalo * i)
            );

            const fechaFormateada =
                fechaPago
                    .toLocaleDateString(
                        "es-PE"
                    );

            tbodyCronograma.innerHTML += `
                <tr>

                    <td>
                        ${i}
                    </td>

                    <td>
                        ${fechaFormateada}
                    </td>

                    <td>
                        S/ ${montoCuota.toFixed(2)}
                    </td>

                </tr>
            `;
        }
        }

        formVenta.addEventListener(
            "submit",
            function(e){

                if(productosVenta.length === 0){

                    e.preventDefault();

                    Swal.fire(
                        "Aviso",
                        "Debe agregar al menos un producto",
                        "warning"
                    );

                    return;
                }

                const cliente =
                    document.getElementById(
                        "clienteId"
                    ).value;

                if(!cliente){

                    e.preventDefault();

                    Swal.fire(
                        "Aviso",
                        "Debe seleccionar un cliente",
                        "warning"
                    );

                }
                console.log(
                    "CLIENTE ID:",
                    document.getElementById("clienteId").value
                );

            }
        );


        alertaConfirmacion(
            formVenta,
            btnGuardarVenta,
            "venta"
        );


        let cuotaSeleccionada = null;

        document.addEventListener("click", function (e) {

            const btn = e.target.closest(".btnPagarCuota");
            if (!btn) return;

            const id = btn.dataset.id;

            // 🔥 BUSCAMOS LA CUOTA REAL DEL DOM YA CARGADO
            const cuotaCard = btn.closest(".card");

            const numero =
                cuotaCard
                    .querySelector("strong")
                    ?.innerText
                    ?.replace("Cuota", "")
                    ?.trim();

            const montoTexto =
                cuotaCard
                    .querySelector(".bi-cash")
                    ?.parentElement
                    ?.innerText || "0";

            const monto =
                parseFloat(montoTexto.replace(/[^\d.]/g, "")) || 0;

            cuotaSeleccionada = { id, numero, monto };

            // VALIDACIÓN REAL
            if (!id || monto <= 0) {
                Swal.fire(
                    "Error",
                    "No se pudo obtener datos de la cuota",
                    "error"
                );
                return;
            }

            // llenar modal
            document.getElementById("cuotaIdPago").value = id;
            document.getElementById("pagoCuotaNumero").innerText = numero;
            document.getElementById("pagoCuotaMonto").innerText = monto.toFixed(2);
            document.getElementById("totalCuota").innerText = monto.toFixed(2);
            document.getElementById("saldoCuota").innerText = monto.toFixed(2);
            document.getElementById("totalDistribuido").innerText = "0.00";
            document.getElementById("listaMetodos").innerHTML = "";
            // reset UI
            document.getElementById("bloqueMixto").style.display = "none";
            document.getElementById("bloqueSimple").style.display = "block";

            new bootstrap.Modal(
                document.getElementById("modalPagoCuota")
            ).show();
        });

        document.querySelectorAll(".tipoPagoBtn").forEach(btn => {

            btn.addEventListener("click", () => {

                document.querySelectorAll(".tipoPagoBtn")
                    .forEach(b => b.classList.remove("active"));

                btn.classList.add("active");

                const tipo = btn.dataset.tipo;

                if (tipo === "MIXTO") {
                    document.getElementById("bloqueMixto").style.display = "block";
                    document.getElementById("bloqueSimple").style.display = "none";
                } else {
                    document.getElementById("bloqueMixto").style.display = "none";
                    document.getElementById("bloqueSimple").style.display = "block";
                }

            });

        });

        document.getElementById("btnGuardarPagoCuota")
        .addEventListener("click", async () => {

            const cuotaId =
                document.getElementById("cuotaIdPago").value;

            const esMixto =
                document.getElementById("bloqueMixto")
                    .style.display !== "none";

            let metodoPago = "";
            let pagos = [];

            // ==========================
            // PAGO SIMPLE
            // ==========================
            if(!esMixto){

                metodoPago =
                    document.getElementById(
                        "metodoSimple"
                    ).value;

                if(!metodoPago){

                    Swal.fire(
                        "Aviso",
                        "Seleccione un método de pago",
                        "warning"
                    );

                    return;
                }

                pagos.push({
                    metodoPago: metodoPago,
                    monto: parseFloat(
                        document.getElementById(
                            "pagoCuotaMonto"
                        ).innerText
                    )
                });

            }

            // ==========================
            // PAGO MIXTO
            // ==========================
            if(esMixto){

                const saldo =
                    parseFloat(
                        document.getElementById(
                            "saldoCuota"
                        ).innerText
                    ) || 0;

                if(Math.abs(saldo) > 0.01){

                    Swal.fire(
                        "Pago incompleto",
                        "Debe distribuir exactamente el monto total de la cuota",
                        "warning"
                    );

                    return;
                }

                document
                    .querySelectorAll(".metodoPagoItem")
                    .forEach(fila => {

                        const metodo =
                            fila.querySelector(
                                ".metodoPagoSelect"
                            ).value;

                        const monto =
                            parseFloat(
                                fila.querySelector(
                                    ".montoMetodo"
                                ).value
                            ) || 0;

                        if(
                            metodo &&
                            monto > 0
                        ){

                            pagos.push({
                                metodoPago: metodo,
                                monto: monto
                            });

                        }

                    });

                metodoPago = "MIXTO";

            }

           console.log("METODO PAGO:",metodoPago);
            console.log("PAGOS:",pagos);

            try{

                const response =
                    await fetch(
                        "/ventas/pagar-cuota",
                        {
                            method:"POST",

                            headers:{
                                "Content-Type":
                                    "application/json"
                            },

                            body:
                                JSON.stringify({
                                    cuotaId: cuotaId,
                                    metodoPago: metodoPago,
                                    pagos: pagos
                                })
                        }
                    );

                const mensaje =
                    await response.text();

                if(response.ok){

                    Swal.fire(
                        "Correcto",
                        mensaje,
                        "success"
                    ).then(()=>{

                        location.reload();

                    });

                }else{

                    Swal.fire(
                        "Error",
                        mensaje,
                        "error"
                    );

                }

            }catch(e){

                Swal.fire(
                    "Error",
                    "No se pudo registrar el pago",
                    "error"
                );

            }

        });

        const listaMetodos =
            document.getElementById("listaMetodos");

        const btnAgregarMetodo =
            document.getElementById("btnAgregarMetodo");

        console.log(btnAgregarMetodo);

        if(btnAgregarMetodo){

            btnAgregarMetodo.addEventListener(
                "click",
                agregarMetodoPago
            );

        }

        function agregarMetodoPago(){

            const fila =
                document.createElement("div");

            fila.className =
                "row g-2 mb-2 metodoPagoItem";

            fila.innerHTML = `

                <div class="col-6">

                    <select class="form-select metodoPagoSelect">

                        <option value="">
                            Método...
                        </option>

                        <option>
                            Efectivo
                        </option>

                        <option>
                            Yape
                        </option>

                        <option>
                            Transferencia
                        </option>

                        <option>
                            Tarjeta Débito
                        </option>

                    </select>

                </div>

                <div class="col-4">

                    <input
                        type="number"
                        class="form-control montoMetodo"
                        min="0"
                        step="0.01"
                        placeholder="Monto">

                </div>

                <div class="col-2">

                    <button
                        type="button"
                        class="btn btn-danger eliminarMetodo">
                        <i class="bi bi-trash-fill"></i>
                    </button>

                </div>

            `;

            listaMetodos.appendChild(fila);

            const montoInput =
                fila.querySelector(".montoMetodo");

            montoInput.addEventListener(
                "input",
                function(){

                    const total =
                        parseFloat(
                            document.getElementById(
                                "totalCuota"
                            ).innerText
                        ) || 0;

                    let sumaOtros = 0;

                    document
                        .querySelectorAll(".montoMetodo")
                        .forEach(i => {

                            if(i !== this){

                                sumaOtros +=
                                    parseFloat(i.value) || 0;

                            }

                        });

                    const maximo =
                        total - sumaOtros;

                    if(
                        parseFloat(this.value) > maximo
                    ){

                        this.value =
                            maximo.toFixed(2);

                    }

                    recalcularDistribucion();

                }
            );


            fila.querySelector(".montoMetodo")
                .addEventListener(
                    "input",
                    recalcularDistribucion
                );

            fila.querySelector(".eliminarMetodo")
                .addEventListener(
                    "click",
                    () => {

                        fila.remove();

                        recalcularDistribucion();

                    }
                );

        }

        function recalcularDistribucion(){

            const total =
                parseFloat(
                    document.getElementById(
                        "totalCuota"
                    ).innerText
                ) || 0;

            let distribuido = 0;

            document
                .querySelectorAll(".montoMetodo")
                .forEach(input => {

                    distribuido +=
                        parseFloat(input.value) || 0;

                });

            if(distribuido > total){

                    Swal.fire(
                        "Monto excedido",
                        "La suma de los métodos de pago no puede superar el monto de la cuota",
                        "warning"
                    );

                    document.getElementById(
                        "totalDistribuido"
                    ).innerText =
                        total.toFixed(2);

                    document.getElementById(
                        "saldoCuota"
                    ).innerText =
                        "0.00";

                    return;
                }

            const saldo =
                total - distribuido;

            document.getElementById(
                "totalDistribuido"
            ).innerText =
                distribuido.toFixed(2);

            document.getElementById(
                "saldoCuota"
            ).innerText =
                saldo.toFixed(2);

        }

    });