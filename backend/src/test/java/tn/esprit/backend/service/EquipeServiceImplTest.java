package tn.esprit.backend.service;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import tn.esprit.backend.entity.Entreprise;
import tn.esprit.backend.entity.Equipe;
import tn.esprit.backend.entity.Projet;
import tn.esprit.backend.repository.EntrepriseRepository;
import tn.esprit.backend.repository.EquipeRepository;
import tn.esprit.backend.repository.ProjetRepository;
import tn.esprit.backend.service.impl.EquipeServiceImpl;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class EquipeServiceImplTest {

    @Mock
    EquipeRepository equipeRepository;

    @Mock
    EntrepriseRepository entrepriseRepository;

    @Mock
    ProjetRepository projetRepository;

    @InjectMocks
    EquipeServiceImpl equipeService;

    @Test
    void addEquipe() {
        Equipe e = new Equipe();
        e.setNom("Team A");
        when(equipeRepository.save(e)).thenReturn(e);
        assertEquals("Team A", equipeService.addEquipe(e).getNom());
    }

    @Test
    void updateEquipe() {
        Equipe e = new Equipe();
        e.setSpecialite("Backend");
        when(equipeRepository.save(e)).thenReturn(e);
        assertEquals("Backend", equipeService.updateEquipe(e).getSpecialite());
    }

    @Test
    void deleteEquipe() {
        equipeService.deleteEquipe(3L);
        verify(equipeRepository).deleteById(3L);
    }

    @Test
    void getEquipeById() {
        Equipe e = new Equipe();
        e.setId(3L);
        when(equipeRepository.findById(3L)).thenReturn(Optional.of(e));
        assertEquals(3L, equipeService.getEquipeById(3L).getId());
    }

    @Test
    void getAllEquipes() {
        when(equipeRepository.findAll()).thenReturn(List.of(new Equipe(), new Equipe()));
        assertEquals(2, equipeService.getAllEquipes().size());
    }

    @Test
    void getEquipesByEntreprise() {
        when(equipeRepository.findByEntrepriseId(1L)).thenReturn(List.of(new Equipe()));
        assertEquals(1, equipeService.getEquipesByEntreprise(1L).size());
    }

    @Test
    void assignEquipeToEntreprise() {
        Equipe equipe = new Equipe();
        Entreprise entreprise = new Entreprise();
        entreprise.setId(1L);
        when(equipeRepository.findById(3L)).thenReturn(Optional.of(equipe));
        when(entrepriseRepository.findById(1L)).thenReturn(Optional.of(entreprise));
        when(equipeRepository.save(equipe)).thenReturn(equipe);

        Equipe result = equipeService.assignEquipeToEntreprise(3L, 1L);

        assertEquals(1L, result.getEntreprise().getId());
    }

    @Test
    void assignEquipeToProjet() {
        Equipe equipe = new Equipe();
        equipe.setProjets(new ArrayList<>());
        Projet projet = new Projet();
        projet.setId(2L);
        when(equipeRepository.findById(3L)).thenReturn(Optional.of(equipe));
        when(projetRepository.findById(2L)).thenReturn(Optional.of(projet));
        when(equipeRepository.save(equipe)).thenReturn(equipe);

        Equipe result = equipeService.assignEquipeToProjet(3L, 2L);

        assertEquals(1, result.getProjets().size());
        assertEquals(2L, result.getProjets().get(0).getId());
    }
}
