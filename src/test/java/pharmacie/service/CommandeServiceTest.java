package pharmacie.service;

import pharmacie.entity.Commande;
import pharmacie.entity.Ligne;
import pharmacie.entity.Medicament;
import pharmacie.dao.CommandeRepository;
import pharmacie.dao.LigneRepository;
import pharmacie.dao.MedicamentRepository;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class CommandeServiceTest {

    @Mock
    private CommandeRepository commandeRepository;
    
    @Mock
    private LigneRepository ligneRepository;
    
    @Mock
    private MedicamentRepository medicamentRepository;
    
    @InjectMocks
    private CommandeServiceImpl commandeService;

    private Commande commande;
    private Medicament medicamentA;
    private Medicament medicamentB;

    @BeforeEach
    void setUp() {
        // Initialisation des objets de test
        commande = new Commande();
        commande.setNumero(1);
        commande.setDestinataire("Pharmacie Paris");
        
        medicamentA = new Medicament();
        medicamentA.setReference("REF001");
        medicamentA.setNom("Aspirin");
        medicamentA.setPrixUnitaire(new BigDecimal("10.00"));
        
        medicamentB = new Medicament();
        medicamentB.setReference("REF002");
        medicamentB.setNom("Paracetamol");
        medicamentB.setPrixUnitaire(new BigDecimal("5.00"));
    }

    @Test
    @DisplayName("Doit créer une commande avec destinataire")
    void testCreerCommande() {
        when(commandeRepository.save(any(Commande.class))).thenReturn(commande);
        
        Commande result = commandeService.creerCommande("Pharmacie Paris");
        
        assertNotNull(result);
        assertEquals("Pharmacie Paris", result.getDestinataire());
        verify(commandeRepository, times(1)).save(any(Commande.class));
    }

    @Test
    @DisplayName("Doit calculer le total correctement pour plusieurs médicaments")
    void testCalculerTotal() {
        Ligne ligne1 = new Ligne(commande, medicamentA, 2); // 2 * 10 = 20
        Ligne ligne2 = new Ligne(commande, medicamentB, 3); // 3 * 5 = 15
        
        commande.getLignes().add(ligne1);
        commande.getLignes().add(ligne2);

        BigDecimal total = commandeService.calculerTotal(commande);
        assertEquals(new BigDecimal("35.00"), total);
    }

    @Test
    @DisplayName("Doit retourner 0 pour une commande sans lignes")
    void testCalculerTotalVide() {
        BigDecimal total = commandeService.calculerTotal(new Commande());
        assertEquals(BigDecimal.ZERO, total);
    }

    @Test
    @DisplayName("Doit lancer une exception si on ajoute une quantité négative")
    void testAjouterLigneQuantiteNegative() {
        assertThrows(IllegalArgumentException.class, () -> {
            commandeService.ajouterLigne(commande, medicamentA, -5);
        });
    }

    @Test
    @DisplayName("Doit ajouter une ligne à la commande")
    void testAjouterLigne() {
        when(ligneRepository.save(any(Ligne.class))).thenAnswer(invocation -> invocation.getArgument(0));
        
        commandeService.ajouterLigne(commande, medicamentA, 2);
        
        verify(ligneRepository, times(1)).save(any(Ligne.class));
    }
    
    @Test
    @DisplayName("Ne doit pas permettre d'envoyer une commande vide")
    void testEnvoyerCommandeVide() {
        Commande commandeVide = new Commande();
        
        assertThrows(IllegalStateException.class, () -> {
            commandeService.envoyerCommande(commandeVide);
        });
    }

    @Test
    @DisplayName("Doit envoyer la commande et fixer la date d'envoi")
    void testEnvoyerCommande() {
        Ligne ligne = new Ligne(commande, medicamentA, 1);
        commande.getLignes().add(ligne);
        
        when(commandeRepository.save(any(Commande.class))).thenReturn(commande);
        
        commandeService.envoyerCommande(commande);
        
        assertNotNull(commande.getEnvoyeele());
        assertEquals(LocalDate.now(), commande.getEnvoyeele());
        verify(commandeRepository, times(1)).save(any(Commande.class));
    }
}
