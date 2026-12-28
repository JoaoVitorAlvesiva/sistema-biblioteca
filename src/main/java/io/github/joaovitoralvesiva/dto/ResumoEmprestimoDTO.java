package io.github.joaovitoralvesiva.dto;

import io.github.joaovitoralvesiva.exception.ValidacaoException;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

public record ResumoEmprestimoDTO(String usuario, String livro, LocalDate prazo) {
    private static final DateTimeFormatter FORMATADOR = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    public ResumoEmprestimoDTO {
        if (usuario == null) {
            throw new ValidacaoException("Usuario inválido");
        }
        if (livro == null) {
            throw new ValidacaoException("Livro inválido");
        }
        if (prazo == null) {
            throw new ValidacaoException("Prazo inválido");
        }
    }

    public String resumoFormatado() {
        return """
                {
                 "Usuário ":   "%s" ,
                 "Livro":      "%s",
                 "Prazo":      "%s"
                }
                """.formatted(usuario,livro,prazo.format(FORMATADOR));
    }
}
