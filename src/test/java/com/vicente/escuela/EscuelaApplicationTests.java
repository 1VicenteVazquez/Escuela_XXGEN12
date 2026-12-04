package com.vicente.escuela;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

// Comprueba que el contexto completo inicia con el perfil H2 de pruebas, sin usar Oracle.
@SpringBootTest
@ActiveProfiles("test")
class EscuelaApplicationTests {
    @Test void contextLoads() { }
}
