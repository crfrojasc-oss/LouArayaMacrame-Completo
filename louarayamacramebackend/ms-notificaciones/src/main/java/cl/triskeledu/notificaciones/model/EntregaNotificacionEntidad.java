package cl.triskeledu.notificaciones.model;

import jakarta.persistence.Column;
import jakarta.persistence.EmbeddedId;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "notification_delivery")
@Getter
@Setter
@NoArgsConstructor
public class EntregaNotificacionEntidad {
    @EmbeddedId
    private IdentificadorEntregaNotificacion id;

    @Column(name = "date_label", nullable = false, length = 40)
    private String dateLabel;

    @Column(name = "is_read", nullable = false)
    private boolean read;
}
