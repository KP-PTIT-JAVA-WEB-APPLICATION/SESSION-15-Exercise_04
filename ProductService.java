import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class ProductService {

    @Autowired
    private ProductRepository productRepository;

    public String applyDiscount(
            String categoryName,
            Double discountPercentage
    ) {

        // =========================
        // Bẫy 1 - Discount âm hoặc >100
        // =========================
        if (discountPercentage < 0
                || discountPercentage > 100) {

            throw new IllegalArgumentException(
                    "Phần trăm giảm giá phải nằm trong khoảng 0 - 100"
            );
        }

        // =========================
        // Kiểm tra sản phẩm tồn tại
        // =========================
        long totalProducts =
                productRepository
                        .countByCategoryAndStatus(
                                categoryName,
                                "ACTIVE"
                        );

        // =========================
        // Bẫy 2 - Danh mục rỗng
        // =========================
        if (totalProducts == 0) {

            throw new RuntimeException(
                    "Không tìm thấy sản phẩm nào để cập nhật"
            );
        }

        // =========================
        // UPDATE hàng loạt
        // =========================
        int updatedRows =
                productRepository
                        .updatePriceByCategory(
                                categoryName,
                                discountPercentage
                        );

        return "Cập nhật giá thành công cho "
                + updatedRows
                + " sản phẩm";
    }
}