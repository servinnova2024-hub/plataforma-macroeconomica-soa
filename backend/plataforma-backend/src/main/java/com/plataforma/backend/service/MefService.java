
package com.plataforma.backend.service;

import java.io.IOException;
import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.Duration;

import org.springframework.stereotype.Service;

@Service
public class MefService {

    private static final String URL_BASE =
            "https://api.datosabiertos.mef.gob.pe/"
            + "DatosAbiertos/v1/datastore_search";

    private static final String RESOURCE_ID =
            "d8052fcc-f68d-465f-88f1-3ba226325bbf";

    private final HttpClient cliente = HttpClient.newBuilder()
            .connectTimeout(Duration.ofSeconds(30))
            .build();

    // Consulta de ejecución del gasto con filtro por departamento.
    public String consultarEjecucionGasto(String departamento)
            throws IOException, InterruptedException {

        String url = URL_BASE
                + "?resource_id=" + RESOURCE_ID
                + "&limit=100";

        if (departamento != null && !departamento.isBlank()) {

            String filtros = "{\"DEPARTAMENTO_EJECUTORA_NOMBRE\":\""
                    + escaparJson(departamento.trim().toUpperCase())
                    + "\"}";

            url += "&filters=" + codificar(filtros);
        }

        System.out.println("CONSULTA MEF: " + url);

        return enviarSolicitud(url);
    }

    // Enviar solicitud HTTP al servicio del MEF.
    private String enviarSolicitud(String url)
            throws IOException, InterruptedException {

        HttpRequest solicitud = HttpRequest.newBuilder()
                .uri(URI.create(url))
                .timeout(Duration.ofSeconds(90))
                .GET()
                .header("Accept", "application/json")
                .build();

        HttpResponse<String> respuesta = cliente.send(
                solicitud,
                HttpResponse.BodyHandlers.ofString()
        );

        if (respuesta.statusCode() != 200) {

            System.out.println("ERROR HTTP DEL MEF: "
                    + respuesta.statusCode());

            System.out.println("RESPUESTA DEL MEF: "
                    + respuesta.body());

            System.out.println("URL CONSULTADA: " + url);

            throw new IOException(
                    "Error de conexión con el MEF. Código HTTP: "
                    + respuesta.statusCode()
            );
        }

        return respuesta.body();
    }

    // Codificar filtros para utilizarlos en la URL.
    private String codificar(String texto) {

        return URLEncoder.encode(
                texto,
                StandardCharsets.UTF_8
        );
    }

    // Evitar problemas con caracteres especiales del JSON.
    private String escaparJson(String texto) {

        return texto.replace("\\", "\\\\")
                    .replace("\"", "\\\"");
    }
}
