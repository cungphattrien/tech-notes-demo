package com.moc.orderapi;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
class OrderController {

    @GetMapping("/health")
    String health() {
        return "ok";
    }

    /** Calculates the amount to pay for an order with a given subtotal. */
    @GetMapping("/calculate-total")
    Map<String, Long> calculateTotal(@RequestParam long subtotal) {
        return Map.of("subtotal", subtotal, "payable", TotalCalculator.calculate(subtotal));
    }
}
