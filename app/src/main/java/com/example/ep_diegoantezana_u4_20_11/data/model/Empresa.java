package com.example.ep_diegoantezana_u4_20_11.data.model;

public class Empresa {
    private Integer IdEmpresa;
    private String Nombre;
    private String Telefonos;
    private String Domicilio;
    private String Observaciones;
    private String Contacto;
    private String Abreviatura;
    private boolean isPendingSync = false;
    private boolean isDeleted = false;

    public Empresa() {
    }

    public Empresa(Integer IdEmpresa, String Nombre, String Telefonos, String Domicilio,
                   String Observaciones, String Contacto, String Abreviatura,
                   boolean isPendingSync, boolean isDeleted) {
        this.IdEmpresa = IdEmpresa;
        this.Nombre = Nombre;
        this.Telefonos = Telefonos;
        this.Domicilio = Domicilio;
        this.Observaciones = Observaciones;
        this.Contacto = Contacto;
        this.Abreviatura = Abreviatura;
        this.isPendingSync = isPendingSync;
        this.isDeleted = isDeleted;
    }

    public Integer getIdEmpresa() {
        return IdEmpresa;
    }

    public void setIdEmpresa(Integer IdEmpresa) {
        this.IdEmpresa = IdEmpresa;
    }

    public String getNombre() {
        return Nombre;
    }

    public void setNombre(String Nombre) {
        this.Nombre = Nombre;
    }

    public String getTelefonos() {
        return Telefonos;
    }

    public void setTelefonos(String Telefonos) {
        this.Telefonos = Telefonos;
    }

    public String getDomicilio() {
        return Domicilio;
    }

    public void setDomicilio(String Domicilio) {
        this.Domicilio = Domicilio;
    }

    public String getObservaciones() {
        return Observaciones;
    }

    public void setObservaciones(String Observaciones) {
        this.Observaciones = Observaciones;
    }

    public String getContacto() {
        return Contacto;
    }

    public void setContacto(String Contacto) {
        this.Contacto = Contacto;
    }

    public String getAbreviatura() {
        return Abreviatura;
    }

    public void setAbreviatura(String Abreviatura) {
        this.Abreviatura = Abreviatura;
    }

    public boolean isPendingSync() {
        return isPendingSync;
    }

    public void setPendingSync(boolean pendingSync) {
        isPendingSync = pendingSync;
    }

    public boolean isDeleted() {
        return isDeleted;
    }

    public void setDeleted(boolean deleted) {
        isDeleted = deleted;
    }
}

