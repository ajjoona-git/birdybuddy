package com.birdybuddy.domain.weather.client;

import com.birdybuddy.domain.weather.config.KmaWeatherSettings;
import com.birdybuddy.domain.weather.dto.KmaAmosFetchResult;
import com.birdybuddy.domain.weather.dto.KmaAmosObservation;
import com.birdybuddy.domain.weather.dto.KmaMetarFetchResult;
import com.birdybuddy.domain.weather.dto.KmaMetarObservation;
import com.birdybuddy.domain.weather.exception.KmaWeatherApiException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import org.springframework.web.util.UriBuilder;
import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.Node;
import org.w3c.dom.NodeList;
import org.xml.sax.InputSource;

import java.net.URI;
import java.io.StringReader;
import java.time.OffsetDateTime;
import java.time.Clock;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

import javax.xml.parsers.DocumentBuilderFactory;

@Component
public class KmaWeatherApiClient {

    private static final DateTimeFormatter API_TIME_FORMAT = DateTimeFormatter.ofPattern("yyyyMMddHHmm");
    private static final ZoneId KOREA_ZONE = ZoneId.of("Asia/Seoul");

    private final RestClient restClient;
    private final ObjectMapper objectMapper;
    private final KmaWeatherSettings settings;
    private final Clock clock;

    public KmaWeatherApiClient(RestClient kmaApiHubRestClient, ObjectMapper objectMapper, KmaWeatherSettings settings) {
        this.restClient = kmaApiHubRestClient;
        this.objectMapper = objectMapper;
        this.settings = settings;
        this.clock = Clock.system(KOREA_ZONE);
    }

    public KmaAmosFetchResult fetchLatestAmosRaw() {
        validateAuthKey();

        LocalDateTime requestedAt = LocalDateTime.now(clock);
        String rawResponse = restClient.get()
                .uri(uriBuilder -> buildAmosUri(uriBuilder, requestedAt))
                .retrieve()
                .body(String.class);

        if (rawResponse == null || rawResponse.isBlank()) {
            throw new KmaWeatherApiException("KMA AMOS API returned an empty response.");
        }

        return new KmaAmosFetchResult(
                requestedAt,
                settings.airportStationCode(),
                settings.amosLookbackMinutes(),
                parseAmosObservation(rawResponse),
                rawResponse
        );
    }

    public KmaMetarFetchResult fetchLatestMetar() {
        validateAuthKey();

        LocalDateTime requestedAt = LocalDateTime.now(clock);
        String rawResponse = restClient.get()
                .uri(this::buildMetarUri)
                .retrieve()
                .body(String.class);

        if (rawResponse == null || rawResponse.isBlank()) {
            throw new KmaWeatherApiException("KMA METAR API returned an empty response.");
        }

        return new KmaMetarFetchResult(
                requestedAt,
                settings.airportIcaoCode(),
                parseMetarObservation(rawResponse),
                rawResponse
        );
    }

    private URI buildAmosUri(UriBuilder uriBuilder, LocalDateTime requestedAt) {
        return uriBuilder
                .path("/api/typ01/url/amos.php")
                .queryParam("tm", requestedAt.format(API_TIME_FORMAT))
                .queryParam("dtm", settings.amosLookbackMinutes())
                .queryParam("stn", settings.airportStationCode())
                .queryParam("help", 0)
                .queryParam("authKey", settings.authKey())
                .build();
    }

    private URI buildMetarUri(UriBuilder uriBuilder) {
        return uriBuilder
                .path("/api/typ02/openApi/AmmIwxxmService/getMetar")
                .queryParam("pageNo", 1)
                .queryParam("numOfRows", settings.metarNumOfRows())
                .queryParam("dataType", "JSON")
                .queryParam("icao", settings.airportIcaoCode())
                .queryParam("authKey", settings.authKey())
                .build();
    }

    private KmaMetarObservation parseMetarObservation(String rawResponse) {
        try {
            JsonNode root = objectMapper.readTree(rawResponse);
            String resultCode = root.path("response").path("header").path("resultCode").asText(null);
            if (resultCode != null && !"00".equals(resultCode)) {
                throw new KmaWeatherApiException("KMA METAR API returned resultCode=%s".formatted(resultCode));
            }

            JsonNode itemNode = root.path("response").path("body").path("items").path("item");

            if (itemNode.isMissingNode() || itemNode.isNull()) {
                throw new KmaWeatherApiException("KMA METAR API response does not contain items.");
            }

            JsonNode firstItem = itemNode.isArray() ? itemNode.path(0) : itemNode;
            if (firstItem.isMissingNode() || firstItem.isNull()) {
                throw new KmaWeatherApiException("KMA METAR API response does not contain a METAR item.");
            }

            String metarXml = firstItem.path("metarMsg").asText(null);
            if (metarXml == null || metarXml.isBlank()) {
                throw new KmaWeatherApiException("KMA METAR API response does not contain metarMsg.");
            }

            return parseMetarXml(metarXml);
        } catch (KmaWeatherApiException exception) {
            throw exception;
        } catch (Exception exception) {
            throw new KmaWeatherApiException("Failed to parse KMA METAR API response.", exception);
        }
    }

    private KmaAmosObservation parseAmosObservation(String rawResponse) {
        String latestDataLine = rawResponse.lines()
                .map(String::trim)
                .filter(line -> !line.isBlank())
                .filter(line -> !line.startsWith("#"))
                .reduce((first, second) -> second)
                .orElseThrow(() -> new KmaWeatherApiException("KMA AMOS API response does not contain a data row."));

        String[] tokens = latestDataLine.split("\\s+");
        if (tokens.length < 27) {
            throw new KmaWeatherApiException("KMA AMOS API response row has an unexpected format.");
        }

        return new KmaAmosObservation(
                parseNullableInteger(tokens[0]),
                parseApiObservedAt(tokens[1]),
                parseTenthsAsDouble(tokens[7]),
                parseNullableInteger(tokens[9]),
                parseTenthsAsDouble(tokens[10]),
                parseTenthsAsDouble(tokens[11]),
                parseNullableInteger(tokens[15]),
                parseTenthsAsDouble(tokens[18]),
                parseNullableInteger(tokens[21]),
                parseTenthsAsDouble(tokens[24])
        );
    }

    private KmaMetarObservation parseMetarXml(String metarXml) throws Exception {
        Document document = createSecureDocumentBuilderFactory()
                .newDocumentBuilder()
                .parse(new InputSource(new StringReader(metarXml)));

        Element rootElement = document.getDocumentElement();
        String presentWeather = parsePresentWeather(rootElement);

        return new KmaMetarObservation(
                firstNonBlank(
                        findNestedText(rootElement, "aerodrome", "designator"),
                        findNestedText(rootElement, "aerodrome", "locationIndicatorICAO"),
                        settings.airportIcaoCode()
                ),
                parseIsoObservedAt(firstNonBlank(
                        findNestedText(rootElement, "observationTime", "timePosition"),
                        findNestedText(rootElement, "issueTime", "timePosition")
                )),
                parseNullableDouble(findFirstText(rootElement, "airTemperature")),
                parseNullableInteger(findFirstText(rootElement, "meanWindDirection")),
                parseNullableDouble(findFirstText(rootElement, "meanWindSpeed")),
                presentWeather != null ? presentWeather : parseCavok(rootElement),
                metarXml
        );
    }

    private DocumentBuilderFactory createSecureDocumentBuilderFactory() throws Exception {
        DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance();
        factory.setNamespaceAware(true);
        factory.setFeature("http://apache.org/xml/features/disallow-doctype-decl", true);
        factory.setFeature("http://xml.org/sax/features/external-general-entities", false);
        factory.setFeature("http://xml.org/sax/features/external-parameter-entities", false);
        factory.setXIncludeAware(false);
        factory.setExpandEntityReferences(false);
        return factory;
    }

    private LocalDateTime parseApiObservedAt(String value) {
        if (value == null || value.isBlank()) {
            return null;
        }
        return LocalDateTime.parse(value.trim(), API_TIME_FORMAT);
    }

    private LocalDateTime parseIsoObservedAt(String value) {
        if (value == null || value.isBlank()) {
            return null;
        }

        try {
            return OffsetDateTime.parse(value.trim()).atZoneSameInstant(KOREA_ZONE).toLocalDateTime();
        } catch (Exception ignored) {
        }

        String normalized = value.trim().replace("Z", "");
        if (normalized.length() >= 19) {
            return LocalDateTime.parse(normalized.substring(0, 19));
        }
        return null;
    }

    private String parsePresentWeather(Element rootElement) {
        NodeList nodeList = rootElement.getElementsByTagNameNS("*", "presentWeather");
        if (nodeList.getLength() == 0) {
            return null;
        }

        List<String> values = new ArrayList<>();
        for (int index = 0; index < nodeList.getLength(); index++) {
            Node node = nodeList.item(index);
            if (!(node instanceof Element element)) {
                continue;
            }

            String value = firstNonBlank(
                    element.getAttributeNS("http://www.w3.org/1999/xlink", "title"),
                    element.getAttribute("xlink:title"),
                    element.getTextContent() == null ? null : element.getTextContent().trim(),
                    element.getAttributeNS("http://www.w3.org/1999/xlink", "href"),
                    element.getAttribute("xlink:href")
            );

            if (value != null) {
                values.add(value);
            }
        }

        return values.isEmpty() ? null : String.join(", ", values);
    }

    private String parseCavok(Element rootElement) {
        Element observationElement = findFirstElement(rootElement, "MeteorologicalAerodromeObservation");
        if (observationElement == null) {
            return null;
        }

        return "true".equalsIgnoreCase(observationElement.getAttribute("cloudAndVisibilityOK")) ? "CAVOK" : null;
    }

    private String findNestedText(Element rootElement, String parentLocalName, String childLocalName) {
        Element parent = findFirstElement(rootElement, parentLocalName);
        return parent == null ? null : findFirstText(parent, childLocalName);
    }

    private String findFirstText(Element rootElement, String localName) {
        Element element = findFirstElement(rootElement, localName);
        if (element == null) {
            return null;
        }

        String text = element.getTextContent();
        if (text == null) {
            return null;
        }
        String trimmed = text.trim();
        return trimmed.isBlank() ? null : trimmed;
    }

    private Element findFirstElement(Node node, String localName) {
        if (node == null) {
            return null;
        }

        if (node instanceof Element element && localName.equals(element.getLocalName())) {
            return element;
        }

        NodeList children = node.getChildNodes();
        for (int index = 0; index < children.getLength(); index++) {
            Element match = findFirstElement(children.item(index), localName);
            if (match != null) {
                return match;
            }
        }
        return null;
    }

    private Double parseTenthsAsDouble(String value) {
        Double parsed = parseNullableDouble(value);
        if (parsed == null) {
            return null;
        }
        return parsed / 10.0;
    }

    private Double parseNullableDouble(String value) {
        if (value == null || value.isBlank()) {
            return null;
        }
        try {
            double parsed = Double.parseDouble(value.trim());
            return parsed <= -9999 ? null : parsed;
        } catch (NumberFormatException exception) {
            return null;
        }
    }

    private Integer parseNullableInteger(String value) {
        if (value == null || value.isBlank()) {
            return null;
        }
        try {
            int parsed = Integer.parseInt(value.trim());
            return parsed <= -9999 ? null : parsed;
        } catch (NumberFormatException exception) {
            return null;
        }
    }

    private String firstNonBlank(String... values) {
        for (String value : values) {
            if (value != null && !value.isBlank()) {
                return value;
            }
        }
        return null;
    }

    private void validateAuthKey() {
        if (settings.authKey() == null || settings.authKey().isBlank()) {
            throw new KmaWeatherApiException("KMA API Hub auth key is not configured.");
        }
    }
}
