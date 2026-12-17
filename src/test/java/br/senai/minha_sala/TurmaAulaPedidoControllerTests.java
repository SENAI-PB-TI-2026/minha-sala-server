package br.senai.minha_sala;

import static org.assertj.core.api.Assertions.assertThat;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT, properties = {
        "spring.datasource.url=jdbc:h2:mem:turma-aula-pedido-tests;DB_CLOSE_DELAY=-1",
        "spring.jpa.hibernate.ddl-auto=create-drop"
})
class TurmaAulaPedidoControllerTests {
    @LocalServerPort
    private int port;

    private final HttpClient client = HttpClient.newHttpClient();

    @Test
    void documentaEExecutaRotasDeTurmasAulasEPedidos() throws Exception {
        var docs = request("GET", "/v3/api-docs", null);
        assertThat(docs.statusCode()).isEqualTo(200);
        assertThat(docs.body()).contains("/turmas", "/turmas/{id}/aulas", "/aulas", "/pedidos-sala", "/pedidos-sala/pendentes");

        var turma = request("POST", "/turmas", "{\"nome\":\"Turma Swagger\",\"curso\":\"Desenvolvimento\",\"quantidadeAlunos\":25}");
        assertThat(turma.statusCode()).isEqualTo(201);
        String turmaPath = pathFrom(turma);
        assertThat(request("GET", turmaPath, null).statusCode()).isEqualTo(200);

        var aula = request("POST", "/aulas", "{\"turmaId\":1,\"docente\":\"Ana Souza\",\"data\":\"2026-12-10\",\"inicio\":\"08:00\",\"fim\":\"09:30\"}");
        assertThat(aula.statusCode()).isEqualTo(201);
        String aulaPath = pathFrom(aula);
        assertThat(request("GET", aulaPath, null).statusCode()).isEqualTo(200);
        assertThat(request("GET", "/turmas/1/aulas", null).body()).contains("Ana Souza");

        var pedido = request("POST", "/pedidos-sala", "{\"aulaId\":1,\"solicitante\":\"Eduardo\",\"necessidade\":\"Projetor\"}");
        assertThat(pedido.statusCode()).isEqualTo(201);
        assertThat(request("GET", "/pedidos-sala/pendentes", null).body()).contains("PENDENTE", "Projetor");
        assertThat(request("GET", pathFrom(pedido), null).statusCode()).isEqualTo(200);
        assertThat(request("POST", "/pedidos-sala", "{\"aulaId\":9999,\"solicitante\":\"Eduardo\",\"necessidade\":\"Projetor\"}").statusCode()).isEqualTo(404);
    }

    private String pathFrom(HttpResponse<String> response) {
        return URI.create(response.headers().firstValue("Location").orElseThrow()).getPath();
    }

    private HttpResponse<String> request(String method, String path, String body) throws Exception {
        return client.send(HttpRequest.newBuilder(URI.create("http://localhost:" + port + path))
                .header("Content-Type", "application/json")
                .method(method, body == null ? HttpRequest.BodyPublishers.noBody() : HttpRequest.BodyPublishers.ofString(body))
                .build(), HttpResponse.BodyHandlers.ofString());
    }
}
