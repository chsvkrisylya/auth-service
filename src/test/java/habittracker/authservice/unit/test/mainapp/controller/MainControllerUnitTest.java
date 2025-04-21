package habittracker.authservice.unit.test.mainapp.controller;

import habittracker.authservice.mainapp.controller.MainController;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.MockitoAnnotations;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class MainControllerUnitTest {

    @InjectMocks
    private MainController mainController;

    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
        mockMvc = MockMvcBuilders.standaloneSetup(mainController).build();
    }

    @Test
    void homePageTest() throws Exception {
        // Тестируем метод homePage()
        mockMvc.perform(get("/"))
                .andExpect(status().isOk()) // Ожидаем успешный ответ
                .andExpect(content().string("home")); // Ожидаем, что содержимое будет "home"
    }

    @Test
    void pageForAuthenticatedUsersTest() throws Exception {
        // Тестируем метод pageForAuthenticatedUsers()
        mockMvc.perform(get("/authenticated"))
                .andExpect(status().isOk()) // Ожидаем успешный ответ
                .andExpect(content().string("Страница защищена")); // Ожидаем, что содержимое будет "Страница защищена"
    }

    @Test
    void pageNotFoundTest() throws Exception {
        // Тестируем несуществующую страницу
        mockMvc.perform(get("/nonexistent"))
                .andExpect(status().isNotFound()); // Ожидаем статус 404
    }

    @Test
    void wrongHttpMethodTest() throws Exception {
        mockMvc.perform(post("/"))  // Отправляем POST вместо GET
                .andExpect(status().isMethodNotAllowed());  // Ожидаем ошибку 405 Method Not Allowed
    }
}