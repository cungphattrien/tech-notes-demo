package com.moc.orderapi;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.net.InetAddress;
import java.net.UnknownHostException;
import java.util.Map;

@RestController
class InfoController {

    /** The shop name is read from the environment variable MOC_SHOP_NAME (Spring maps it to moc.shop-name); if it is not set, "Moc" is used. */
    @Value("${moc.shop-name:Moc}")
    private String shopName;

    @GetMapping("/health")
    String health() {
        return "ok";
    }

    /** Tells which machine the application runs on, with which Java: inside a container, "host" is the container id. */
    @GetMapping("/info")
    Map<String, String> info() throws UnknownHostException {
        return Map.of(
                "shop", shopName,
                "host", InetAddress.getLocalHost().getHostName(),
                "java", System.getProperty("java.version"));
    }

    @GetMapping("/orders/{id}")
    Map<String, Object> order(@org.springframework.web.bind.annotation.PathVariable long id) {
        return Map.of("id", id, "customer", "Lan", "item", "Milk coffee", "quantity", 2);
    }
}
