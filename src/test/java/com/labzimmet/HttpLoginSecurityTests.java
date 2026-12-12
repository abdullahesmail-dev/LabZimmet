
package com.labzimmet;

import com.labzimmet.service.UserService;

import java.time.LocalDate;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.transaction.annotation.Transactional;

import org.springframework.mock.web.MockHttpSession;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestBuilders.formLogin;
import static org.springframework.security.test.web.servlet.response.SecurityMockMvcResultMatchers.authenticated;
import static org.springframework.security.test.web.servlet.response.SecurityMockMvcResultMatchers.unauthenticated;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class HttpLoginSecurityTests {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private UserService userService;

    @Test
    void shouldLoginStudentAndDenyAdminAccess() throws Exception {

        // 1. H2 veritabanına öğrenci kaydet
        userService.registerStudent(
            "HTTP Test Student",
            "http-student@example.com",
            "SecurePassword123!"
        );

        // 2. Gerçek HTTP giriş isteğini test et
        MvcResult loginResult = mockMvc.perform(
                formLogin()
                    .user("http-student@example.com")
                    .password("SecurePassword123!")
            )
            .andExpect(status().is3xxRedirection())
            .andExpect(
                authenticated().withRoles("STUDENT")
            )
            .andReturn();

        // 3. Giriş oturumunu al
        MockHttpSession session =
            (MockHttpSession) loginResult
                .getRequest()
                .getSession(false);

        assertNotNull(session);

        // 4. Öğrenci yönetim paneline girememeli
        mockMvc.perform(
                get("/yonetim").session(session)
            )
            .andExpect(status().isForbidden());

        // 5. Yanlış şifreyle giriş reddedilmeli
        mockMvc.perform(
                formLogin()
                    .user("http-student@example.com")
                    .password("WrongPassword123!")
            )
            .andExpect(unauthenticated());
    }

@Test
void shouldInvalidateSessionOnLogout() throws Exception {

    // 1. Test öğrencisini oluştur
    userService.registerStudent(
        "Logout Test Student",
        "logout-student@example.com",
        "SecurePassword123!"
    );

    // 2. Öğrenci giriş yapsın
    MvcResult loginResult = mockMvc.perform(
            formLogin()
                .user("logout-student@example.com")
                .password("SecurePassword123!")
        )
        .andExpect(
            authenticated().withRoles("STUDENT")
        )
        .andReturn();

    // 3. Oluşturulan oturumu al
    MockHttpSession session =
        (MockHttpSession) loginResult
            .getRequest()
            .getSession(false);

    assertNotNull(session);
    assertFalse(session.isInvalid());

    // 4. Güvenli çıkış isteği gönder
    mockMvc.perform(
            post("/logout")
                .session(session)
                .with(csrf())
        )
        .andExpect(status().is3xxRedirection())

.andExpect(redirectedUrl("/ekipmanlar?logout"));

    // 5. Oturum artık geçersiz olmalı
    assertTrue(session.isInvalid());
}

@Test
void shouldResumeReservationAfterLoginWithRedirect() throws Exception {

    // 1. Test öğrencisini oluştur
    userService.registerStudent(
        "Resume Test Student",
        "resume-student@example.com",
        "SecurePassword123!"
    );

    String resumeUrl = "/ekipmanlar?resumeReservation"
        + "&equipmentId=1"
        + "&startDate=" + LocalDate.now().plusDays(2)
        + "&endDate=" + LocalDate.now().plusDays(3);

    // 2. reservationRedirect ile giriş yap
    mockMvc.perform(
            post("/login")
                .with(csrf())
                .param("username", "resume-student@example.com")
                .param("password", "SecurePassword123!")
                .param("reservationRedirect", resumeUrl)
        )
        .andExpect(status().is3xxRedirection())
        .andExpect(redirectedUrl(resumeUrl))
        .andExpect(authenticated().withRoles("STUDENT"));
}

}
