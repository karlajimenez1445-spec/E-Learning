package jjm_elearning.model;

import java.time.LocalDateTime;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;

@Entity
@Table(
    name = "progreso_modulos",
    uniqueConstraints = {
        @UniqueConstraint(
            columnNames = {
                "id_inscripcion",
                "id_modulo"
            }
        )
    }
)
public class ProgresoModulo {

    // ==========================================
    // IDENTIFICADOR DEL PROGRESO
    // ==========================================

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_progreso")
    private Long idProgreso;

    // ==========================================
    // INSCRIPCION DEL ESTUDIANTE
    // ==========================================

    @ManyToOne(
        fetch = FetchType.LAZY,
        optional = false
    )
    @JoinColumn(
        name = "id_inscripcion",
        nullable = false
    )
    private Inscripcion inscripcion;

    // ==========================================
    // MODULO DEL CURSO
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
    // ESTADO DEL PROGRESO
    // ==========================================

    @Column(name = "completado")
    private Boolean completado = false;

    // ==========================================
    // FECHA DE FINALIZACION
    // ==========================================

    @Column(name = "fecha_finalizacion")
    private LocalDateTime fechaFinalizacion;

    // ==========================================
    // CONSTRUCTOR VACIO
    // ==========================================

    public ProgresoModulo() {

    }

    // ==========================================
    // CONSTRUCTOR CON INSCRIPCION Y MODULO
    // ==========================================

    public ProgresoModulo(
            Inscripcion inscripcion,
            Modulo modulo) {

        this.inscripcion = inscripcion;

        this.modulo = modulo;

        this.completado = false;

        this.fechaFinalizacion = null;

    }

    // ==========================================
    // VALORES INICIALES
    // ==========================================

    @PrePersist
    public void inicializarProgreso() {

        if (completado == null) {

            completado = false;

        }

        if (Boolean.TRUE.equals(completado)) {

            if (fechaFinalizacion == null) {

                fechaFinalizacion =
                    LocalDateTime.now();

            }

        } else {

            fechaFinalizacion = null;

        }

    }

    // ==========================================
    // MARCAR MODULO COMO COMPLETADO
    // ==========================================

    public void marcarCompletado() {

        this.completado = true;

        if (this.fechaFinalizacion == null) {

            this.fechaFinalizacion =
                LocalDateTime.now();

        }

    }

    // ==========================================
    // GETTERS Y SETTERS
    // ==========================================

    public Long getIdProgreso() {

        return idProgreso;

    }

    public void setIdProgreso(Long idProgreso) {

        this.idProgreso = idProgreso;

    }

    public Inscripcion getInscripcion() {

        return inscripcion;

    }

    public void setInscripcion(
            Inscripcion inscripcion) {

        this.inscripcion = inscripcion;

    }

    public Modulo getModulo() {

        return modulo;

    }

    public void setModulo(Modulo modulo) {

        this.modulo = modulo;

    }

    public Boolean getCompletado() {

        return completado;

    }

    public void setCompletado(Boolean completado) {

        if (Boolean.TRUE.equals(completado)) {

            marcarCompletado();

        } else {

            this.completado = false;

            this.fechaFinalizacion = null;

        }

    }

    public LocalDateTime getFechaFinalizacion() {

        return fechaFinalizacion;

    }

    public void setFechaFinalizacion(
            LocalDateTime fechaFinalizacion) {

        this.fechaFinalizacion =
            fechaFinalizacion;

    }

}