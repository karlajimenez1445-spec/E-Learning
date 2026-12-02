package jjm_elearning.model;

import java.math.BigDecimal;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.PrePersist;
import jakarta.persistence.PreUpdate;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;

@Entity
@Table(
    name = "preguntas",
    uniqueConstraints = {
        @UniqueConstraint(
            name = "uq_pregunta_orden",
            columnNames = {
                "id_evaluacion",
                "orden"
            }
        ),
        @UniqueConstraint(
            name = "uq_pregunta_evaluacion",
            columnNames = {
                "id_pregunta",
                "id_evaluacion"
            }
        )
    }
)
public class Pregunta {

    // ==========================================
    // IDENTIFICADOR DE LA PREGUNTA
    // ==========================================

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_pregunta")
    private Long idPregunta;

    // ==========================================
    // RELACION CON LA EVALUACION
    // ==========================================

    @ManyToOne(
        fetch = FetchType.LAZY,
        optional = false
    )
    @JoinColumn(
        name = "id_evaluacion",
        nullable = false
    )
    private Evaluacion evaluacion;

    // ==========================================
    // RELACION CON EL MODULO DE ORIGEN
    // ==========================================

    @ManyToOne(
        fetch = FetchType.LAZY,
        optional = false
    )
    @JoinColumn(
        name = "id_modulo",
        nullable = false
    )
    private Modulo modulo;

    // ==========================================
    // ENUNCIADO DE LA PREGUNTA
    // ==========================================

    @Column(
        name = "enunciado",
        nullable = false,
        columnDefinition = "TEXT"
    )
    private String enunciado;

    // ==========================================
    // TIPO DE PREGUNTA
    // ==========================================

    @Enumerated(EnumType.STRING)
    @Column(
        name = "tipo",
        nullable = false
    )
    private TipoPregunta tipo =
        TipoPregunta.OPCION_MULTIPLE;

    // ==========================================
    // VALOR DE LA PREGUNTA
    // ==========================================

    @Column(
        name = "valor",
        nullable = false,
        precision = 8,
        scale = 2
    )
    private BigDecimal valor =
        new BigDecimal("1.00");

    // ==========================================
    // ORDEN DE LA PREGUNTA
    // ==========================================

    @Column(
        name = "orden",
        nullable = false
    )
    private Integer orden;

    // ==========================================
    // CONSTRUCTOR
    // ==========================================

    public Pregunta() {

    }

    // ==========================================
    // VALORES ANTES DE GUARDAR
    // ==========================================

    @PrePersist
    protected void antesDeGuardar() {

        if (tipo == null) {

            tipo =
                TipoPregunta.OPCION_MULTIPLE;

        }

        if (valor == null) {

            valor =
                new BigDecimal("1.00");

        }

        validarRelacionAcademica();

    }

    // ==========================================
    // VALIDACION ANTES DE ACTUALIZAR
    // ==========================================

    @PreUpdate
    protected void antesDeActualizar() {

        validarRelacionAcademica();

    }

    // ==========================================
    // VALIDACION DE RELACIONES ACADEMICAS
    // ==========================================

    private void validarRelacionAcademica() {

        if (evaluacion == null) {

            throw new IllegalStateException(
                "La pregunta requiere una evaluacion."
            );

        }

        TipoEvaluacion tipoEvaluacion =
            evaluacion.getTipoEvaluacion();

        if (tipoEvaluacion == null) {

            throw new IllegalStateException(
                "El tipo de evaluacion es obligatorio."
            );

        }

        // Compatibilidad con evaluaciones de modulo.

        if (tipoEvaluacion == TipoEvaluacion.MODULO
                && modulo == null) {

            modulo = evaluacion.getModulo();

        }

        if (modulo == null) {

            throw new IllegalStateException(
                "La pregunta requiere un modulo de origen."
            );

        }

        Curso cursoEvaluacion =
            evaluacion.getCurso();

        Curso cursoModulo =
            modulo.getCurso();

        if (cursoEvaluacion == null
                || cursoModulo == null) {

            throw new IllegalStateException(
                "La pregunta requiere un curso valido."
            );

        }

        if (cursoEvaluacion.getIdCurso() == null
                || !cursoEvaluacion.getIdCurso().equals(
                    cursoModulo.getIdCurso()
                )) {

            throw new IllegalStateException(
                "El modulo de la pregunta no pertenece "
                + "al curso de la evaluacion."
            );

        }

        // Una evaluacion de modulo solamente puede
        // contener preguntas de su propio modulo.

        if (tipoEvaluacion == TipoEvaluacion.MODULO) {

            Modulo moduloEvaluacion =
                evaluacion.getModulo();

            if (moduloEvaluacion == null
                    || moduloEvaluacion.getIdModulo() == null
                    || !moduloEvaluacion.getIdModulo().equals(
                        modulo.getIdModulo()
                    )) {

                throw new IllegalStateException(
                    "La pregunta no pertenece al modulo "
                    + "de la evaluacion."
                );

            }

        }

    }

    // ==========================================
    // GETTERS Y SETTERS
    // ==========================================

    public Long getIdPregunta() {

        return idPregunta;

    }

    public void setIdPregunta(
            Long idPregunta) {

        this.idPregunta = idPregunta;

    }

    public Evaluacion getEvaluacion() {

        return evaluacion;

    }

    public void setEvaluacion(
            Evaluacion evaluacion) {

        this.evaluacion = evaluacion;

        if (evaluacion != null
                && modulo == null
                && evaluacion.getTipoEvaluacion()
                    == TipoEvaluacion.MODULO) {

            this.modulo =
                evaluacion.getModulo();

        }

    }

    public Modulo getModulo() {

        return modulo;

    }

    public void setModulo(
            Modulo modulo) {

        this.modulo = modulo;

    }

    public String getEnunciado() {

        return enunciado;

    }

    public void setEnunciado(
            String enunciado) {

        this.enunciado = enunciado;

    }

    public TipoPregunta getTipo() {

        return tipo;

    }

    public void setTipo(
            TipoPregunta tipo) {

        this.tipo = tipo;

    }

    public BigDecimal getValor() {

        return valor;

    }

    public void setValor(
            BigDecimal valor) {

        this.valor = valor;

    }

    public Integer getOrden() {

        return orden;

    }

    public void setOrden(
            Integer orden) {

        this.orden = orden;

    }

}