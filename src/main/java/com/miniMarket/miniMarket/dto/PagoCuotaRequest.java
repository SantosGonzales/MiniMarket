package com.miniMarket.miniMarket.dto;

import java.util.List;

public class PagoCuotaRequest {

    private Long cuotaId;

    private String metodoPago;

    private List<DetallePagoRequest> pagos;

    public Long getCuotaId() {
        return cuotaId;
    }

    public void setCuotaId(Long cuotaId) {
        this.cuotaId = cuotaId;
    }

    public String getMetodoPago() {
        return metodoPago;
    }

    public void setMetodoPago(String metodoPago) {
        this.metodoPago = metodoPago;
    }

    public List<DetallePagoRequest> getPagos() {
        return pagos;
    }

    public void setPagos(List<DetallePagoRequest> pagos) {
        this.pagos = pagos;
    }
}
