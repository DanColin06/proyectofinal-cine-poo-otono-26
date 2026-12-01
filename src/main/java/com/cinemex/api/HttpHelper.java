package com.cinemex.api;

import java.io.IOException;
import java.net.ConnectException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpConnectTimeoutException;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.net.http.HttpTimeoutException;
import java.nio.channels.UnresolvedAddressException;
import java.time.Duration;
import java.util.Map;

/**
 * Hace peticiones GET con java.net.http.HttpClient y traduce los errores
 * a mensajes claros para el usuario. Lo usan los dos clientes de API.
 */
class HttpHelper {

    private static final HttpClient CLIENT = HttpClient.newBuilder()
            .connectTimeout(Duration.ofSeconds(8))
            .build();

    private HttpHelper() {
    }

    /** Devuelve el cuerpo de la respuesta (JSON) si el código HTTP es 200. */
    static String get(String url, Map<String, String> headers, String serviceName) throws ApiException {
        HttpRequest.Builder builder = HttpRequest.newBuilder()
                .uri(URI.create(url))
                .timeout(Duration.ofSeconds(15))
                .header("Accept", "application/json")
                .GET();
        headers.forEach(builder::header);

        HttpResponse<String> response;
        try {
            response = CLIENT.send(builder.build(), HttpResponse.BodyHandlers.ofString());
        } catch (ConnectException | HttpConnectTimeoutException e) {
            throw new ApiException("No se pudo conectar con " + serviceName
                    + ". Revisa tu conexión a internet o que el servicio esté encendido.", e);
        } catch (HttpTimeoutException e) {
            throw new ApiException(serviceName + " tardó demasiado en responder. Intenta de nuevo.", e);
        } catch (IOException | UnresolvedAddressException e) {
            throw new ApiException("Sin conexión con " + serviceName + ". Revisa tu internet.", e);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new ApiException("La consulta a " + serviceName + " se canceló.", e);
        } catch (IllegalArgumentException e) {
            throw new ApiException("La dirección de " + serviceName + " en config.properties no es válida.", e);
        }

        int code = response.statusCode();
        if (code == 200) {
            return response.body();
        }
        if (code == 401) {
            throw new ApiException("La llave de " + serviceName + " es inválida. Revisa config.properties.");
        }
        if (code == 404) {
            throw new ApiException("No se encontró la información solicitada en " + serviceName + ".");
        }
        throw new ApiException(serviceName + " respondió con un error (HTTP " + code + "). Intenta más tarde.");
    }
}
