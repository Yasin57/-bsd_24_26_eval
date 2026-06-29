package edu.ban7.bsd_24_26_eval.service;

import edu.ban7.bsd_24_26_eval.model.*;
import edu.ban7.bsd_24_26_eval.repository.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

@Service
public class SessionService {

    @Autowired
    private SessionRepository sessionRepository;

    @Autowired
    private ProduitRepository produitRepository;

    @Autowired
    private QuestionRepository questionRepository;

    @Autowired
    private AppUserRepository appUserRepository;

    /**
     * Crée une session et sélectionne 10 produits au hasard.
     */
    public Session createSession(Session session) {
        Session saved = sessionRepository.save(session);

        List<Produit> allProduits = produitRepository.findAll();
        if (allProduits.size() < 10) {
            throw new RuntimeException("Il faut au moins 10 produits en base pour créer une session");
        }

        Collections.shuffle(allProduits);
        List<Produit> selected = allProduits.subList(0, 10);

        for (Produit produit : selected) {
            Question question = new Question();
            question.setSession(saved);
            question.setProduit(produit);
            questionRepository.save(question);
        }

        return saved;
    }

    /**
     * Un utilisateur rejoint une session.
     */
    public Session rejoindreSession(Integer sessionId, String email) {
        Session session = sessionRepository.findById(sessionId)
                .orElseThrow(() -> new RuntimeException("Session non trouvée"));

        AppUser user = appUserRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("Utilisateur non trouvé"));

        if (session.getParticipants() == null) {
            session.setParticipants(new ArrayList<>());
        }

        boolean dejaParticipant = session.getParticipants().stream()
                .anyMatch(p -> p.getId().equals(user.getId()));

        if (!dejaParticipant) {
            session.getParticipants().add(user);
            sessionRepository.save(session);
        }

        return session;
    }

    public Session update(Integer id, Session update) {
        Session existing = sessionRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Session non trouvée"));
        existing.setNom(update.getNom());
        existing.setNombreJoueur(update.getNombreJoueur());
        return sessionRepository.save(existing);
    }
}
