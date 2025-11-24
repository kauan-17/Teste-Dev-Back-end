package br.com.kauan.receitas.controller;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.client.RestTemplate;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.web.client.HttpStatusCodeException;
import org.springframework.web.client.ResourceAccessException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.core.JsonProcessingException;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.Map;
import java.util.List;

@RestController
@RequestMapping("/api")
@CrossOrigin(origins = "http://localhost:4200")
public class ReceitasController {

    private static final Logger log = LoggerFactory.getLogger(ReceitasController.class);
    private static final List<String> AVAILABLE_QUERIES = List.of(
            "carrot","broccoli","asparagus","cauliflower","corn","cucumber","green pepper","lettuce","mushrooms","onion","potato","pumpkin","red pepper","tomato","beetroot","brussel sprouts","peas","zucchini","radish","sweet potato","artichoke","leek","cabbage","celery","chili","garlic","basil","coriander","parsley","dill","rosemary","oregano","cinnamon","saffron","green bean","bean","chickpea","lentil","apple","apricot","avocado","banana","blackberry","blackcurrant","blueberry","boysenberry","cherry","coconut","fig","grape","grapefruit","kiwifruit","lemon","lime","lychee","mandarin","mango","melon","nectarine","orange","papaya","passion fruit","peach","pear","pineapple","plum","pomegranate","quince","raspberry","strawberry","watermelon","salad","pizza","pasta","popcorn","lobster","steak","bbq","pudding","hamburger","pie","cake","sausage","tacos","kebab","poutine","seafood","chips","fries","masala","paella","som tam","chicken","toast","marzipan","tofu","ketchup","hummus","chili","maple syrup","parma ham","fajitas","champ","lasagna","poke","chocolate","croissant","arepas","bunny chow","pierogi","donuts","rendang","sushi","ice cream","duck","curry","beef","goat","lamb","turkey","pork","fish","crab","bacon","ham","pepperoni","salami","ribs"
    );

    @GetMapping("/receitas")
    public ResponseEntity<?> search(@RequestParam("dish") String dish) {
        try {
            if (dish == null || dish.trim().isEmpty()) {
                return ResponseEntity.badRequest().body(Map.of(
                        "status", 400,
                        "error", "Bad Request",
                        "message", "Parâmetro 'dish' é obrigatório",
                        "path", "/api/receitas"
                ));
            }
            String q = URLEncoder.encode(dish.trim(), StandardCharsets.UTF_8);
            String url = "https://forkify-api.herokuapp.com/api/search?q=" + q;
            SimpleClientHttpRequestFactory rf = new SimpleClientHttpRequestFactory();
            rf.setConnectTimeout(5000);
            rf.setReadTimeout(10000);
            RestTemplate rt = new RestTemplate(rf);
            HttpHeaders headers = new HttpHeaders();
            headers.set(HttpHeaders.USER_AGENT, "receitas-service/1.0");
            headers.set(HttpHeaders.ACCEPT, MediaType.APPLICATION_JSON_VALUE);
            ResponseEntity<String> external = rt.exchange(url, HttpMethod.GET, new HttpEntity<>(headers), String.class);
            String body = external.getBody();
            ObjectMapper mapper = new ObjectMapper();
            Map<?, ?> resp = mapper.readValue(body, Map.class);
            return ResponseEntity.ok(resp);
        } catch (HttpStatusCodeException ex) {
            int status = ex.getStatusCode().value();
            String raw = ex.getResponseBodyAsString();
            String msg = raw;
            try {
                ObjectMapper mapper = new ObjectMapper();
                Map<?, ?> m = mapper.readValue(raw, Map.class);
                Object em = m.get("error");
                if (em != null) msg = em.toString();
            } catch (JsonProcessingException ignore) {}

            if (status == HttpStatus.BAD_REQUEST.value() && msg != null && msg.toLowerCase().contains("couldn't find recipe")) {
                return ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of(
                        "status", 404,
                        "error", "Nenhuma receita encontrada",
                        "message", "Nenhuma receita encontrada para '" + dish.trim() + "'. Consulte as consultas disponíveis.",
                        "available_queries", AVAILABLE_QUERIES,
                        "path", "/api/receitas"
                ));
            }
            String ptMsg = switch (status) {
                case 400 -> "Requisição inválida ao serviço externo";
                case 404 -> "Recurso não encontrado no serviço externo";
                case 429 -> "Muitas solicitações ao serviço externo";
                case 500 -> "Erro interno no serviço externo";
                case 502 -> "Gateway inválido do serviço externo";
                case 503 -> "Serviço externo indisponível";
                case 504 -> "Tempo de resposta esgotado no serviço externo";
                default -> "Falha ao consultar serviço externo";
            };
            log.error("Falha externa ({}): {}", status, msg);
            return ResponseEntity.status(status).body(Map.of(
                    "status", status,
                    "error", ptMsg,
                    "message", msg,
                    "path", "/api/receitas"
            ));
        } catch (ResourceAccessException ex) {
            String msg = ex.getMessage() != null ? ex.getMessage() : "Conexão falhou ou tempo esgotado";
            log.error("Indisponibilidade/timeout: {}", msg);
            return ResponseEntity.status(503).body(Map.of(
                    "status", 503,
                    "error", "Serviço externo indisponível ou tempo esgotado",
                    "message", msg,
                    "path", "/api/receitas"
            ));
        } catch (JsonProcessingException ex) {
            String msg = ex.getMessage() != null ? ex.getMessage() : "Resposta inválida do serviço externo";
            log.error("JSON inválido: {}", msg);
            return ResponseEntity.status(502).body(Map.of(
                    "status", 502,
                    "error", "Gateway inválido",
                    "message", msg,
                    "path", "/api/receitas"
            ));
        } catch (Exception ex) {
            String msg = ex.getMessage() != null ? ex.getMessage() : "Erro ao consultar receitas";
            log.error("Falha ao consultar Forkify: {}", msg);
            return ResponseEntity.status(500).body(Map.of(
                    "status", 500,
                    "error", "Erro interno",
                    "message", msg,
                    "path", "/api/receitas"
            ));
        }
    }
}