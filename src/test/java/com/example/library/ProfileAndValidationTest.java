package com.example.library;

import com.example.library.service.CatalogService;
import com.example.library.service.CirculationService;
import com.example.library.service.LibraryService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import static org.hamcrest.Matchers.containsString;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("memory")
class ProfileAndValidationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private LibraryService libraryService;

    @Autowired
    private CatalogService catalogService;

    @Autowired
    private CirculationService circulationService;

    @Test
    void memoryProfileSeedsTenRecordsPerEntityAndEnforcesValidation() throws Exception {
        assertTrue(libraryService.findAllLibraries().size() >= 10);
        assertTrue(libraryService.findAllMembers().size() >= 10);
        assertTrue(catalogService.findAllAuthors().size() >= 10);
        assertTrue(catalogService.findAllBooks().size() >= 10);
        assertTrue(catalogService.findAllItems().size() >= 10);
        assertTrue(circulationService.findAllLoans().size() >= 10);
        assertTrue(circulationService.findAllReservations().size() >= 10);

        mockMvc.perform(get("/")).andExpect(status().isOk());
        mockMvc.perform(get("/libraries")).andExpect(status().isOk());
        mockMvc.perform(get("/members")).andExpect(status().isOk());
        mockMvc.perform(get("/authors")).andExpect(status().isOk());
        mockMvc.perform(get("/books")).andExpect(status().isOk());
        mockMvc.perform(get("/items")).andExpect(status().isOk());
        mockMvc.perform(get("/loans")).andExpect(status().isOk());
        mockMvc.perform(get("/reservations")).andExpect(status().isOk());

        mockMvc.perform(post("/libraries").param("name", "").param("address", "ab"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Library name is required")));

        mockMvc.perform(post("/members")
                        .param("name", "Test User")
                        .param("email", "invalid-email")
                        .param("libraryId", libraryService.findAllLibraries().get(0).getId()))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Email format is invalid")));

        mockMvc.perform(post("/books")
                        .param("title", "Duplicate ISBN Book")
                        .param("isbn", "978-0451524935")
                        .param("pageCount", "200"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("already exists")));

        mockMvc.perform(post("/libraries")
                        .param("name", "Temp Test Library")
                        .param("address", "Str. Test 123"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/libraries"));
    }
}
