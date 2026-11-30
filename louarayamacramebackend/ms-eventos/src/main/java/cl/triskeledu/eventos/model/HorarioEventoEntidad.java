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
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

@Entity
@Table(name = "event_schedule")
@Getter
@Setter
@NoArgsConstructor
public class HorarioEventoEntidad {
    @Id
    @Column(name = "event_id", length = 64)
    private String eventId;

    @MapsId
    @OneToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "event_id")
    private EventoEntidad event;

    @JdbcTypeCode(SqlTypes.OTHER)
    @Column(nullable = false, columnDefinition = "point")
    private String coordinates;

    @Column(name = "start_date", nullable = false, length = 40)
    private String startDate;

    @Column(name = "end_date", nullable = false, length = 40)
    private String endDate;

    @Column(nullable = false, length = 80)
    private String schedule;
}
