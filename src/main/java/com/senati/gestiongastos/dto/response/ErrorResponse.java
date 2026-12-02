package com.senati.gestiongastos.dto.response;

import com.fasterxml.jackson.annotation.JsonInclude;

import java.util.List;

@JsonInclude(JsonInclude.Include.NON_NULL)
public class ErrorResponse {

    private String codigo;
    private String mensaje;
    private List<ErrorDetalle> detalles;

    public ErrorResponse() {
    }

    public ErrorResponse(String codigo, String mensaje) {
        this.codigo = codigo;
        this.mensaje = mensaje;
    }

    public ErrorResponse(String codigo, String mensaje, List<ErrorDetalle> detalles) {
        this.codigo = codigo;
        this.mensaje = mensaje;
        this.detalles = detalles;
    }

    public String getCodigo() {
        return codigo;
    }

    public void setCodigo(String codigo) {
        this.codigo = codigo;
    }

    public String getMensaje() {
        return mensaje;
    }

    public void setMensaje(String mensaje) {
        this.mensaje = mensaje;
    }

    public List<ErrorDetalle> getDetalles() {
        return detalles;
    }

    public void setDetalles(List<ErrorDetalle> detalles) {
        this.detalles = detalles;
    }
}
