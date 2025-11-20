package com.example.ep_diegoantezana_u4_20_11.data.model;

import com.google.gson.annotations.SerializedName;

public class Empresa {
    @SerializedName("IdEmpresa")
    private Integer idEmpresa;
    
    @SerializedName("Nombre")
    private String nombre;
    
    @SerializedName("Telefonos")
    private String telefonos;
    
    @SerializedName("Domicilio")
    private String domicilio;
    
    @SerializedName("Observaciones")
    private String observaciones;
    
    @SerializedName("Contacto")
    private String contacto;
    
    @SerializedName("Abreviatura")
    private String abreviatura;
    
    private boolean isPendingSync = false;
    private boolean isDeleted = false;

    public Empresa() {
    }

    public Empresa(Integer idEmpresa, String nombre, String telefonos, String domicilio,
                   String observaciones, String contacto, String abreviatura,
                   boolean isPendingSync, boolean isDeleted) {
        this.idEmpresa = idEmpresa;
        this.nombre = nombre;
        this.telefonos = telefonos;
        this.domicilio = domicilio;
        this.observaciones = observaciones;
        this.contacto = contacto;
        this.abreviatura = abreviatura;
        this.isPendingSync = isPendingSync;
        this.isDeleted = isDeleted;
    }

    public Integer getIdEmpresa() {
        return idEmpresa;
    }

    public void setIdEmpresa(Integer idEmpresa) {
        this.idEmpresa = idEmpresa;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public String getTelefonos() {
        return telefonos;
    }

    public void setTelefonos(String telefonos) {
        this.telefonos = telefonos;
    }

    public String getDomicilio() {
        return domicilio;
    }

    public void setDomicilio(String domicilio) {
        this.domicilio = domicilio;
    }

    public String getObservaciones() {
        return observaciones;
    }

    public void setObservaciones(String observaciones) {
        this.observaciones = observaciones;
    }

    public String getContacto() {
        return contacto;
    }

    public void setContacto(String contacto) {
        this.contacto = contacto;
    }

    public String getAbreviatura() {
        return abreviatura;
    }

    public void setAbreviatura(String abreviatura) {
        this.abreviatura = abreviatura;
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

