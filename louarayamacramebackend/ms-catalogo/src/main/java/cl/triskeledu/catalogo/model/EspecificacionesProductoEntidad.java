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
@Table(name = "product_specs")
@Getter
@Setter
@NoArgsConstructor
public class EspecificacionesProductoEntidad {
    @Id
    @Column(name = "product_id", length = 64)
    private String productId;

    @MapsId
    @OneToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "product_id")
    private ProductoEntidad product;

    @Column(nullable = false, columnDefinition = "text")
    private String dimensions;

    @Column(nullable = false, columnDefinition = "text")
    private String materials;

    @Column(name = "is_available", nullable = false)
    private boolean available = true;

    @Column(name = "is_custom_order", nullable = false)
    private boolean customOrder;
}
