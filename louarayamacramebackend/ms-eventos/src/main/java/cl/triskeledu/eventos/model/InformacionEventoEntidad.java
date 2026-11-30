package cl.triskeledu.eventos.model;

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
@Table(name = "event_info")
@Getter
@Setter
@NoArgsConstructor
public class InformacionEventoEntidad {
    @Id
    @Column(name = "event_id", length = 64)
    private String eventId;

    @MapsId
    @OneToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "event_id")
    private EventoEntidad event;

    @Column(name = "stand_number", nullable = false, length = 120)
    private String standNumber;

    @Column(nullable = false, columnDefinition = "text")
    private String description;

    @Column(nullable = false, length = 20)
    private String status;

    @Column(name = "featured_collection", nullable = false, length = 180)
    private String featuredCollection;
}
