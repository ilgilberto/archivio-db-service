package info.mandarini.archivio.client.api;

import java.net.URI;

import org.springframework.core.ParameterizedTypeReference;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.http.MediaType;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.web.client.RestClient;
import org.springframework.web.util.UriComponentsBuilder;

import info.mandarini.archivio.client.config.ArchivioDbClientProperties;
import info.mandarini.archivio.client.dto.ImmagineMetadataUpdateRequest;
import info.mandarini.archivio.client.dto.ImmagineRequest;
import info.mandarini.archivio.client.dto.ImmagineResponse;
import info.mandarini.archivio.client.dto.PageResponse;
import info.mandarini.archivio.client.exception.ArchivioDbClientException;

public class ArchivioDbClient {

    private static final ParameterizedTypeReference<PageResponse<ImmagineResponse>> PAGE_TYPE =
            new ParameterizedTypeReference<>() {
            };

    private final RestClient restClient;
    private final String baseUrl;

    public ArchivioDbClient() {
        this(new ArchivioDbClientProperties());
    }

    public ArchivioDbClient(ArchivioDbClientProperties properties) {
        this.baseUrl = properties.getBaseUrl();
        SimpleClientHttpRequestFactory requestFactory = new SimpleClientHttpRequestFactory();
        requestFactory.setConnectTimeout((int) properties.getConnectTimeout().toMillis());
        requestFactory.setReadTimeout((int) properties.getReadTimeout().toMillis());
        this.restClient = RestClient.builder()
                .requestFactory(requestFactory)
                .baseUrl(this.baseUrl)
                .build();
    }

    public PageResponse<ImmagineResponse> search(Long id, String fileName, Integer numberOfRow, int page, int size, String sort) {
        URI uri = UriComponentsBuilder.fromUriString(baseUrl)
                .path("/immagini")
                .queryParamIfPresent("id", java.util.Optional.ofNullable(id))
                .queryParamIfPresent("fileName", java.util.Optional.ofNullable(fileName))
                .queryParamIfPresent("numberOfRow", java.util.Optional.ofNullable(numberOfRow))
                .queryParam("page", page)
                .queryParam("size", size)
                .queryParamIfPresent("sort", java.util.Optional.ofNullable(sort))
                .build(true)
                .toUri();
        return exchange(() -> restClient.get().uri(uri).retrieve().body(PAGE_TYPE));
    }

    public ImmagineResponse getById(Long id) {
        return exchange(() -> restClient.get().uri("/immagini/{id}", id).retrieve().body(ImmagineResponse.class));
    }

    public Integer getNextRowNumber() {
        return exchange(() -> restClient.get().uri("/immagini/next-row").retrieve().body(Integer.class));
    }

    public ImmagineResponse create(ImmagineRequest request) {
        ByteArrayResource fileResource = new ByteArrayResource(request.getData()) {
            @Override
            public String getFilename() {
                return request.getFileName();
            }
        };

        MultiValueMap<String, Object> body = new LinkedMultiValueMap<>();
        body.add("file", fileResource);
        body.add("fileName", request.getFileName());
        body.add("numberOfRow", String.valueOf(request.getNumberOfRow()));

        return exchange(() -> restClient.post()
                .uri("/immagini")
                .contentType(MediaType.MULTIPART_FORM_DATA)
                .body(body)
                .retrieve()
                .body(ImmagineResponse.class));
    }

    public ImmagineResponse replace(Long id, ImmagineRequest request) {
        return exchange(() -> restClient.put()
                .uri("/immagini/{id}", id)
                .contentType(MediaType.APPLICATION_JSON)
                .body(request)
                .retrieve()
                .body(ImmagineResponse.class));
    }

    public ImmagineResponse updateMetadata(Long id, ImmagineMetadataUpdateRequest request) {
        return exchange(() -> restClient.put()
                .uri("/immagini/{id}/metadata", id)
                .contentType(MediaType.APPLICATION_JSON)
                .body(request)
                .retrieve()
                .body(ImmagineResponse.class));
    }

    public void delete(Long id) {
        exchange(() -> {
            restClient.delete().uri("/immagini/{id}", id).retrieve().toBodilessEntity();
            return null;
        });
    }

    private <T> T exchange(ExchangeSupplier<T> supplier) {
        try {
            return supplier.get();
        } catch (Exception ex) {
            throw new ArchivioDbClientException("Errore nell'invocazione del microservizio Archivio DB", ex);
        }
    }

    @FunctionalInterface
    private interface ExchangeSupplier<T> {
        T get();
    }
}
