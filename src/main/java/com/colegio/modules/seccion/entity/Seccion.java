package com.colegio.modules.seccion.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Entity
@Table(name = "seccion")
public class Seccion {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_seccion")
    @Setter(AccessLevel.NONE)
    private Integer idSeccion;

    @Column(name = "nombre_seccion", nullable = false, length = 50)
    private String nombreSeccion;

    @Column(name = "nivel", nullable = false, length = 20)
    private String nivel;

    @Column(name = "periodo_academico", nullable = false, length = 20)
    private String periodoAcademico;

    @Column(name = "capacidad_maxima", nullable = false)
    private Integer capacidadMaxima;

    @Column(name = "estado", nullable = false)
    private Boolean estado;
}
