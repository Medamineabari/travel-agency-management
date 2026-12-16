package tn.agencevoyage;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.hamcrest.Matchers.containsString;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
class AgenceVoyageApiTest {
    @Autowired
    private MockMvc mockMvc;

    @Test
    void voyageAfficheSesAssociationsSansRecursionJson() throws Exception {
        mockMvc.perform(get("/api/voyages/1"))
                .andExpect(status().isOk())
                .andExpect(header().string("Content-Type", containsString("charset=UTF-8")))
                .andExpect(jsonPath("$.destination.nom").value("Djerba"))
                .andExpect(jsonPath("$.titre").value("Évasion à Djerba"))
                .andExpect(jsonPath("$.destination.description").value("Séjour balnéaire sur l'île de Djerba."))
                .andExpect(jsonPath("$.agence.nom").value("Evasion Tunisie"))
                .andExpect(jsonPath("$.reservations").doesNotExist())
                .andExpect(jsonPath("$.agence.voyages").doesNotExist());
    }

    @Test
    void reservationRefuseUnNombreDePlacesSuperieurALaCapacite() throws Exception {
        mockMvc.perform(post("/api/reservations")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "numero": "RES-TEST-CAPACITE",
                                  "nombreVoyageurs": 40,
                                  "statut": "CONFIRMEE",
                                  "clientId": 1,
                                  "voyageId": 1
                                }
                                """))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.message", containsString("capacité")));
    }

    @Test
    void apiRetourne400Et404PourRequetesInvalides() throws Exception {
        mockMvc.perform(get("/api/clients/99999"))
                .andExpect(status().isNotFound());

        mockMvc.perform(post("/api/clients")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "nom": "",
                                  "prenom": "Leila",
                                  "email": "adresse-invalide",
                                  "telephone": null
                                }
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.details.email").exists())
                .andExpect(jsonPath("$.details.nom").exists());
    }
}
