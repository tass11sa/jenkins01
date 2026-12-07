package tn.esprit.backend.controller;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import tn.esprit.backend.entity.Projet;
import tn.esprit.backend.service.IProjetService;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class ProjetControllerTest {

    IProjetService service;
    ProjetController controller;

    @BeforeEach
    void setUp() {
        service = mock(IProjetService.class);
        controller = new ProjetController(service);
    }

    @Test
    void addProjet() {
        Projet p = new Projet();
        when(service.addProjet(p)).thenReturn(p);
        assertSame(p, controller.addProjet(p));
    }

    @Test
    void updateProjet() {
        Projet p = new Projet();
        when(service.updateProjet(p)).thenReturn(p);
        assertSame(p, controller.updateProjet(p));
    }

    @Test
    void deleteProjet() {
        controller.deleteProjet(2L);
        verify(service).deleteProjet(2L);
    }

    @Test
    void getProjetById() {
        Projet p = new Projet();
        when(service.getProjetById(2L)).thenReturn(p);
        assertSame(p, controller.getProjetById(2L));
    }

    @Test
    void getAllProjets() {
        when(service.getAllProjets()).thenReturn(List.of(new Projet(), new Projet()));
        assertEquals(2, controller.getAllProjets().size());
    }
}
