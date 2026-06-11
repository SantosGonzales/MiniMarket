package com.miniMarket.miniMarket.dto;

import java.util.List;

public class PagoCuotaDTO {

    private Long cuotaId;

    private List<PagoDetalleDTO> pagos;

    public Long getCuotaId() {
        return cuotaId;
    }

    public void setCuotaId(Long cuotaId) {
        this.cuotaId = cuotaId;
    }

    public List<PagoDetalleDTO> getPagos() {
        return pagos;
    }

    public void setPagos(List<PagoDetalleDTO> pagos) {
        this.pagos = pagos;
    }

}