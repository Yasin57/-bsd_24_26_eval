package edu.ban7.bsd_24_26_eval.controller;

import edu.ban7.bsd_24_26_eval.model.Produit;
import edu.ban7.bsd_24_26_eval.repository.ProduitRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/produits")
public class ProduitController {

    @Autowired
    private ProduitRepository produitRepository;

    // GET /produits - liste tous les produits (tous les utilisateurs authentifiés)
    @GetMapping
    public List<Produit> getAll() {
        return produitRepository.findAll();
    }

    // GET /produits/{id} - un produit
    @GetMapping("/{id}")
    public ResponseEntity<Produit> getById(@PathVariable Integer id) {
        return produitRepository.findById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    // POST /produits - créer un produit (ADMIN uniquement)
    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Produit> create(@RequestBody Produit produit) {
        return ResponseEntity.ok(produitRepository.save(produit));
    }

    // PUT /produits/{id} - modifier un produit (ADMIN uniquement)
    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Produit> update(@PathVariable Integer id, @RequestBody Produit produit) {
        return produitRepository.findById(id).map(existing -> {
            existing.setNom(produit.getNom());
            existing.setUrlImage(produit.getUrlImage());
            existing.setPrix(produit.getPrix());
            return ResponseEntity.ok(produitRepository.save(existing));
        }).orElse(ResponseEntity.notFound().build());
    }

    // DELETE /produits/{id} - supprimer un produit (ADMIN uniquement)
    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> delete(@PathVariable Integer id) {
        if (!produitRepository.existsById(id)) {
            return ResponseEntity.notFound().build();
        }
        produitRepository.deleteById(id);
        return ResponseEntity.noContent().build();
    }
}
