package com.gestion.commande.application;

import com.gestion.commande.domain.model.Commande;
import com.gestion.commande.domain.port.out.CommandeRepository;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

final class FakeCommandeRepository implements CommandeRepository {

	private final Map<UUID, Commande> store = new ConcurrentHashMap<>();

	@Override
	public Commande save(Commande commande) {
		store.put(commande.getId(), commande);
		return commande;
	}

	@Override
	public Optional<Commande> findById(UUID id) {
		return Optional.ofNullable(store.get(id));
	}

	@Override
	public List<Commande> findAll() {
		return new ArrayList<>(store.values());
	}

	@Override
	public List<Commande> findByClientId(String clientId) {
		return store.values().stream().filter(c -> c.getClientId().equals(clientId)).toList();
	}
}
