package jjm_elearning.model;

import java.time.LocalDateTime;

import jakarta.persistence.*;

@Entity
@Table(
    name = "curso_instructores",
    uniqueConstraints = {
        @UniqueConstraint(
            name = "uq_curso_instructor",
            columnNames = {
                "id_curso",
                "id_instructor"
            }
        )
    }
)
public class CursoInstructor {

    // ==========================================
    // IDENTIFICADOR DE LA ASIGNACION
    // ==========================================

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_asignacion")
    private Long idAsignacion;

    // ==========================================
    // CURSO ASIGNADO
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
    // INSTRUCTOR ASIGNADO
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
    // FECHA DE ASIGNACION
    // ==========================================

    @Column(
        name = "fecha_asignacion",
        nullable = false,
        updatable = false
    )
    private LocalDateTime fechaAsignacion;

    // ==========================================
    // CONSTRUCTOR
    // ==========================================

    public CursoInstructor() {
    }

    // ==========================================
    // REGISTRAR FECHA AUTOMATICAMENTE
    // ==========================================

    @PrePersist
    public void prePersist() {

        if (fechaAsignacion == null) {
            fechaAsignacion = LocalDateTime.now();
        }
    }

    // ==========================================
    // GETTERS Y SETTERS
    // ==========================================

    public Long getIdAsignacion() {
        return idAsignacion;
    }

    public void setIdAsignacion(Long idAsignacion) {
        this.idAsignacion = idAsignacion;
    }

    public Curso getCurso() {
        return curso;
    }

    public void setCurso(Curso curso) {
        this.curso = curso;
    }

    public Usuario getInstructor() {
        return instructor;
    }

    public void setInstructor(Usuario instructor) {
        this.instructor = instructor;
    }

    public LocalDateTime getFechaAsignacion() {
        return fechaAsignacion;
    }

    public void setFechaAsignacion(
            LocalDateTime fechaAsignacion) {

        this.fechaAsignacion = fechaAsignacion;
    }
}