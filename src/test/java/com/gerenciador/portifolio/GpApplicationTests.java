package com.gerenciador.portifolio;

import com.gerenciador.portifolio.client.MembroClient;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;

@SpringBootTest
class GpApplicationTests {

    @MockitoBean
    private MembroClient membroClient;

    @Test
    void contextLoads() {
    }

}
