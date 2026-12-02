package com.senati.gestiongastos.dto.response;

import com.fasterxml.jackson.annotation.JsonProperty;

public class MetaResponse {

    @JsonProperty("total_registros")
    private int totalRegistros;

    public MetaResponse() {
    }

    public MetaResponse(int totalRegistros) {
        this.totalRegistros = totalRegistros;
    }

    public int getTotalRegistros() {
        return totalRegistros;
    }

    public void setTotalRegistros(int totalRegistros) {
        this.totalRegistros = totalRegistros;
    }
}
