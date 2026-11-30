package cl.triskeledu.notificaciones.model;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import java.io.Serializable;
import lombok.AllArgsConstructor;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Embeddable
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode
public class IdentificadorEntregaNotificacion implements Serializable {
    @Column(name = "notification_id", length = 64)
    private String notificationId;

    @Column(name = "user_id_string", length = 64)
    private String userIdString;
}
