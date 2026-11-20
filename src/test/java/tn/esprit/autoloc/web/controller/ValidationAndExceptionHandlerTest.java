package tn.esprit.autoloc.web.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import tn.esprit.autoloc.service.IAgenceService;
import tn.esprit.autoloc.service.IClientService;
import tn.esprit.autoloc.service.IVehiculeService;
import tn.esprit.autoloc.web.dto.AgenceDTO;
import tn.esprit.autoloc.web.dto.ClientDTO;

import static org.hamcrest.Matchers.containsString;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(controllers = {ClientController.class, AgenceController.class, GlobalExceptionHandler.class})
class ValidationAndExceptionHandlerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private IClientService clientService;

    @MockBean
    private IAgenceService agenceService;

    @MockBean
    private IVehiculeService vehiculeService;

    @Test
    @DisplayName("Validation: POST /clients avec email invalide et nom vide renvoie 400 Bad Request")
    void testClientValidationFailure() throws Exception {
        ClientDTO invalidClient = ClientDTO.builder()
                .nom("") // @NotBlank
                .prenom("Ali")
                .email("email-invalide") // @Email
                .numPermis("") // @NotBlank
                .build();

        mockMvc.perform(post("/clients")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(invalidClient)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.statut").value(400))
                .andExpect(jsonPath("$.message").value("Erreur de validation"))
                .andExpect(jsonPath("$.erreurs.nom").exists())
                .andExpect(jsonPath("$.erreurs.email").exists());
    }

    @Test
    @DisplayName("Validation: POST /agences avec champs vides renvoie 400 Bad Request")
    void testAgenceValidationFailure() throws Exception {
        AgenceDTO invalidAgence = AgenceDTO.builder()
                .nom("") // @NotBlank
                .ville("") // @NotBlank
                .adresse("") // @NotBlank
                .build();

        mockMvc.perform(post("/agences")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(invalidAgence)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.statut").value(400))
                .andExpect(jsonPath("$.message").value("Erreur de validation"))
                .andExpect(jsonPath("$.erreurs.nom").exists())
                .andExpect(jsonPath("$.erreurs.ville").exists())
                .andExpect(jsonPath("$.erreurs.adresse").exists());
    }
}
