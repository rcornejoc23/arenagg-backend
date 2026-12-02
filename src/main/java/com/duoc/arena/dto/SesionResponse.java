package com.duoc.arena.dto;

import com.duoc.arena.entity.Usuario;

public record SesionResponse(String accessToken, Usuario usuario) {
}
