package cl.triskeledu.campannas.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "marketing_content")
@Getter
@Setter
@NoArgsConstructor
public class ContenidoMarketingEntidad {
    @Id
    @Column(name = "content_id", length = 64)
    private String contentId;

    @Column(name = "content_type", nullable = false, length = 12)
    private String contentType;

    @Column(nullable = false, length = 180)
    private String title;

    @Column(nullable = false, columnDefinition = "text")
    private String subtitle;

    @Column(nullable = false, length = 40)
    private String category;
}
