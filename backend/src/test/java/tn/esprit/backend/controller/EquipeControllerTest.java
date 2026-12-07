package tn.esprit.backend.controller;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import tn.esprit.backend.entity.Equipe;
import tn.esprit.backend.service.IEquipeService;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class EquipeControllerTest {

    IEquipeService service;
    EquipeController controller;

    @BeforeEach
    void setUp() {
        service = mock(IEquipeService.class);
        controller = new EquipeController(service);
    }

    @Test
    void addEquipe() {
        Equipe e = new Equipe();
        when(service.addEquipe(e)).thenReturn(e);
        assertSame(e, controller.addEquipe(e));
    }

    @Test
    void updateEquipe() {
        Equipe e = new Equipe();
        when(service.updateEquipe(e)).thenReturn(e);
        assertSame(e, controller.updateEquipe(e));
    }

    @Test
    void deleteEquipe() {
        controller.deleteEquipe(3L);
        verify(service).deleteEquipe(3L);
    }

    @Test
    void getEquipeById() {
        Equipe e = new Equipe();
        when(service.getEquipeById(3L)).thenReturn(e);
        assertSame(e, controller.getEquipeById(3L));
    }

    @Test
    void getAllEquipes() {
        when(service.getAllEquipes()).thenReturn(List.of(new Equipe()));
        assertEquals(1, controller.getAllEquipes().size());
    }

    @Test
    void getEquipesByEntreprise() {
        when(service.getEquipesByEntreprise(1L)).thenReturn(List.of(new Equipe()));
        assertEquals(1, controller.getEquipesByEntreprise(1L).size());
    }

    @Test
    void assignEquipeToEntreprise() {
        Equipe e = new Equipe();
        when(service.assignEquipeToEntreprise(3L, 1L)).thenReturn(e);
        assertSame(e, controller.assignEquipeToEntreprise(3L, 1L));
    }

    @Test
    void assignEquipeToProjet() {
        Equipe e = new Equipe();
        when(service.assignEquipeToProjet(3L, 2L)).thenReturn(e);
        assertSame(e, controller.assignEquipeToProjet(3L, 2L));
    }
}
