package com.kauankawasaki.alertasindicadoresbcb.auth;

public record TokenResponse(String token, String tipo, long expiraEmSegundos) {
}
