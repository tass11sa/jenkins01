package tn.esprit.backend.controller;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import tn.esprit.backend.entity.Entreprise;
import tn.esprit.backend.service.IEntrepriseService;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class EntrepriseControllerTest {

    IEntrepriseService service;
    EntrepriseController controller;

    @BeforeEach
    void setUp() {
        service = mock(IEntrepriseService.class);
        controller = new EntrepriseController(service);
    }

    @Test
    void addEntreprise() {
        Entreprise e = new Entreprise();
        when(service.addEntreprise(e)).thenReturn(e);
        assertSame(e, controller.addEntreprise(e));
    }

    @Test
    void updateEntreprise() {
        Entreprise e = new Entreprise();
        when(service.updateEntreprise(e)).thenReturn(e);
        assertSame(e, controller.updateEntreprise(e));
    }

    @Test
    void deleteEntreprise() {
        controller.deleteEntreprise(1L);
        verify(service).deleteEntreprise(1L);
    }

    @Test
    void getEntrepriseById() {
        Entreprise e = new Entreprise();
        when(service.getEntrepriseById(1L)).thenReturn(e);
        assertSame(e, controller.getEntrepriseById(1L));
    }

    @Test
    void getAllEntreprises() {
        when(service.getAllEntreprises()).thenReturn(List.of(new Entreprise()));
        assertEquals(1, controller.getAllEntreprises().size());
    }
}
