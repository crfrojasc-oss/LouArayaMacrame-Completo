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
@Table(name = "request_specs")
@Getter
@Setter
@NoArgsConstructor
public class EspecificacionesSolicitudEntidad {
    @Id
    @Column(name = "request_id", length = 64)
    private String requestId;

    @MapsId
    @OneToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "request_id")
    private SolicitudEntidad request;

    @Column(name = "event_type", nullable = false, length = 80)
    private String eventType;

    @Column(nullable = false, columnDefinition = "text")
    private String dimensions;

    @Column(name = "material_preference", nullable = false, columnDefinition = "text")
    private String materialPreference;

    @Column(name = "color_palette", nullable = false, columnDefinition = "text")
    private String colorPalette;
}
