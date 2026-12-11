package mutuku.invoicingportal.BcProxy.component;

import mutuku.invoicingportal.exception.BcException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.client.ResourceAccessException;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientResponseException;
import org.xml.sax.InputSource;

import javax.xml.parsers.DocumentBuilderFactory;
import java.io.StringReader;
import java.net.URI;
import java.nio.charset.StandardCharsets;

@Component
public class BcSoapClient {

    private final RestClient client;
    private final URI url;
    private final String ns;

    public BcSoapClient(@Value("${bc.soap-url}") String soapUrl,
                        @Value("${bc.soap-namespace}") String ns,
                        @Value("${bc.username}") String user,
                        @Value("${bc.password}") String pass) {
        SimpleClientHttpRequestFactory factory = new SimpleClientHttpRequestFactory();
        factory.setConnectTimeout(5_000);
        factory.setReadTimeout(120_000);

        this.client = RestClient.builder()
                .requestFactory(factory)
                .defaultHeaders(h -> h.setBasicAuth(user, pass))
                .build();
        this.url = URI.create(soapUrl);
        this.ns = ns;
    }

    /** Calls one codeunit procedure that takes a single Text parameter and returns Text. */
    public String call(String operation, String paramName, String value) {
        String envelope = """
                <?xml version="1.0" encoding="utf-8"?>
                <soap:Envelope xmlns:soap="http://schemas.xmlsoap.org/soap/envelope/">
                  <soap:Body>
                    <%1$s xmlns="%2$s"><%3$s>%4$s</%3$s></%1$s>
                  </soap:Body>
                </soap:Envelope>""".formatted(operation, ns, paramName, escape(value));

        try {
            String response = client.post().uri(url)
                    .contentType(new MediaType("text", "xml", StandardCharsets.UTF_8))
                    .header("SOAPAction", ns + ":" + operation)
                    .body(envelope)
                    .retrieve()
                    .body(String.class);

            String result = firstText(response, "return_value");
            if (result == null) throw new BcException("Empty response from Business Central");
            return result;

        } catch (RestClientResponseException e) {
            // BC returns HTTP 500 with a SOAP Fault whose faultstring is your AL Error() text
            String fault = firstText(e.getResponseBodyAsString(), "faultstring");
            throw new BcException(fault != null ? fault : "BC returned HTTP " + e.getStatusCode().value());
        } catch (ResourceAccessException e) {
            throw new BcException("Cannot reach Business Central: " + e.getMessage());
        }
    }

    private static String escape(String s) {
        return s.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;");
    }

    private static String firstText(String xml, String localName) {
        try {
            DocumentBuilderFactory f = DocumentBuilderFactory.newInstance();
            f.setNamespaceAware(true);
            f.setFeature("http://apache.org/xml/features/disallow-doctype-decl", true); // block XXE
            var doc = f.newDocumentBuilder().parse(new InputSource(new StringReader(xml)));
            var nodes = doc.getElementsByTagNameNS("*", localName);
            return nodes.getLength() == 0 ? null : nodes.item(0).getTextContent();
        } catch (Exception e) {
            return null;
        }
    }
}