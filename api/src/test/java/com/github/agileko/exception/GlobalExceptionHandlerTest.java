package com.github.agileko.exception;

import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.core.userdetails.UsernameNotFoundException;

import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

class GlobalExceptionHandlerTest {

    private final GlobalExceptionHandler handler = new GlobalExceptionHandler();

    @Test
    void testHandleUsuarioNaoEncontrado() {
        UsuarioNaoEncontradoException ex = new UsuarioNaoEncontradoException(1L);
        ResponseEntity<Map<String, Object>> response = handler.handleUsuarioNaoEncontrado(ex);
        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        assertEquals("Bad Request", response.getBody().get("error"));
        assertEquals("Usuário não encontrado com id: 1", response.getBody().get("message"));
    }

    @Test
    void testHandleProjetoNaoEncontrado() {
        ProjetoNaoEncontradoException ex = new ProjetoNaoEncontradoException(1L);
        ResponseEntity<Map<String, Object>> response = handler.handleProjetoNaoEncontrado(ex);
        assertEquals(HttpStatus.NOT_FOUND, response.getStatusCode());
        assertEquals("Not Found", response.getBody().get("error"));
        assertEquals("Projeto não encontrado com id: 1", response.getBody().get("message"));
    }

    @Test
    void testHandleTarefaNaoEncontrada() {
        TarefaNaoEncontradaException ex = new TarefaNaoEncontradaException(1L);
        ResponseEntity<Map<String, Object>> response = handler.handleTarefaNaoEncontrada(ex);
        assertEquals(HttpStatus.NOT_FOUND, response.getStatusCode());
        assertEquals("Not Found", response.getBody().get("error"));
        assertEquals("Tarefa não encontrada com id: 1", response.getBody().get("message"));
    }

    @Test
    void testHandleRegraDeNegocio() {
        RegraDeNegocioException ex = new RegraDeNegocioException("Regra violada");
        ResponseEntity<Map<String, Object>> response = handler.handleRegraDeNegocio(ex);
        assertEquals(422, response.getStatusCode().value());
        assertEquals("Regra de Negócio Violada", response.getBody().get("error"));
        assertEquals("Regra violada", response.getBody().get("message"));
    }

    @Test
    void testHandleBadCredentials() {
        BadCredentialsException ex = new BadCredentialsException("bad credentials");
        ResponseEntity<Map<String, Object>> response = handler.handleBadCredentials(ex);
        assertEquals(HttpStatus.UNAUTHORIZED, response.getStatusCode());
        assertEquals("Unauthorized", response.getBody().get("error"));
        assertEquals("Email ou senha inválidos", response.getBody().get("message"));
    }

    @Test
    void testHandleUsernameNotFound() {
        UsernameNotFoundException ex = new UsernameNotFoundException("Usuário não encontrado");
        ResponseEntity<Map<String, Object>> response = handler.handleUsernameNotFound(ex);
        assertEquals(HttpStatus.UNAUTHORIZED, response.getStatusCode());
        assertEquals("Unauthorized", response.getBody().get("error"));
        assertEquals("Usuário não encontrado", response.getBody().get("message"));
    }
}

