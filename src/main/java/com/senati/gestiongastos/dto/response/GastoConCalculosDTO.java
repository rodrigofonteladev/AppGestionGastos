package com.senati.gestiongastos.dto.response;

import java.math.BigDecimal;

public class GastoConCalculosDTO {

    private Long id;
    private String descripcion;
    private BigDecimal monto;
    private String fechaGasto;
    private String estado;
    private String numeroComprobante;
    private String categoria;

    private BigDecimal totalCategoria;
    private BigDecimal promedioCategoria;
    private BigDecimal porcentajePresupuesto;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getDescripcion() {
        return descripcion;
    }

    public void setDescripcion(String descripcion) {
        this.descripcion = descripcion;
    }

    public BigDecimal getMonto() {
        return monto;
    }

    public void setMonto(BigDecimal monto) {
        this.monto = monto;
    }

    public String getFechaGasto() {
        return fechaGasto;
    }

    public void setFechaGasto(String fechaGasto) {
        this.fechaGasto = fechaGasto;
    }

    public String getEstado() {
        return estado;
    }

    public void setEstado(String estado) {
        this.estado = estado;
    }

    public String getNumeroComprobante() {
        return numeroComprobante;
    }

    public void setNumeroComprobante(String numeroComprobante) {
        this.numeroComprobante = numeroComprobante;
    }

    public String getCategoria() {
        return categoria;
    }

    public void setCategoria(String categoria) {
        this.categoria = categoria;
    }

    public BigDecimal getTotalCategoria() {
        return totalCategoria;
    }

    public void setTotalCategoria(BigDecimal totalCategoria) {
        this.totalCategoria = totalCategoria;
    }

    public BigDecimal getPromedioCategoria() {
        return promedioCategoria;
    }

    public void setPromedioCategoria(BigDecimal promedioCategoria) {
        this.promedioCategoria = promedioCategoria;
    }

    public BigDecimal getPorcentajePresupuesto() {
        return porcentajePresupuesto;
    }

    public void setPorcentajePresupuesto(BigDecimal porcentajePresupuesto) {
        this.porcentajePresupuesto = porcentajePresupuesto;
    }
}
