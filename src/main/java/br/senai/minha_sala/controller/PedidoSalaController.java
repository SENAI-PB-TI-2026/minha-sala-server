package br.senai.minha_sala.controller;

import br.senai.minha_sala.dto.PedidoSalaRequest;
import br.senai.minha_sala.dto.PedidoSalaPendenteResponse;
import br.senai.minha_sala.dto.PedidoSalaResponse;
import br.senai.minha_sala.service.PedidoSalaService;
import jakarta.validation.Valid;
import java.net.URI;
import java.util.List;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;

@RestController
@RequestMapping("/pedidos-sala")
@Tag(name = "Pedidos de sala", description = "Solicitações de sala vinculadas a aulas. O sistema ainda não possui campo ou rota de prazo.")
public class PedidoSalaController {
    private final PedidoSalaService pedidoSalaService;

    public PedidoSalaController(PedidoSalaService pedidoSalaService) {
        this.pedidoSalaService = pedidoSalaService;
    }

    @GetMapping
    @Operation(summary = "Lista os pedidos de sala", description = "Retorna todos os pedidos cadastrados.")
    public List<PedidoSalaResponse> listar() {
        return pedidoSalaService.listar();
    }

    @GetMapping("/pendentes")
    @Operation(summary = "Lista os pedidos pendentes", description = "Retorna pedidos com status PENDENTE e os dados da aula associada.")
    public List<PedidoSalaPendenteResponse> listarPendentes() {
        return pedidoSalaService.listarPendentes();
    }

    @GetMapping("/{id}")
    @Operation(summary = "Busca um pedido de sala", description = "Retorna o pedido pelo ID; responde 404 se não existir.")
    public PedidoSalaResponse buscarPorId(@PathVariable Long id) {
        return pedidoSalaService.buscarPorId(id);
    }

    @PostMapping
    @Operation(summary = "Cria um pedido de sala", description = "A aula informada deve existir. O novo pedido começa com status PENDENTE e retorna 201 com Location.")
    public ResponseEntity<PedidoSalaResponse> criar(@Valid @RequestBody PedidoSalaRequest dados) {
        PedidoSalaResponse criado = pedidoSalaService.criar(dados);
        URI location = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}").buildAndExpand(criado.id()).toUri();
        return ResponseEntity.created(location).body(criado);
    }
}
