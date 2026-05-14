import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
public class OrderController {

    @Autowired
    private OrderService orderService;

    @GetMapping("/orders")
    public String orderHistory(
            @RequestParam(defaultValue = "0")
            int page,

            @RequestParam(defaultValue = "10")
            int size,

            @RequestParam(defaultValue = "ALL")
            String status,

            @RequestParam(defaultValue = "createdAt")
            String sortBy,

            @RequestParam(defaultValue = "desc")
            String direction,

            Model model
    ) {

        // Giả lập user đang đăng nhập
        Long userId = 1L;

        Page<Order> orderPage =
                orderService.getOrderHistory(
                        userId,
                        status,
                        page,
                        size,
                        sortBy,
                        direction
                );

        model.addAttribute(
                "orders",
                orderPage.getContent()
        );

        model.addAttribute(
                "currentPage",
                orderPage.getNumber()
        );

        model.addAttribute(
                "totalPages",
                orderPage.getTotalPages()
        );

        model.addAttribute(
                "totalItems",
                orderPage.getTotalElements()
        );

        model.addAttribute(
                "status",
                status
        );

        model.addAttribute(
                "sortBy",
                sortBy
        );

        model.addAttribute(
                "direction",
                direction
        );

        return "order-history";
    }
}