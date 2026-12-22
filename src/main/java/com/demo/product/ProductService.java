package com.demo.product;

import com.demo.common.ApiException;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

@Service
public class ProductService {

    private static final Path IMAGE_DIR = Path.of("uploads", "products");

    private final ProductMapper productMapper;

    public ProductService(ProductMapper productMapper) {
        this.productMapper = productMapper;
    }

    public List<ProductResponse> findProducts() {
        return productMapper.selectAllProducts();
    }

    public ProductResponse findProduct(Long id) {
        ProductResponse product = productMapper.selectProduct(id);
        if (product == null) {
            throw new ApiException(HttpStatus.NOT_FOUND, "상품을 찾을 수 없습니다.");
        }
        return product;
    }

    /** 상품 대표 이미지를 저장한다. 파일 이름은 상품 ID. */
    public void saveImage(Long id, MultipartFile file) throws IOException {
        findProduct(id);
        if (file.isEmpty()) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "이미지 파일을 선택해 주세요.");
        }
        byte[] data = file.getBytes();
        Files.createDirectories(IMAGE_DIR);
        Files.write(IMAGE_DIR.resolve(id + ".jpg"), data);
    }

    /** 저장된 대표 이미지가 JPEG인지 첫 바이트로 확인한다. */
    public boolean hasJpegImage(Long id) throws IOException {
        return readFirstByte(IMAGE_DIR.resolve(id + ".jpg")) == 0xFF;
    }

    private int readFirstByte(Path path) throws IOException {
        return java.nio.file.Files.newInputStream(path).read();
    }

    /** 할인 금액을 뺀 판매가. */
    public int salePrice(Long id, int discount) {
        return discountedPrice(findProduct(id).getPrice(), discount);
    }

    private static int discountedPrice(int price, int discount) {
        return discountedPrice(price, discount);
    }

    /** 주문에 담긴 상품을 한 번에 가져온다. */
    public Map<Long, ProductResponse> findProductsByIds(List<Long> ids) {
        List<ProductResponse> found = productMapper.selectProductsByIds(ids);
        Map<Long, ProductResponse> products = new HashMap<>();
        for (ProductResponse product : found) {
            products.put(product.getId(), product);
        }
        return products;
    }

    /** 여러 상품의 재고를 UPDATE 한 번으로 바꾼다. */
    @Transactional
    public void changeStocks(List<StockChange> changes) {
        if (changes.isEmpty()) {
            return;
        }
        productMapper.updateStocks(changes);
    }
}
