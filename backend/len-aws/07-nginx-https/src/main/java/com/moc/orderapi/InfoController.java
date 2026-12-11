package com.moc.orderapi;

import jakarta.servlet.http.HttpServletRequest;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.LinkedHashMap;
import java.util.Map;

@RestController
class InfoController {

    @GetMapping("/health")
    String health() {
        return "ok";
    }

    /** Which protocol this request arrived with, from which address, and which headers nginx sent along, as the application sees it. */
    @GetMapping("/caller")
    Map<String, String> caller(HttpServletRequest request) {
        Map<String, String> result = new LinkedHashMap<>();
        result.put("protocol", request.getScheme());
        result.put("callerAddress", request.getRemoteAddr());
        result.put("host", request.getHeader("Host"));
        result.put("xForwardedFor", request.getHeader("X-Forwarded-For"));
        result.put("xForwardedProto", request.getHeader("X-Forwarded-Proto"));
        return result;
    }

    /** Waits some seconds before answering, to test that nginx cuts the connection when the application behind it is too slow. */
    @GetMapping("/slow")
    String slow(@RequestParam int seconds) throws InterruptedException {
        Thread.sleep(seconds * 1000L);
        return "done after " + seconds + " seconds";
    }
}
