package com.senati.gestiongastos.dto.response;

import com.fasterxml.jackson.annotation.JsonInclude;

import java.util.List;

@JsonInclude(JsonInclude.Include.NON_NULL)
public class ApiResponse<T> {

    private String status;
    private T data;
    private MetaResponse meta;
    private ErrorResponse error;

    public ApiResponse() {
    }

    public static <T> ApiResponse<T> success(T data) {
        ApiResponse<T> respuesta = new ApiResponse<>();
        respuesta.setStatus("success");
        respuesta.setData(data);
        return respuesta;
    }

    public static <T> ApiResponse<List<T>> success(List<T> lista) {
        ApiResponse<List<T>> respuesta = new ApiResponse<>();
        respuesta.setStatus("success");
        respuesta.setData(lista);
        respuesta.setMeta(new MetaResponse(lista != null ? lista.size() : 0));
        return respuesta;
    }

    public static <T> ApiResponse<T> error(String codigo, String mensaje) {
        ApiResponse<T> respuesta = new ApiResponse<>();
        respuesta.setStatus("error");
        respuesta.setError(new ErrorResponse(codigo, mensaje));
        return respuesta;
    }

    public static <T> ApiResponse<T> error(String codigo, String mensaje, List<ErrorDetalle> detalles) {
        ApiResponse<T> respuesta = new ApiResponse<>();
        respuesta.setStatus("error");
        respuesta.setError(new ErrorResponse(codigo, mensaje, detalles));
        return respuesta;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public T getData() {
        return data;
    }

    public void setData(T data) {
        this.data = data;
    }

    public MetaResponse getMeta() {
        return meta;
    }

    public void setMeta(MetaResponse meta) {
        this.meta = meta;
    }

    public ErrorResponse getError() {
        return error;
    }

    public void setError(ErrorResponse error) {
        this.error = error;
    }
}
