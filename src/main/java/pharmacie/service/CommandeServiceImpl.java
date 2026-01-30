package pharmacie.service;

import pharmacie.entity.Commande;
import pharmacie.entity.Ligne;
import pharmacie.entity.Medicament;
import pharmacie.dao.CommandeRepository;
import pharmacie.dao.LigneRepository;
import pharmacie.dao.MedicamentRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import lombok.extern.slf4j.Slf4j;
import java.math.BigDecimal;

@Slf4j
@Service
public class CommandeServiceImpl {

    private final CommandeRepository commandeRepository;
    private final LigneRepository ligneRepository;
    private final MedicamentRepository medicamentRepository;

    public CommandeServiceImpl(CommandeRepository commandeRepository, 
                              LigneRepository ligneRepository, 
                              MedicamentRepository medicamentRepository) {
        this.commandeRepository = commandeRepository;
        this.ligneRepository = ligneRepository;
        this.medicamentRepository = medicamentRepository;
    }

    /**
     * Créer une nouvelle commande
     */
    @Transactional
    public Commande creerCommande(String destinataire) {
        Commande commande = new Commande();
        commande.setDestinataire(destinataire);
        return commandeRepository.save(commande);
    }

    /**
     * Ajouter une ligne à la commande
     */
    @Transactional
    public void ajouterLigne(Commande commande, Medicament medicament, Integer quantite) {
        if (quantite <= 0) {
            throw new IllegalArgumentException("La quantité doit être positive");
        }

        Ligne ligne = new Ligne(commande, medicament, quantite);
        ligneRepository.save(ligne);
        log.info("Ligne ajoutée à la commande {}", commande.getNumero());
    }

    /**
     * Calculer le montant total de la commande
     */
    public BigDecimal calculerTotal(Commande commande) {
        if (commande.getLignes() == null || commande.getLignes().isEmpty()) {
            return BigDecimal.ZERO;
        }

        BigDecimal total = BigDecimal.ZERO;
        for (Ligne ligne : commande.getLignes()) {
            BigDecimal prixMedicament = ligne.getMedicament().getPrixUnitaire();
            if (prixMedicament != null) {
                total = total.add(prixMedicament.multiply(new BigDecimal(ligne.getQuantite())));
            }
        }
        return total;
    }

    /**
     * Envoyer la commande
     */
    @Transactional
    public void envoyerCommande(Commande commande) {
        if (commande.getLignes() == null || commande.getLignes().isEmpty()) {
            throw new IllegalStateException("Impossible d'envoyer une commande vide");
        }
        commande.setEnvoyeele(java.time.LocalDate.now());
        commandeRepository.save(commande);
        log.info("Commande {} envoyée", commande.getNumero());
    }
}