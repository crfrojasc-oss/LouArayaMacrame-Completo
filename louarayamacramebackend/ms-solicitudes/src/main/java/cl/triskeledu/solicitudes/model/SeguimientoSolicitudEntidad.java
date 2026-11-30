package cl.triskeledu.solicitudes.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.MapsId;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "request_progress")
@Getter
@Setter
@NoArgsConstructor
public class SeguimientoSolicitudEntidad {
    @Id
    @Column(name = "request_id", length = 64)
    private String requestId;

    @MapsId
    @OneToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "request_id")
    private SolicitudEntidad request;

    @Column(name = "required_date", nullable = false, length = 100)
    private String requiredDate;

    @Column(nullable = false, columnDefinition = "text")
    private String comments = "";

    @Column(nullable = false, length = 20)
    private String status;

    @Column(name = "created_at", nullable = false, length = 40)
    private String createdAt;
}
