package edu.ban7.bsd_24_26_eval.controller;

import edu.ban7.bsd_24_26_eval.dto.ClassementDTO;
import edu.ban7.bsd_24_26_eval.model.*;
import edu.ban7.bsd_24_26_eval.repository.*;
import edu.ban7.bsd_24_26_eval.service.SessionService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.security.Principal;
import java.util.*;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/sessions")
public class SessionController {

    @Autowired
    private SessionService sessionService;

    @Autowired
    private SessionRepository sessionRepository;

    @Autowired
    private QuestionRepository questionRepository;

    @Autowired
    private ReponseRepository reponseRepository;

    @Autowired
    private AppUserRepository appUserRepository;

    // GET /sessions - liste toutes les sessions
    @GetMapping
    public List<Session> getAll() {
        return sessionRepository.findAll();
    }

    // GET /sessions/{id} - détail d'une session
    @GetMapping("/{id}")
    public ResponseEntity<Session> getById(@PathVariable Integer id) {
        return sessionRepository.findById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    // POST /sessions - créer une session (ADMIN) + sélection 10 produits aléatoires
    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<?> create(@RequestBody Session session) {
        try {
            return ResponseEntity.ok(sessionService.createSession(session));
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    // PUT /sessions/{id} - modifier une session (ADMIN)
    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<?> update(@PathVariable Integer id, @RequestBody Session session) {
        try {
            return ResponseEntity.ok(sessionService.update(id, session));
        } catch (RuntimeException e) {
            return ResponseEntity.notFound().build();
        }
    }

    // DELETE /sessions/{id} - supprimer une session (ADMIN)
    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> delete(@PathVariable Integer id) {
        if (!sessionRepository.existsById(id)) {
            return ResponseEntity.notFound().build();
        }
        sessionRepository.deleteById(id);
        return ResponseEntity.noContent().build();
    }

    // POST /sessions/{id}/rejoindre - un utilisateur rejoint une session
    @PostMapping("/{id}/rejoindre")
    public ResponseEntity<?> rejoindre(@PathVariable Integer id, Principal principal) {
        try {
            Session session = sessionService.rejoindreSession(id, principal.getName());
            return ResponseEntity.ok(Map.of("message", "Vous avez rejoint la session " + session.getNom()));
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    // GET /sessions/{id}/questions - récupérer les 10 questions de la session (sans le prix réel)
    @GetMapping("/{id}/questions")
    public ResponseEntity<?> getQuestions(@PathVariable Integer id) {
        if (!sessionRepository.existsById(id)) {
            return ResponseEntity.notFound().build();
        }
        List<Question> questions = questionRepository.findBySessionId(id);
        // On renvoie les questions avec les produits mais sans le prix (masqué)
        List<Map<String, Object>> result = questions.stream().map(q -> {
            Map<String, Object> map = new LinkedHashMap<>();
            map.put("id", q.getId());
            Map<String, Object> produit = new LinkedHashMap<>();
            produit.put("id", q.getProduit().getId());
            produit.put("nom", q.getProduit().getNom());
            produit.put("urlImage", q.getProduit().getUrlImage());
            // Prix masqué pour les joueurs
            map.put("produit", produit);
            return map;
        }).collect(Collectors.toList());
        return ResponseEntity.ok(result);
    }

    // POST /sessions/{id}/repondre - soumettre une réponse pour une question
    // Body: { "questionId": 1, "prix": 299 }
    @PostMapping("/{id}/repondre")
    public ResponseEntity<?> repondre(@PathVariable Integer id,
                                      @RequestBody Map<String, Integer> body,
                                      Principal principal) {
        Integer questionId = body.get("questionId");
        Integer prix = body.get("prix");

        if (questionId == null || prix == null) {
            return ResponseEntity.badRequest().body("questionId et prix sont requis");
        }

        AppUser user = appUserRepository.findByEmail(principal.getName())
                .orElseThrow(() -> new RuntimeException("Utilisateur non trouvé"));

        // Vérifier que la question appartient bien à cette session
        List<Question> questions = questionRepository.findBySessionId(id);
        boolean appartient = questions.stream().anyMatch(q -> q.getId().equals(questionId));
        if (!appartient) {
            return ResponseEntity.badRequest().body("Cette question n'appartient pas à la session");
        }

        Question question = questionRepository.findById(questionId)
                .orElseThrow(() -> new RuntimeException("Question non trouvée"));

        // Vérifier si une réponse existe déjà
        Optional<Reponse> existing = reponseRepository.findByQuestionIdAndAppUserId(questionId, user.getId());
        Reponse reponse = existing.orElse(new Reponse());
        reponse.setPrix(prix);
        reponse.setQuestion(question);
        reponse.setAppUser(user);
        reponseRepository.save(reponse);

        return ResponseEntity.ok(Map.of("message", "Réponse enregistrée"));
    }

    // GET /sessions/{id}/classement - classement des joueurs par écart total
    @GetMapping("/{id}/classement")
    public ResponseEntity<?> classement(@PathVariable Integer id) {
        if (!sessionRepository.existsById(id)) {
            return ResponseEntity.notFound().build();
        }

        List<Question> questions = questionRepository.findBySessionId(id);
        List<Reponse> reponses = reponseRepository.findByQuestionSessionId(id);

        // Calculer l'écart total par joueur
        Map<AppUser, Integer> scoreParJoueur = new HashMap<>();

        for (Reponse reponse : reponses) {
            int prixReel = Integer.parseInt(reponse.getQuestion().getProduit().getPrix());
            int ecart = Math.abs(prixReel - reponse.getPrix());
            scoreParJoueur.merge(reponse.getAppUser(), ecart, Integer::sum);
        }

        // Trier par score croissant (moins d'écart = meilleur rang)
        List<Map.Entry<AppUser, Integer>> sorted = new ArrayList<>(scoreParJoueur.entrySet());
        sorted.sort(Comparator.comparingInt(Map.Entry::getValue));

        List<ClassementDTO> classement = new ArrayList<>();
        for (int i = 0; i < sorted.size(); i++) {
            classement.add(new ClassementDTO(
                    sorted.get(i).getKey().getEmail(),
                    sorted.get(i).getValue(),
                    i + 1
            ));
        }

        return ResponseEntity.ok(classement);
    }
}
