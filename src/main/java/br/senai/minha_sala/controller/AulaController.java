package br.senai.minha_sala.controller;

import br.senai.minha_sala.dto.AulaRequest;
import br.senai.minha_sala.dto.AulaResponse;
import br.senai.minha_sala.service.AulaService;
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
@RequestMapping("/aulas")
@Tag(name = "Aulas", description = "Cadastro e consulta de aulas")
public class AulaController {
    private final AulaService aulaService;

    public AulaController(AulaService aulaService) {
        this.aulaService = aulaService;
    }

    @GetMapping
    @Operation(summary = "Lista as aulas", description = "Retorna todas as aulas cadastradas.")
    public List<AulaResponse> listar() {
        return aulaService.listar();
    }

    @GetMapping("/{id}")
    @Operation(summary = "Busca uma aula", description = "Retorna a aula pelo ID; responde 404 se não existir.")
    public AulaResponse buscarPorId(@PathVariable Long id) {
        return aulaService.buscarPorId(id);
    }

    @PostMapping
    @Operation(summary = "Cadastra uma aula", description = "A turma informada deve existir e o horário de fim deve ser posterior ao início. Retorna 201 com Location.")
    public ResponseEntity<AulaResponse> criar(@Valid @RequestBody AulaRequest dados) {
        AulaResponse criada = aulaService.criar(dados);
        URI location = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}").buildAndExpand(criada.id()).toUri();
        return ResponseEntity.created(location).body(criada);
    }
}
