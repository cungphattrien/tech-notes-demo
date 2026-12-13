package vn.moc.orderapi;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class DiscountController {

    public record Result(long total, long discount, long payable, long threshold, int percent) {
    }

    private final DiscountService service;

    public DiscountController(DiscountService service) {
        this.service = service;
    }

    @GetMapping("/discount")
    public Result calculate(@RequestParam long total) {
        long discount = service.calculateDiscount(total);
        return new Result(total, discount, total - discount, service.rule().threshold(), service.rule().percent());
    }
}
