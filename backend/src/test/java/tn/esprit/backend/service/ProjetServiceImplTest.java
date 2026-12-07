package tn.esprit.backend.service;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import tn.esprit.backend.entity.Projet;
import tn.esprit.backend.repository.ProjetRepository;
import tn.esprit.backend.service.impl.ProjetServiceImpl;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ProjetServiceImplTest {

    @Mock
    ProjetRepository projetRepository;

    @InjectMocks
    ProjetServiceImpl projetService;

    @Test
    void addProjet() {
        Projet p = new Projet();
        p.setSujet("DevOps");
        when(projetRepository.save(p)).thenReturn(p);
        assertEquals("DevOps", projetService.addProjet(p).getSujet());
    }

    @Test
    void updateProjet() {
        Projet p = new Projet();
        p.setSujet("CI/CD");
        when(projetRepository.save(p)).thenReturn(p);
        assertEquals("CI/CD", projetService.updateProjet(p).getSujet());
    }

    @Test
    void deleteProjet() {
        projetService.deleteProjet(2L);
        verify(projetRepository).deleteById(2L);
    }

    @Test
    void getProjetById() {
        Projet p = new Projet();
        p.setId(2L);
        when(projetRepository.findById(2L)).thenReturn(Optional.of(p));
        assertEquals(2L, projetService.getProjetById(2L).getId());
    }

    @Test
    void getProjetByIdNotFound() {
        when(projetRepository.findById(99L)).thenReturn(Optional.empty());
        assertNull(projetService.getProjetById(99L));
    }

    @Test
    void getAllProjets() {
        when(projetRepository.findAll()).thenReturn(List.of(new Projet()));
        assertEquals(1, projetService.getAllProjets().size());
    }
}
