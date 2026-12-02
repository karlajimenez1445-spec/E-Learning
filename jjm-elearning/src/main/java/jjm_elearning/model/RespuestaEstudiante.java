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
import jakarta.persistence.PrePersist;

@Entity
@Table(name = "respuestas_estudiante")
public class RespuestaEstudiante {

    // ==========================================
    // IDENTIFICADOR DE LA RESPUESTA
    // ==========================================

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_respuesta")
    private Long idRespuesta;

    // ==========================================
    // RELACION CON EL INTENTO DE EVALUACION
    // ==========================================

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(
        name = "id_intento",
        nullable = false
    )
    private IntentoEvaluacion intento;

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
    // RELACION CON LA PREGUNTA
    // ==========================================

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(
        name = "id_pregunta",
        nullable = false
    )
    private Pregunta pregunta;

    // ==========================================
    // OPCION SELECCIONADA POR EL ESTUDIANTE
    // ==========================================

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_opcion")
    private OpcionRespuesta opcion;

    // ==========================================
    // RESULTADO DE LA RESPUESTA
    // ==========================================

    @Column(name = "es_correcta")
    private Boolean esCorrecta;

    // ==========================================
    // PUNTUACION OBTENIDA
    // ==========================================

    @Column(
        name = "puntuacion_obtenida",
        precision = 8,
        scale = 2
    )
    private BigDecimal puntuacionObtenida;

    // ==========================================
    // FECHA DE LA RESPUESTA
    // ==========================================

    @Column(
        name = "fecha_respuesta",
        nullable = false
    )
    private LocalDateTime fechaRespuesta;

    // ==========================================
    // CONSTRUCTOR VACIO
    // ==========================================

    public RespuestaEstudiante() {

    }

    // ==========================================
    // VALORES AUTOMATICOS ANTES DE GUARDAR
    // ==========================================

    @PrePersist
    public void prePersist() {

        if (fechaRespuesta == null) {

            fechaRespuesta = LocalDateTime.now();

        }

    }

    // ==========================================
    // GETTERS Y SETTERS
    // ==========================================

    public Long getIdRespuesta() {

        return idRespuesta;

    }

    public void setIdRespuesta(Long idRespuesta) {

        this.idRespuesta = idRespuesta;

    }

    public IntentoEvaluacion getIntento() {

        return intento;

    }

    public void setIntento(IntentoEvaluacion intento) {

        this.intento = intento;

    }

    public Evaluacion getEvaluacion() {

        return evaluacion;

    }

    public void setEvaluacion(Evaluacion evaluacion) {

        this.evaluacion = evaluacion;

    }

    public Pregunta getPregunta() {

        return pregunta;

    }

    public void setPregunta(Pregunta pregunta) {

        this.pregunta = pregunta;

    }

    public OpcionRespuesta getOpcion() {

        return opcion;

    }

    public void setOpcion(OpcionRespuesta opcion) {

        this.opcion = opcion;

    }

    public Boolean getEsCorrecta() {

        return esCorrecta;

    }

    public void setEsCorrecta(Boolean esCorrecta) {

        this.esCorrecta = esCorrecta;

    }

    public BigDecimal getPuntuacionObtenida() {

        return puntuacionObtenida;

    }

    public void setPuntuacionObtenida(
            BigDecimal puntuacionObtenida) {

        this.puntuacionObtenida = puntuacionObtenida;

    }

    public LocalDateTime getFechaRespuesta() {

        return fechaRespuesta;

    }

    public void setFechaRespuesta(
            LocalDateTime fechaRespuesta) {

        this.fechaRespuesta = fechaRespuesta;

    }

}