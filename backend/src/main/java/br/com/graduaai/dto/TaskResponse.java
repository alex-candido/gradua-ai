package br.com.graduaai.dto;

// Uma tarefa manual do admin e quantos itens ela afetaria agora.
public record TaskResponse(String key, long pending) {
}
