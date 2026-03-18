package com.github.agileko.controller;

import com.github.agileko.controller.dto.UsuarioDto;
import com.github.agileko.controller.dto.response.UsuarioResponseDto;
import com.github.agileko.service.interfaces.UsuarioService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/usuario")
public class UsuarioController {
    
    @Autowired
    private UsuarioService usuarioService;

    @PostMapping
    public UsuarioResponseDto save(@Valid @RequestBody UsuarioDto usuarioDto) {
        return usuarioService.save(usuarioDto);
    }

    @PutMapping("/{id}")
    public UsuarioResponseDto update(@PathVariable("id") Long id, @Valid @RequestBody UsuarioDto usuarioDto) {
        return usuarioService.update(id, usuarioDto);
    }

    @GetMapping("/{id}")
    public UsuarioResponseDto findById(@PathVariable("id") Long id) {
        return usuarioService.findById(id);
    }

    @GetMapping
    public Page<UsuarioResponseDto> findAll(@PageableDefault(size = 20, sort = "nome") Pageable pageable) {
        return usuarioService.findAll(pageable);
    }

    @DeleteMapping("/{id}")
    public void delete(@PathVariable("id") Long id) {
        usuarioService.delete(id);
    }
}
