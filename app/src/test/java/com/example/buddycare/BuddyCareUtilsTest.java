package com.example.buddycare;

import com.example.buddycare.utils.PasswordUtils;

import org.junit.Test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;

/**
 * Testes unitários locais das utilidades de senha e cálculo de idade.
 */
public class BuddyCareUtilsTest {

    @Test
    public void senhaHashDeveValidarCorretamente() {
        String hash = PasswordUtils.gerarHashSenha("senhausuario123");
        assertNotNull(hash);
        assertTrue(PasswordUtils.verificarSenha("senhausuario123", hash));
        assertFalse(PasswordUtils.verificarSenha("senhaerrada", hash));
    }

    @Test
    public void calculoIdadeDeveFormatarAnosOuMeses() {
        String idadeAdulto = PasswordUtils.calcularIdade("15/05/2021");
        assertTrue(idadeAdulto.contains("ano") || idadeAdulto.contains("mês") || idadeAdulto.contains("meses"));

        String idadeInvalida = PasswordUtils.calcularIdade("data-invalida");
        assertEquals("", idadeInvalida);
    }
}
