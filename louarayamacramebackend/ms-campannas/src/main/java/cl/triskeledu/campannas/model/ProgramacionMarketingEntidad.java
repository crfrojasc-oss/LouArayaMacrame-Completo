package cl.triskeledu.campannas.model;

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
@Table(name = "marketing_schedule")
@Getter
@Setter
@NoArgsConstructor
public class ProgramacionMarketingEntidad {
    @Id
    @Column(name = "content_id", length = 64)
    private String contentId;

    @MapsId
    @OneToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "content_id")
    private ContenidoMarketingEntidad content;

    @Column(name = "start_date", length = 40)
    private String startDate;

    @Column(name = "end_date", length = 40)
    private String endDate;

    @Column(name = "is_active")
    private Boolean active;

    @Column(name = "badge_text", nullable = false, length = 100)
    private String badgeText;
}
