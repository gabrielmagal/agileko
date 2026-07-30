package com.github.agileko.exception;

public class ColunaNaoEncontradaException extends RuntimeException {
    public ColunaNaoEncontradaException(Long id) {
        super("Coluna não encontrada com o ID: " + id);
    }
}
