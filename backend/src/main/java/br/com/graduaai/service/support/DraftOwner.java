package br.com.graduaai.service.support;

// Quem fala com o rascunho: a conta logada, o navegador (hash do cookie), ou os dois.
public record DraftOwner(Long userId, String tokenHash) {
}
