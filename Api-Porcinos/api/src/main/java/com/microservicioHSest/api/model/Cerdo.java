package com.microservicioHSest.api.model;

import java.time.LocalDate;

/**
 * Cada atributo corresponde a una columna de la tabla `cerdo`.
 */
public class Cerdo {
    private Integer id;              // Integer (no int) para aceptar null al crear
    private String arete;            // código de identificación del animal
    private String raza;
    private String sexo;             // "Macho" o "Hembra"
    private LocalDate fechaNacimiento;
    private double peso;             // en kg
    private String etapa;            // Lechón, Levante, Ceba, Reproductor
    private boolean estado;          // true = activo en la granja

    public Cerdo() {
    }

    public Cerdo(Integer id, String arete, String raza, String sexo, LocalDate fechaNacimiento,
                 double peso, String etapa, boolean estado) {
        this.id = id;
        this.arete = arete;
        this.raza = raza;
        this.sexo = sexo;
        this.fechaNacimiento = fechaNacimiento;
        this.peso = peso;
        this.etapa = etapa;
        this.estado = estado;
    }

    public Integer getId() { return id; }
    public void setId(Integer id) { this.id = id; }

    public String getArete() { return arete; }
    public void setArete(String arete) { this.arete = arete; }

    public String getRaza() { return raza; }
    public void setRaza(String raza) { this.raza = raza; }

    public String getSexo() { return sexo; }
    public void setSexo(String sexo) { this.sexo = sexo; }

    public LocalDate getFechaNacimiento() { return fechaNacimiento; }
    public void setFechaNacimiento(LocalDate fechaNacimiento) { this.fechaNacimiento = fechaNacimiento; }

    public double getPeso() { return peso; }
    public void setPeso(double peso) { this.peso = peso; }

    public String getEtapa() { return etapa; }
    public void setEtapa(String etapa) { this.etapa = etapa; }

    public boolean isEstado() { return estado; }
    public void setEstado(boolean estado) { this.estado = estado; }

    @Override
    public String toString() {
        return "Cerdo{id=" + id + ", arete='" + arete + "', raza='" + raza + "', sexo='" + sexo +
                "', fechaNacimiento=" + fechaNacimiento + ", peso=" + peso +
                ", etapa='" + etapa + "', estado=" + estado + '}';
    }
}