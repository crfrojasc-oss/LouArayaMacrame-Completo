package cl.triskeledu.solicitudes.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.math.BigDecimal;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "requests")
@Getter
@Setter
@NoArgsConstructor
public class SolicitudEntidad {
    @Id
    @Column(name = "request_id", length = 64)
    private String requestId;

    @Column(nullable = false, unique = true, length = 32)
    private String folio;

    @Column(name = "user_id_string", nullable = false, length = 64)
    private String userIdString;

    @Column(name = "user_alias", nullable = false, length = 50)
    private String userAlias;

    @Column(name = "estimated_price", nullable = false, precision = 12, scale = 2)
    private BigDecimal estimatedPrice = BigDecimal.ZERO;
}
