package io.github.silvelle.filebox.auth.web;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;

import static org.hamcrest.Matchers.aMapWithSize;
import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.not;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
public class AuthControllerTest {
    @Autowired
    MockMvc mvc;

    @Test
    void createAccountAndReturnsOnlyPublicFields() throws Exception {
        sendRegistrationRequest("  ada@Example.com  ", "a long test passphrase", "  Ada  ")
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$", aMapWithSize(3)))
                .andExpect(jsonPath("$.id").isNotEmpty())
                .andExpect(jsonPath("$.email").value("ada@example.com"))
                .andExpect(jsonPath("$.displayName").value("Ada"));
    }

    @Test
    void rejectsDuplicateEmailRegardlessOfCase() throws Exception {
        sendRegistrationRequest("Grace@example.com", "first long test passphrase", "Grace")
                .andExpect(status().isCreated());

        sendRegistrationRequest("GRACE@example.com", "another long test passphrase", "Someone Else")
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.code").value("email_already_registered"));
    }

    @Test
    void rejectsInvalidInputWithoutReservingTheEmail() throws Exception {
        sendRegistrationRequest("not-an-email", "a long test passphrase", "Lin")
                .andExpect(status().isBadRequest());
        sendRegistrationRequest("lin@example.com", "private-test", "Lin")
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("invalid_registration"))
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(content().string(not(containsString("private-test"))));
        sendRegistrationRequest("lin@example.com", "a long test passphrase", "   ")
                .andExpect(status().isBadRequest());

        sendRegistrationRequest("lin@example.com", "a long test passphrase", "Lin")
                .andExpect(status().isCreated());
    }

    @Test
    void acceptsEmailAndPasswordWithoutDisplayName() throws Exception {
        mvc.perform(post("/api/v1/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"email":"kim@example.com","password":"a long test passphrase"}
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.email").value("kim@example.com"));
    }

    private ResultActions sendRegistrationRequest(String email, String password, String displayName) throws Exception {
        String body = """
            {"email":"%s","password":"%s","displayName":"%s"}
            """.formatted(email, password, displayName);
        return mvc.perform(post("/api/v1/auth/register")
                .contentType(MediaType.APPLICATION_JSON)
                .content(body)
        );
    }
}
