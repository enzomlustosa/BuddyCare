package com.example.buddycare.utils;

import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.security.spec.InvalidKeySpecException;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.Locale;

import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;

public class PasswordUtils {

    private static final int ITERATIONS = 10000;
    private static final int KEY_LENGTH = 256;

    public static String gerarHashSenha(String senha) {
        try {
            byte[] salt = new byte[16];
            new SecureRandom().nextBytes(salt);
            byte[] hash = pbkdf2(senha.toCharArray(), salt);
            return bytesParaHex(salt) + ":" + bytesParaHex(hash);
        } catch (Exception e) {
            throw new RuntimeException("Erro ao gerar hash da senha", e);
        }
    }

    public static boolean verificarSenha(String senhaDigitada, String hashArmazenado) {
        if (senhaDigitada == null || hashArmazenado == null || !hashArmazenado.contains(":")) {
            return false;
        }
        try {
            String[] partes = hashArmazenado.split(":");
            byte[] salt = hexParaBytes(partes[0]);
            byte[] hashEsperado = hexParaBytes(partes[1]);
            byte[] hashCalculado = pbkdf2(senhaDigitada.toCharArray(), salt);

            if (hashCalculado.length != hashEsperado.length) {
                return false;
            }
            int diff = 0;
            for (int i = 0; i < hashCalculado.length; i++) {
                diff |= hashCalculado[i] ^ hashEsperado[i];
            }
            return diff == 0;
        } catch (Exception e) {
            return false;
        }
    }

    private static String bytesParaHex(byte[] bytes) {
        StringBuilder sb = new StringBuilder(bytes.length * 2);
        for (byte b : bytes) {
            sb.append(String.format(Locale.US, "%02x", b & 0xFF));
        }
        return sb.toString();
    }

    private static byte[] hexParaBytes(String hex) {
        int len = hex.length();
        byte[] data = new byte[len / 2];
        for (int i = 0; i < len; i += 2) {
            data[i / 2] = (byte) ((Character.digit(hex.charAt(i), 16) << 4)
                    + Character.digit(hex.charAt(i + 1), 16));
        }
        return data;
    }

    private static byte[] pbkdf2(char[] senha, byte[] salt)
            throws NoSuchAlgorithmException, InvalidKeySpecException {
        PBEKeySpec spec = new PBEKeySpec(senha, salt, ITERATIONS, KEY_LENGTH);
        SecretKeyFactory factory = SecretKeyFactory.getInstance("PBKDF2WithHmacSHA1");
        return factory.generateSecret(spec).getEncoded();
    }

    public static String calcularIdade(String dataNascimento) {
        if (dataNascimento == null || dataNascimento.trim().isEmpty()) {
            return "";
        }
        SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy", Locale.getDefault());
        sdf.setLenient(false);
        try {
            Date dataNasc = sdf.parse(dataNascimento.trim());
            if (dataNasc == null) {
                return "";
            }

            Calendar nasc = Calendar.getInstance();
            nasc.setTime(dataNasc);
            Calendar hoje = Calendar.getInstance();

            if (nasc.after(hoje)) {
                return "";
            }

            int anos = hoje.get(Calendar.YEAR) - nasc.get(Calendar.YEAR);
            int meses = hoje.get(Calendar.MONTH) - nasc.get(Calendar.MONTH);
            int dias = hoje.get(Calendar.DAY_OF_MONTH) - nasc.get(Calendar.DAY_OF_MONTH);

            if (dias < 0) {
                meses--;
            }
            if (meses < 0) {
                anos--;
                meses += 12;
            }

            if (anos >= 2) {
                return anos + " anos";
            } else if (anos == 1) {
                return "1 ano";
            } else if (meses >= 2) {
                return meses + " meses";
            } else if (meses == 1) {
                return "1 mês";
            } else {
                return "Menos de 1 mês";
            }
        } catch (ParseException e) {
            return "";
        }
    }
}
