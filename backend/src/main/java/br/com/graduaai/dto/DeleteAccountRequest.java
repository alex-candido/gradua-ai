package br.com.graduaai.dto;

// Quem tem senha manda a senha; quem só entra pelo Google digita "EXCLUIR".
public record DeleteAccountRequest(String password, String confirmation) {
}
