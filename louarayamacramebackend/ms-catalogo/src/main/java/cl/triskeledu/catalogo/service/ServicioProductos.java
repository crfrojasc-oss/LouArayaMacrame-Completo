package cl.triskeledu.catalogo.service;

import cl.triskeledu.catalogo.dto.SolicitudProducto;
import cl.triskeledu.catalogo.dto.RespuestaProducto;
import cl.triskeledu.catalogo.exception.ExcepcionApi;
import cl.triskeledu.catalogo.model.RecursosProductoEntidad;
import cl.triskeledu.catalogo.model.ProductoEntidad;
import cl.triskeledu.catalogo.model.EspecificacionesProductoEntidad;
import cl.triskeledu.catalogo.repository.RepositorioRecursosProducto;
import cl.triskeledu.catalogo.repository.RepositorioProductos;
import cl.triskeledu.catalogo.repository.RepositorioEspecificacionesProducto;
import java.util.List;
import java.util.Locale;
import java.util.UUID;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ServicioProductos {
    private final RepositorioProductos productRepository;
    private final RepositorioEspecificacionesProducto specsRepository;
    private final RepositorioRecursosProducto assetsRepository;

    public ServicioProductos(
            RepositorioProductos productRepository,
            RepositorioEspecificacionesProducto specsRepository,
            RepositorioRecursosProducto assetsRepository
    ) {
        this.productRepository = productRepository;
        this.specsRepository = specsRepository;
        this.assetsRepository = assetsRepository;
    }

    @Transactional(readOnly = true)
    public List<RespuestaProducto> findAll(String category, String query, Boolean available) {
        String normalizedQuery = query == null ? "" : query.trim().toLowerCase(Locale.ROOT);
        return productRepository.findAllByOrderByNameAsc().stream()
                .filter(product -> category == null || category.isBlank()
                        || product.getCategory().equalsIgnoreCase(category.trim()))
                .filter(product -> available == null
                        || specsRepository.findById(product.getProductId()).map(EspecificacionesProductoEntidad::isAvailable).orElse(false) == available)
                .filter(product -> normalizedQuery.isBlank()
                        || product.getName().toLowerCase(Locale.ROOT).contains(normalizedQuery)
                        || product.getCategory().toLowerCase(Locale.ROOT).contains(normalizedQuery)
                        || specsRepository.findById(product.getProductId())
                        .map(specs -> specs.getMaterials().toLowerCase(Locale.ROOT).contains(normalizedQuery))
                        .orElse(false))
                .map(this::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public RespuestaProducto findById(String productId) {
        return toResponse(findProduct(productId));
    }

    @Transactional(readOnly = true)
    public RespuestaProducto findByQr(String code) {
        RecursosProductoEntidad asset = assetsRepository.findByQrCodeIdIgnoreCase(code)
                .orElseThrow(() -> new ExcepcionApi(HttpStatus.NOT_FOUND, "Producto no encontrado para ese código QR."));
        return toResponse(findProduct(asset.getProductId()));
    }

    @Transactional
    public RespuestaProducto create(SolicitudProducto request) {
        ProductoEntidad product = new ProductoEntidad();
        product.setProductId("prod_" + UUID.randomUUID());
        return saveProduct(product, request);
    }

    @Transactional
    public RespuestaProducto update(String productId, SolicitudProducto request) {
        return saveProduct(findProduct(productId), request);
    }

    @Transactional
    public RespuestaProducto toggleFavorite(String productId) {
        ProductoEntidad product = findProduct(productId);
        RecursosProductoEntidad assets = assetsRepository.findById(productId)
                .orElseThrow(() -> new ExcepcionApi(HttpStatus.INTERNAL_SERVER_ERROR, "Los datos del producto están incompletos."));
        assets.setFavorite(!assets.isFavorite());
        assetsRepository.save(assets);
        return toResponse(product);
    }

    @Transactional
    public void delete(String productId) {
        productRepository.delete(findProduct(productId));
    }

    private RespuestaProducto saveProduct(ProductoEntidad product, SolicitudProducto request) {
        String category = request.category().trim();
        if (!List.of("Matrimonios", "Festivales", "Interiores").contains(category)) {
            throw new ExcepcionApi(HttpStatus.BAD_REQUEST, "La categoría debe ser Matrimonios, Festivales o Interiores.");
        }
        product.setName(request.name().trim());
        product.setCategory(category);
        product.setPrice(request.price());
        product.setDescription(request.description() == null || request.description().isBlank()
                ? "Pieza artesanal de macramé elaborada a mano."
                : request.description().trim());
        product = productRepository.saveAndFlush(product);

        EspecificacionesProductoEntidad specs = specsRepository.findById(product.getProductId()).orElseGet(EspecificacionesProductoEntidad::new);
        specs.setProduct(product);
        specs.setDimensions(request.dimensions().trim());
        specs.setMaterials(request.materials().trim());
        specs.setAvailable(request.isAvailable());
        specs.setCustomOrder(request.isCustomOrder());
        specsRepository.save(specs);

        RecursosProductoEntidad assets = assetsRepository.findById(product.getProductId()).orElseGet(RecursosProductoEntidad::new);
        assets.setProduct(product);
        String qrCodeId = request.qrCodeId() == null || request.qrCodeId().isBlank()
                ? "QR-" + product.getProductId()
                : request.qrCodeId().trim();
        assets.setQrCodeId(qrCodeId);
        assets.setImageResourceName(request.imageResourceName());
        assets.setFavorite(request.isFavorite());
        assetsRepository.save(assets);
        return toResponse(product);
    }

    private ProductoEntidad findProduct(String productId) {
        return productRepository.findById(productId)
                .orElseThrow(() -> new ExcepcionApi(HttpStatus.NOT_FOUND, "Producto no encontrado."));
    }

    private RespuestaProducto toResponse(ProductoEntidad product) {
        EspecificacionesProductoEntidad specs = specsRepository.findById(product.getProductId())
                .orElseThrow(() -> new ExcepcionApi(HttpStatus.INTERNAL_SERVER_ERROR, "Las especificaciones del producto están incompletas."));
        RecursosProductoEntidad assets = assetsRepository.findById(product.getProductId())
                .orElseThrow(() -> new ExcepcionApi(HttpStatus.INTERNAL_SERVER_ERROR, "Los recursos del producto están incompletos."));
        return new RespuestaProducto(
                product.getProductId(), product.getName(), product.getCategory(), product.getPrice(),
                product.getDescription(), specs.getDimensions(), specs.getMaterials(),
                specs.isAvailable(), assets.isFavorite(), specs.isCustomOrder(),
                assets.getQrCodeId(), assets.getImageResourceName()
        );
    }
}
