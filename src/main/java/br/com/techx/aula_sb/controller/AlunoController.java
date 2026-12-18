package br.com.techx.aula_sb.controller;

import br.com.techx.aula_sb.dto.AlunoRequest;
import br.com.techx.aula_sb.dto.AlunoResponse;
import br.com.techx.aula_sb.service.AlunoService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;

import java.util.LinkedHashMap;
import java.util.Map;

@SecurityRequirement(name = "bearerAuth")
@RestController
@RequestMapping("/alunos")
public class AlunoController {

    @Autowired
    private AlunoService alunoService;

    @GetMapping
    public ResponseEntity<Map<String, Object>> getAll(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int limit,
            @RequestParam(defaultValue = "id") String sort,
            @RequestParam(defaultValue = "asc") String order,
            @RequestParam(required = false) String nome,
            @RequestParam(required = false) Integer minAge,
            @RequestParam(required = false) Integer maxAge) {

        if (page < 0) {
            throw new IllegalArgumentException("A página não pode ser negativa.");
        }

        if (limit < 1) {
            throw new IllegalArgumentException("O limite deve ser maior que zero.");
        }

        limit = Math.min(limit, 100);

        if (minAge != null && maxAge != null && minAge > maxAge) {
            throw new IllegalArgumentException("A idade mínima não pode ser maior que a máxima.");
        }

        if ((minAge != null && minAge < 0) || (maxAge != null && maxAge < 0)) {
            throw new IllegalArgumentException("As idades não podem ser negativas.");
        }

        if (!sort.equals("id") && !sort.equals("nome")
                && !sort.equals("idade") && !sort.equals("ra")) {
            throw new IllegalArgumentException("Campo de ordenação inválido.");
        }

        Sort.Direction direction = Sort.Direction.fromString(order);

        Pageable pageable = PageRequest.of(page, limit, Sort.by(direction, sort));

        Page<AlunoResponse> resultado =
                alunoService.findAll(nome, minAge, maxAge, pageable);

        Map<String, Object> meta = new LinkedHashMap<>();
        meta.put("totalItems", resultado.getTotalElements());
        meta.put("itemsPerPage", resultado.getSize());
        meta.put("currentPage", resultado.getNumber());
        meta.put("totalPages", resultado.getTotalPages());

        String baseUrl = "/alunos?page=" + page + "&limit=" + limit
                + "&sort=" + sort + "&order=" + order;

        if (nome != null && !nome.isBlank()) {
            baseUrl += "&nome=" + nome;
        }

        if (minAge != null) {
            baseUrl += "&minAge=" + minAge;
        }

        if (maxAge != null) {
            baseUrl += "&maxAge=" + maxAge;
        }

        meta.put("first", baseUrl.replace("page=" + page, "page=0"));

        meta.put("prev", resultado.hasPrevious()
                ? baseUrl.replace("page=" + page, "page=" + (page - 1))
                : null);

        meta.put("next", resultado.hasNext()
                ? baseUrl.replace("page=" + page, "page=" + (page + 1))
                : null);

        meta.put("last", baseUrl.replace(
                "page=" + page,
                "page=" + Math.max(resultado.getTotalPages() - 1, 0)));

        Map<String, Object> response = new LinkedHashMap<>();
        response.put("data", resultado.getContent());
        response.put("meta", meta);

        return ResponseEntity.ok(response);
    }

    @PostMapping
    public ResponseEntity<AlunoResponse> create(
            @Valid @RequestBody AlunoRequest request) {

        AlunoResponse response = alunoService.create(request);

        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @GetMapping("/{id}")
    public ResponseEntity<AlunoResponse> getById(@PathVariable Long id) {
        return ResponseEntity.ok(alunoService.findById(id));
    }

    @PutMapping("/{id}")
    public ResponseEntity<Void> update(
            @PathVariable Long id,
            @Valid @RequestBody AlunoRequest request) {

        alunoService.update(id, request);

        return ResponseEntity.noContent().build();
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        alunoService.deleteById(id);

        return ResponseEntity.noContent().build();
    }
}