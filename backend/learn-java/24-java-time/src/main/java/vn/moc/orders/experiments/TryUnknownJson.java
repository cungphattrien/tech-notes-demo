package vn.moc.orders.experiments;

import java.util.List;
import tools.jackson.core.JacksonException;
import tools.jackson.core.type.TypeReference;
import tools.jackson.databind.json.JsonMapper;
import vn.moc.orders.OrderJson;

// A JSON file that is not what we think: an extra field, a mistyped status, a missing item list, a syntax error.
public class TryUnknownJson {

    public static void main(String[] args) {
        JsonMapper mapper = JsonMapper.builder().build();
        String[] scenario = {
            "extra field kitchen",  "[{\"customer\":\"Lan\",\"status\":\"PAID\",\"kitchen\":\"ít ngọt\",\"lines\":[]}]",
            "status PAI",   "[{\"customer\":\"Lan\",\"status\":\"PAI\",\"lines\":[]}]",
            "missing lines",       "[{\"customer\":\"Lan\",\"status\":\"NEW\"}]",
            "missing comma",   "[{\"customer\":\"Lan\" \"status\":\"NEW\"}]",
        };
        for (int i = 0; i < scenario.length; i += 2) {
            try {
                List<OrderJson> list = mapper.readValue(scenario[i + 1], new TypeReference<List<OrderJson>>() { });
                System.out.println(scenario[i] + " -> read: " + list);
            } catch (JacksonException e) {
                System.out.println(scenario[i] + " -> " + e.getClass().getSimpleName() + ": " + e.getOriginalMessage()
                        + " (line " + e.getLocation().getLineNr() + ", column " + e.getLocation().getColumnNr() + ")");
            }
        }
        System.out.println("Is JacksonException a RuntimeException? " + RuntimeException.class.isAssignableFrom(JacksonException.class));
    }
}
