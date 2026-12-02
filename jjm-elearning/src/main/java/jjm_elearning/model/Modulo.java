package jjm_elearning.model;

import jakarta.persistence.*;

@Entity
@Table(name = "modulos")
public class Modulo {

    // ==========================================
    // IDENTIFICADOR DEL MODULO
    // ==========================================

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_modulo")
    private Long idModulo;

    // ==========================================
    // RELACION CON EL CURSO
    // ==========================================

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "id_curso", nullable = false)
    private Curso curso;

    // ==========================================
    // INFORMACION DEL MODULO
    // ==========================================

    @Column(
        name = "nombre",
        nullable = false,
        length = 200
    )
    private String nombre;

    @Column(
        name = "descripcion",
        columnDefinition = "TEXT"
    )
    private String descripcion;

    @Column(name = "orden", nullable = false)
    private Integer orden;

    @Column(name = "horas", nullable = false)
    private Integer horas;

    // ==========================================
    // CONSTRUCTOR
    // ==========================================

    public Modulo() {

    }

    // ==========================================
    // GETTERS Y SETTERS
    // ==========================================

    public Long getIdModulo() {
        return idModulo;
    }

    public void setIdModulo(Long idModulo) {
        this.idModulo = idModulo;
    }

    public Curso getCurso() {
        return curso;
    }

    public void setCurso(Curso curso) {
        this.curso = curso;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public String getDescripcion() {
        return descripcion;
    }

    public void setDescripcion(String descripcion) {
        this.descripcion = descripcion;
    }

    public Integer getOrden() {
        return orden;
    }

    public void setOrden(Integer orden) {
        this.orden = orden;
    }

    public Integer getHoras() {
        return horas;
    }

    public void setHoras(Integer horas) {
        this.horas = horas;
    }

}