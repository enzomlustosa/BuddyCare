package com.example.buddycare;

import com.example.buddycare.model.Anuncio;
import com.example.buddycare.model.Compromisso;
import com.example.buddycare.model.Pet;
import com.example.buddycare.model.Usuario;
import com.example.buddycare.utils.PasswordUtils;

import org.junit.Test;

import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Locale;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotEquals;
import static org.junit.Assert.assertTrue;

/**
 * Testes unitários JUnit 4 adicionais para utilitários e modelos do BuddyCare (Aula 06).
 */
public class BuddyCareModelsAndUtilsTest {

    @Test
    public void gerarHashSenhaDeveGerarSaltDiferenteACadaChamada() {
        String hash1 = PasswordUtils.gerarHashSenha("senhaForte123");
        String hash2 = PasswordUtils.gerarHashSenha("senhaForte123");
        assertNotEquals(hash1, hash2);
        assertTrue(PasswordUtils.verificarSenha("senhaForte123", hash1));
        assertTrue(PasswordUtils.verificarSenha("senhaForte123", hash2));
    }

    @Test
    public void verificarSenhaDeveRejeitarEntradasNulasOuMalformadas() {
        assertFalse(PasswordUtils.verificarSenha(null, "abc:def"));
        assertFalse(PasswordUtils.verificarSenha("123456", null));
        assertFalse(PasswordUtils.verificarSenha("123456", "formato-sem-dois-pontos"));
        assertFalse(PasswordUtils.verificarSenha("123456", "zz:zz"));
    }

    @Test
    public void calcularIdadeDeveTratarVazioFuturaERecemNascido() {
        assertEquals("", PasswordUtils.calcularIdade(null));
        assertEquals("", PasswordUtils.calcularIdade("   "));

        SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy", Locale.getDefault());
        Calendar futuro = Calendar.getInstance();
        futuro.add(Calendar.DAY_OF_MONTH, 10);
        assertEquals("", PasswordUtils.calcularIdade(sdf.format(futuro.getTime())));

        Calendar hoje = Calendar.getInstance();
        assertEquals("Menos de 1 mês", PasswordUtils.calcularIdade(sdf.format(hoje.getTime())));
    }

    @Test
    public void modeloPetDeveArmazenarEExporAtributosCorretamente() {
        Pet pet = new Pet(10, "Thor", "Cão", "Canis", "Golden Retriever",
                "Macho", "10/03/2022", "4 anos", "Grande", "foto.jpg");
        pet.setId(1);
        assertEquals(1, pet.getId());
        assertEquals(10, pet.getUsuarioId());
        assertEquals("Thor", pet.getNome());
        assertEquals("Golden Retriever", pet.getRaca());
        assertEquals("Grande", pet.getPorte());
    }

    @Test
    public void modeloAnuncioECompromissoDevemPreservarDados() {
        Anuncio anuncio = new Anuncio(2, "Passeio Diário", "Caminhada no parque",
                "Passeio", "Indaiatuba", "Centro", "15/12/2026", "09:00",
                "Por hora", "45.00", "img.png");
        anuncio.setId(5);
        assertEquals(5, anuncio.getId());
        assertEquals("Indaiatuba", anuncio.getCidade());
        assertEquals("45.00", anuncio.getValor());

        Compromisso comp = new Compromisso(2, "Consulta Vet", "Vacina anual",
                "Saúde", "20/12/2026", "14:30");
        comp.setId(8);
        assertEquals(8, comp.getId());
        assertEquals("Consulta Vet", comp.getTitulo());
        assertEquals("14:30", comp.getHorario());
    }

    @Test
    public void modeloUsuarioDeveArmazenarDadosDeAutenticacao() {
        Usuario u = new Usuario("Enzo", "enzo@exemplo.com", "19999990000",
                "salt:hash", "avatar.png", "Indaiatuba - SP", "local");
        u.setId(3);
        assertEquals(3, u.getId());
        assertEquals("Enzo", u.getNome());
        assertEquals("enzo@exemplo.com", u.getEmail());
        assertEquals("local", u.getTipoAutenticacao());
    }
}
