package com.exemplo.condominio.infrastructure;

import com.exemplo.condominio.domain.TaxaCondominio;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;

import java.math.BigDecimal;
import java.time.LocalDate;

import static org.assertj.core.api.Assertions.assertThat;

class TaxaDatabaseAdapterTest extends BaseIntegrationTest {

    @Autowired
    private TaxaDatabaseAdapter adapter;

    @Autowired
    private TaxaJpaRepository jpaRepository;

    @Autowired
    private JdbcTemplate jdbc;

    @BeforeEach
    void limparBanco() {
        jpaRepository.deleteAll();
    }

    @Test
    @DisplayName("Deve gravar a taxa no PostgreSQL com valor e vencimento")
    void deveGravarTaxa() {
        LocalDate vencimento = LocalDate.of(2026, 2, 28);

        adapter.salvar(new TaxaCondominio(new BigDecimal("150.75"), vencimento));

        // Lê direto da tabela: usar o mesmo repositório esconderia um erro de mapeamento.
        assertThat(jdbc.queryForObject("select version()", String.class)).startsWith("PostgreSQL");
        assertThat(jdbc.queryForObject("select valor from taxas", BigDecimal.class))
                .isEqualByComparingTo("150.75");
        assertThat(jdbc.queryForObject("select vencimento from taxas", LocalDate.class))
                .isEqualTo(vencimento);
    }

    @Test
    @DisplayName("Deve criar um registro para cada taxa salva")
    void deveGravarRegistrosDistintos() {
        TaxaCondominio taxa = new TaxaCondominio(new BigDecimal("200.00"), LocalDate.of(2026, 3, 10));

        adapter.salvar(taxa);
        adapter.salvar(taxa);

        assertThat(jpaRepository.findAll()).extracting(TaxaEntity::getId).doesNotHaveDuplicates().hasSize(2);
    }
}
