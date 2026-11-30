package cl.triskeledu.catalogo.model;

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
@Table(name = "product_assets")
@Getter
@Setter
@NoArgsConstructor
public class RecursosProductoEntidad {
    @Id
    @Column(name = "product_id", length = 64)
    private String productId;

    @MapsId
    @OneToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "product_id")
    private ProductoEntidad product;

    @Column(name = "qr_code_id", nullable = false, unique = true, length = 64)
    private String qrCodeId;

    @Column(name = "image_resource_name", length = 80)
    private String imageResourceName;

    @Column(name = "is_favorite", nullable = false)
    private boolean favorite;
}
