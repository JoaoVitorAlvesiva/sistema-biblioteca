package io.github.joaovitoralvesiva.service;

import io.github.joaovitoralvesiva.exception.BuscaException;
import io.github.joaovitoralvesiva.exception.ValidacaoException;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertThrows;

class SistemaBibliotecaTest {

    @Test
    void deveLancarExcecaoAoBuscarLivroInexistente() {
        SistemaBiblioteca biblioteca = SistemaBiblioteca.getInstance();
        assertThrows(BuscaException.class,
                () -> biblioteca.buscarLivro("Livro Inexistente"));
    }

    @Test
    void deveRecusarTituloComMenosDeTresCaracteres() {
        SistemaBiblioteca biblioteca = SistemaBiblioteca.getInstance();
        assertThrows(ValidacaoException.class,
                () -> biblioteca.buscarLivro("99"));
    }
}