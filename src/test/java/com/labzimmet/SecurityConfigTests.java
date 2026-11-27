
package com.labzimmet;

import org.junit.jupiter.api.Test;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;

import org.springframework.security.test.context.support.WithMockUser;

import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
@SpringBootTest
@AutoConfigureMockMvc
class SecurityConfigTests {

    @Autowired
    private MockMvc mockMvc;

    // Ana sayfa herkese açık olmalı
    @Test
    void shouldAllowPublicHomePage() throws Exception {

        mockMvc.perform(get("/"))
            .andExpect(status().isOk());
    }

    // Giriş yapmamış kullanıcı yönetim paneline erişememeli
    @Test
    void shouldRedirectAnonymousUserToLogin() throws Exception {

        mockMvc.perform(get("/yonetim"))
            .andExpect(status().is3xxRedirection())

.andExpect(redirectedUrl("/ekipmanlar"));
   }

    // Ekipman kataloğu herkese açık olmalı
    @Test
    void shouldAllowPublicEquipmentPage() throws Exception {

        mockMvc.perform(get("/ekipmanlar"))
            .andExpect(status().isOk());
    }


@Test
@WithMockUser(username = "student@test.com", roles = "STUDENT")
void shouldDenyStudentAccessToAdminPanel() throws Exception {

    // Öğrenci yönetim paneline erişememeli
    mockMvc.perform(get("/yonetim"))
        .andExpect(status().isForbidden());
}

@Test
@WithMockUser(username = "admin@test.com", roles = "ADMIN")
void shouldAllowAdminAccessToAdminPanel() throws Exception {

    // Yönetici yönetim paneline erişebilmeli
    mockMvc.perform(get("/yonetim"))
        .andExpect(status().isOk());
}

}
