package cl.triskeledu.eventos.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "events")
@Getter
@Setter
@NoArgsConstructor
public class EventoEntidad {
    @Id
    @Column(name = "event_id", length = 64)
    private String eventId;

    @Column(nullable = false, length = 180)
    private String title;

    @Column(name = "location_name", nullable = false, length = 180)
    private String locationName;

    @Column(nullable = false, columnDefinition = "text")
    private String address;

    @Column(nullable = false, length = 80)
    private String city;
}
