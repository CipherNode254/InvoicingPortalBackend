package mutuku.invoicingportal.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.*;
import org.springframework.http.MediaType;
import org.springframework.web.client.RestClient;
import java.util.List;

@Configuration
public class BcClientConfig {

    @Bean
    RestClient bcRestClient(@Value("${bc.base-url}") String baseUrl,
                            @Value("${bc.username}") String user,
                            @Value("${bc.password}") String pass) {
        return RestClient.builder()
                .baseUrl(baseUrl)
                .defaultHeaders(h -> {
                    h.setBasicAuth(user, pass);
                    h.setAccept(List.of(MediaType.APPLICATION_JSON));
                })
                .build();
    }
}