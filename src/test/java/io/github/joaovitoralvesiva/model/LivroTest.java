package io.github.joaovitoralvesiva.model;

import io.github.joaovitoralvesiva.exception.ValidacaoException;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;

class LivroTest {

    @Test
    void deveFicarIndisponivelAoEmprestar() {
        Livro livro = Livro.getInstance("Java Efetivo", "Bloch", 2018);
        livro.emprestar();
        assertFalse(livro.isDisponivel());
    }

    @Test
    void deveLancarExcecaoAoEmprestarLivroIndisponivel() {
        Livro livro = Livro.getInstance("Java Efetivo", "Bloch", 2018);
        livro.emprestar();
        assertThrows(ValidacaoException.class, livro::emprestar);
    }
}