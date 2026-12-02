package jjm_elearning.model;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import jakarta.persistence.Id;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Column;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.FetchType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.EnumType;
import jakarta.persistence.PrePersist;

@Entity
@Table(name = "intentos_evaluacion")
public class IntentoEvaluacion {

    // ==========================================
    // IDENTIFICADOR DEL INTENTO
    // ==========================================

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_intento")
    private Long idIntento;

    // ==========================================
    // RELACION CON LA EVALUACION
    // ==========================================

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(
        name = "id_evaluacion",
        nullable = false
    )
    private Evaluacion evaluacion;

    // ==========================================
    // RELACION CON LA INSCRIPCION
    // ==========================================

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(
        name = "id_inscripcion",
        nullable = false
    )
    private Inscripcion inscripcion;

    // ==========================================
    // NUMERO DE INTENTO
    // ==========================================

    @Column(
        name = "numero_intento",
        nullable = false
    )
    private Integer numeroIntento;

    // ==========================================
    // CALIFICACION OBTENIDA
    // ==========================================

    @Column(
        name = "calificacion",
        precision = 5,
        scale = 2
    )
    private BigDecimal calificacion;

    // ==========================================
    // CALIFICACION MINIMA PARA APROBAR
    // ==========================================

    @Column(
        name = "calificacion_minima",
        nullable = false,
        precision = 5,
        scale = 2
    )
    private BigDecimal calificacionMinima;

    // ==========================================
    // ESTADO DEL INTENTO
    // ==========================================

    @Enumerated(EnumType.STRING)
    @Column(
        name = "estado",
        nullable = false
    )
    private EstadoIntento estado =
        EstadoIntento.EN_PROGRESO;

    // ==========================================
    // RESULTADO DE LA EVALUACION
    // ==========================================

    @Column(name = "aprobado")
    private Boolean aprobado;

    // ==========================================
    // FECHA DE INICIO
    // ==========================================

    @Column(
        name = "fecha_inicio",
        nullable = false
    )
    private LocalDateTime fechaInicio;

    // ==========================================
    // FECHA DE FINALIZACION
    // ==========================================

    @Column(name = "fecha_finalizacion")
    private LocalDateTime fechaFinalizacion;

    // ==========================================
    // CONSTRUCTOR VACIO
    // ==========================================

    public IntentoEvaluacion() {

    }

    // ==========================================
    // VALORES AUTOMATICOS ANTES DE GUARDAR
    // ==========================================

    @PrePersist
    public void prePersist() {

        if (estado == null) {

            estado = EstadoIntento.EN_PROGRESO;

        }

        if (fechaInicio == null) {

            fechaInicio = LocalDateTime.now();

        }

    }

    // ==========================================
    // GETTERS Y SETTERS
    // ==========================================

    public Long getIdIntento() {

        return idIntento;

    }

    public void setIdIntento(Long idIntento) {

        this.idIntento = idIntento;

    }

    public Evaluacion getEvaluacion() {

        return evaluacion;

    }

    public void setEvaluacion(Evaluacion evaluacion) {

        this.evaluacion = evaluacion;

    }

    public Inscripcion getInscripcion() {

        return inscripcion;

    }

    public void setInscripcion(Inscripcion inscripcion) {

        this.inscripcion = inscripcion;

    }

    public Integer getNumeroIntento() {

        return numeroIntento;

    }

    public void setNumeroIntento(Integer numeroIntento) {

        this.numeroIntento = numeroIntento;

    }

    public BigDecimal getCalificacion() {

        return calificacion;

    }

    public void setCalificacion(BigDecimal calificacion) {

        this.calificacion = calificacion;

    }

    public BigDecimal getCalificacionMinima() {

        return calificacionMinima;

    }

    public void setCalificacionMinima(
            BigDecimal calificacionMinima) {

        this.calificacionMinima = calificacionMinima;

    }

    public EstadoIntento getEstado() {

        return estado;

    }

    public void setEstado(EstadoIntento estado) {

        this.estado = estado;

    }

    public Boolean getAprobado() {

        return aprobado;

    }

    public void setAprobado(Boolean aprobado) {

        this.aprobado = aprobado;

    }

    public LocalDateTime getFechaInicio() {

        return fechaInicio;

    }

    public void setFechaInicio(
            LocalDateTime fechaInicio) {

        this.fechaInicio = fechaInicio;

    }

    public LocalDateTime getFechaFinalizacion() {

        return fechaFinalizacion;

    }

    public void setFechaFinalizacion(
            LocalDateTime fechaFinalizacion) {

        this.fechaFinalizacion = fechaFinalizacion;

    }

}