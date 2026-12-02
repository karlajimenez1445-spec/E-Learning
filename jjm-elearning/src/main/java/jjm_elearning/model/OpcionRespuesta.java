package jjm_elearning.model;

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
    name = "opciones_respuesta",
    uniqueConstraints = {
        @UniqueConstraint(
            name = "uq_opcion_orden",
            columnNames = {
                "id_pregunta",
                "orden"
            }
        ),
        @UniqueConstraint(
            name = "uq_opcion_pregunta",
            columnNames = {
                "id_opcion",
                "id_pregunta"
            }
        )
    }
)
public class OpcionRespuesta {

    // ==========================================
    // IDENTIFICADOR DE LA OPCION
    // ==========================================

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_opcion")
    private Long idOpcion;

    // ==========================================
    // RELACION CON LA PREGUNTA
    // ==========================================

    @ManyToOne(
        fetch = FetchType.LAZY,
        optional = false
    )
    @JoinColumn(
        name = "id_pregunta",
        nullable = false
    )
    private Pregunta pregunta;

    // ==========================================
    // TEXTO DE LA RESPUESTA
    // ==========================================

    @Column(
        name = "texto",
        nullable = false,
        columnDefinition = "TEXT"
    )
    private String texto;

    // ==========================================
    // IDENTIFICAR RESPUESTA CORRECTA
    // ==========================================

    @Column(
        name = "es_correcta",
        nullable = false
    )
    private Boolean esCorrecta = false;

    // ==========================================
    // ORDEN DE LA OPCION
    // ==========================================

    @Column(
        name = "orden",
        nullable = false
    )
    private Integer orden;

    // ==========================================
    // CONSTRUCTOR
    // ==========================================

    public OpcionRespuesta() {

    }

    // ==========================================
    // VALORES ANTES DE GUARDAR
    // ==========================================

    @PrePersist
    protected void antesDeGuardar() {

        if (esCorrecta == null) {

            esCorrecta = false;

        }

    }

    // ==========================================
    // GETTERS Y SETTERS
    // ==========================================

    public Long getIdOpcion() {

        return idOpcion;

    }

    public void setIdOpcion(
            Long idOpcion) {

        this.idOpcion = idOpcion;

    }

    public Pregunta getPregunta() {

        return pregunta;

    }

    public void setPregunta(
            Pregunta pregunta) {

        this.pregunta = pregunta;

    }

    public String getTexto() {

        return texto;

    }

    public void setTexto(
            String texto) {

        this.texto = texto;

    }

    public Boolean getEsCorrecta() {

        return esCorrecta;

    }

    public void setEsCorrecta(
            Boolean esCorrecta) {

        this.esCorrecta = esCorrecta;

    }

    public Integer getOrden() {

        return orden;

    }

    public void setOrden(
            Integer orden) {

        this.orden = orden;

    }

}