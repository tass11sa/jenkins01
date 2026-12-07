package tn.esprit.backend.controller;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import tn.esprit.backend.entity.ProjetDetaille;
import tn.esprit.backend.service.IProjetDetailleService;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class ProjetDetailleControllerTest {

    IProjetDetailleService service;
    ProjetDetailleController controller;

    @BeforeEach
    void setUp() {
        service = mock(IProjetDetailleService.class);
        controller = new ProjetDetailleController(service);
    }

    @Test
    void addProjetDetaille() {
        ProjetDetaille pd = new ProjetDetaille();
        when(service.addProjetDetaille(pd)).thenReturn(pd);
        assertSame(pd, controller.addProjetDetaille(pd));
    }

    @Test
    void updateProjetDetaille() {
        ProjetDetaille pd = new ProjetDetaille();
        when(service.updateProjetDetaille(pd)).thenReturn(pd);
        assertSame(pd, controller.updateProjetDetaille(pd));
    }

    @Test
    void deleteProjetDetaille() {
        controller.deleteProjetDetaille(4L);
        verify(service).deleteProjetDetaille(4L);
    }

    @Test
    void getProjetDetailleById() {
        ProjetDetaille pd = new ProjetDetaille();
        when(service.getProjetDetailleById(4L)).thenReturn(pd);
        assertSame(pd, controller.getProjetDetailleById(4L));
    }

    @Test
    void getAllProjetsDetailles() {
        when(service.getAllProjetsDetailles()).thenReturn(List.of(new ProjetDetaille()));
        assertEquals(1, controller.getAllProjetsDetailles().size());
    }

    @Test
    void getProjetDetaillesByProjet() {
        when(service.getProjetDetaillesByProjet(2L)).thenReturn(List.of(new ProjetDetaille()));
        assertEquals(1, controller.getProjetDetaillesByProjet(2L).size());
    }

    @Test
    void assignProjetDetailleToProjet() {
        ProjetDetaille pd = new ProjetDetaille();
        when(service.assignProjetDetailleToProjet(4L, 2L)).thenReturn(pd);
        assertSame(pd, controller.assignProjetDetailleToProjet(4L, 2L));
    }
}
