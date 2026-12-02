package jjm_elearning.model;

import java.math.BigDecimal;
import java.time.LocalDateTime;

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
import jakarta.persistence.OneToOne;
import jakarta.persistence.PrePersist;
import jakarta.persistence.PreUpdate;
import jakarta.persistence.Table;

@Entity
@Table(name = "evaluaciones")
public class Evaluacion {

    // ==========================================
    // IDENTIFICADOR DE LA EVALUACION
    // ==========================================

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_evaluacion")
    private Long idEvaluacion;

    // ==========================================
    // RELACION CON EL CURSO
    // ==========================================

    @ManyToOne(
        fetch = FetchType.LAZY,
        optional = false
    )
    @JoinColumn(
        name = "id_curso",
        nullable = false
    )
    private Curso curso;

    // ==========================================
    // RELACION CON EL MODULO
    // ==========================================

    @OneToOne(
        fetch = FetchType.LAZY,
        optional = true
    )
    @JoinColumn(
        name = "id_modulo",
        nullable = true,
        unique = true
    )
    private Modulo modulo;

    // ==========================================
    // RELACION CON EL INSTRUCTOR
    // ==========================================

    @ManyToOne(
        fetch = FetchType.LAZY,
        optional = false
    )
    @JoinColumn(
        name = "id_instructor",
        nullable = false
    )
    private Usuario instructor;

    // ==========================================
    // TIPO DE EVALUACION
    // ==========================================

    @Enumerated(EnumType.STRING)
    @Column(
        name = "tipo_evaluacion",
        nullable = false
    )
    private TipoEvaluacion tipoEvaluacion =
        TipoEvaluacion.MODULO;

    // ==========================================
    // INFORMACION DE LA EVALUACION
    // ==========================================

    @Column(
        name = "titulo",
        nullable = false,
        length = 200
    )
    private String titulo;

    @Column(
        name = "descripcion",
        columnDefinition = "TEXT"
    )
    private String descripcion;

    @Column(
        name = "instrucciones",
        columnDefinition = "TEXT"
    )
    private String instrucciones;

    // ==========================================
    // CONFIGURACION ACADEMICA
    // ==========================================

    @Column(
        name = "calificacion_minima",
        nullable = false,
        precision = 5,
        scale = 2
    )
    private BigDecimal calificacionMinima =
        new BigDecimal("80.00");

    @Column(
        name = "intentos_permitidos",
        nullable = false
    )
    private Integer intentosPermitidos = 3;

    // ==========================================
    // ESTADO DE LA EVALUACION
    // ==========================================

    @Enumerated(EnumType.STRING)
    @Column(
        name = "estado",
        nullable = false
    )
    private EstadoEvaluacion estado =
        EstadoEvaluacion.BORRADOR;

    // ==========================================
    // FECHAS DE CONTROL
    // ==========================================

    @Column(
        name = "fecha_creacion",
        nullable = false,
        updatable = false
    )
    private LocalDateTime fechaCreacion;

    @Column(
        name = "fecha_actualizacion",
        nullable = false
    )
    private LocalDateTime fechaActualizacion;

    // ==========================================
    // CONSTRUCTOR
    // ==========================================

    public Evaluacion() {

    }

    // ==========================================
    // VALORES ANTES DE GUARDAR
    // ==========================================

    @PrePersist
    protected void antesDeGuardar() {

        LocalDateTime ahora =
            LocalDateTime.now();

        if (fechaCreacion == null) {

            fechaCreacion = ahora;

        }

        fechaActualizacion = ahora;

        if (estado == null) {

            estado = EstadoEvaluacion.BORRADOR;

        }

        if (tipoEvaluacion == null) {

            tipoEvaluacion = TipoEvaluacion.MODULO;

        }

        if (calificacionMinima == null) {

            calificacionMinima =
                new BigDecimal("80.00");

        }

        if (intentosPermitidos == null) {

            intentosPermitidos = 3;

        }

        validarRelacionAcademica();

    }

    // ==========================================
    // VALORES ANTES DE ACTUALIZAR
    // ==========================================

    @PreUpdate
    protected void antesDeActualizar() {

        fechaActualizacion =
            LocalDateTime.now();

        validarRelacionAcademica();

    }

    // ==========================================
    // VALIDACION DE RELACIONES ACADEMICAS
    // ==========================================

    private void validarRelacionAcademica() {

        if (tipoEvaluacion == null) {

            throw new IllegalStateException(
                "El tipo de evaluacion es obligatorio."
            );

        }

        if (tipoEvaluacion == TipoEvaluacion.MODULO) {

            if (modulo == null) {

                throw new IllegalStateException(
                    "La evaluacion de modulo requiere un modulo."
                );

            }

            if (curso == null) {

                curso = modulo.getCurso();

            }

            if (curso == null || modulo.getCurso() == null) {

                throw new IllegalStateException(
                    "La evaluacion requiere un curso valido."
                );

            }

            if (curso.getIdCurso() == null
                    || !curso.getIdCurso().equals(
                        modulo.getCurso().getIdCurso()
                    )) {

                throw new IllegalStateException(
                    "El modulo no pertenece al curso seleccionado."
                );

            }

        }

        if (tipoEvaluacion == TipoEvaluacion.FINAL) {

            if (curso == null) {

                throw new IllegalStateException(
                    "El examen final requiere un curso."
                );

            }

            if (modulo != null) {

                throw new IllegalStateException(
                    "El examen final no debe depender de un solo modulo."
                );

            }

        }

    }

    // ==========================================
    // GETTERS Y SETTERS
    // ==========================================

    public Long getIdEvaluacion() {

        return idEvaluacion;

    }

    public void setIdEvaluacion(
            Long idEvaluacion) {

        this.idEvaluacion = idEvaluacion;

    }

    public Curso getCurso() {

        return curso;

    }

    public void setCurso(
            Curso curso) {

        this.curso = curso;

    }

    public Modulo getModulo() {

        return modulo;

    }

    public void setModulo(
            Modulo modulo) {

        this.modulo = modulo;

        if (modulo != null && curso == null) {

            this.curso = modulo.getCurso();

        }

    }

    public Usuario getInstructor() {

        return instructor;

    }

    public void setInstructor(
            Usuario instructor) {

        this.instructor = instructor;

    }

    public TipoEvaluacion getTipoEvaluacion() {

        return tipoEvaluacion;

    }

    public void setTipoEvaluacion(
            TipoEvaluacion tipoEvaluacion) {

        this.tipoEvaluacion = tipoEvaluacion;

    }

    public String getTitulo() {

        return titulo;

    }

    public void setTitulo(
            String titulo) {

        this.titulo = titulo;

    }

    public String getDescripcion() {

        return descripcion;

    }

    public void setDescripcion(
            String descripcion) {

        this.descripcion = descripcion;

    }

    public String getInstrucciones() {

        return instrucciones;

    }

    public void setInstrucciones(
            String instrucciones) {

        this.instrucciones = instrucciones;

    }

    public BigDecimal getCalificacionMinima() {

        return calificacionMinima;

    }

    public void setCalificacionMinima(
            BigDecimal calificacionMinima) {

        this.calificacionMinima =
            calificacionMinima;

    }

    public Integer getIntentosPermitidos() {

        return intentosPermitidos;

    }

    public void setIntentosPermitidos(
            Integer intentosPermitidos) {

        this.intentosPermitidos =
            intentosPermitidos;

    }

    public EstadoEvaluacion getEstado() {

        return estado;

    }

    public void setEstado(
            EstadoEvaluacion estado) {

        this.estado = estado;

    }

    public LocalDateTime getFechaCreacion() {

        return fechaCreacion;

    }

    public void setFechaCreacion(
            LocalDateTime fechaCreacion) {

        this.fechaCreacion = fechaCreacion;

    }

    public LocalDateTime getFechaActualizacion() {

        return fechaActualizacion;

    }

    public void setFechaActualizacion(
            LocalDateTime fechaActualizacion) {

        this.fechaActualizacion =
            fechaActualizacion;

    }

}