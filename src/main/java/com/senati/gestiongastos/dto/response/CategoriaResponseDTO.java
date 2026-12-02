package com.senati.gestiongastos.dto.response;

import java.math.BigDecimal;

public class CategoriaResponseDTO {

    private Long id;
    private String nombre;
    private String descripcion;
    private BigDecimal presupuesto;
    private BigDecimal totalGastado;
    private Integer cantidadGastos;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public String getDescripcion() {
        return descripcion;
    }

    public void setDescripcion(String descripcion) {
        this.descripcion = descripcion;
    }

    public BigDecimal getPresupuesto() {
        return presupuesto;
    }

    public void setPresupuesto(BigDecimal presupuesto) {
        this.presupuesto = presupuesto;
    }

    public BigDecimal getTotalGastado() {
        return totalGastado;
    }

    public void setTotalGastado(BigDecimal totalGastado) {
        this.totalGastado = totalGastado;
    }

    public Integer getCantidadGastos() {
        return cantidadGastos;
    }

    public void setCantidadGastos(Integer cantidadGastos) {
        this.cantidadGastos = cantidadGastos;
    }
}
