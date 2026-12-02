package com.senati.gestiongastos.dto.response;

import java.math.BigDecimal;

public class GastoResponseDTO {

    private Long id;
    private String descripcion;
    private BigDecimal monto;
    private String fechaGasto;
    private String estado;
    private String numeroComprobante;
    private Long categoriaId;
    private String categoria;
    private Boolean categoriaActiva;
    private Boolean excedePresupuesto;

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

    public Long getCategoriaId() {
        return categoriaId;
    }

    public void setCategoriaId(Long categoriaId) {
        this.categoriaId = categoriaId;
    }

    public String getCategoria() {
        return categoria;
    }

    public void setCategoria(String categoria) {
        this.categoria = categoria;
    }

    public Boolean getCategoriaActiva() {
        return categoriaActiva;
    }

    public void setCategoriaActiva(Boolean categoriaActiva) {
        this.categoriaActiva = categoriaActiva;
    }

    public Boolean getExcedePresupuesto() {
        return excedePresupuesto;
    }

    public void setExcedePresupuesto(Boolean excedePresupuesto) {
        this.excedePresupuesto = excedePresupuesto;
    }
}
