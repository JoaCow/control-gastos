package edu.uio.controlgastos.autenticacion.service;

import java.security.GeneralSecurityException;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.security.spec.KeySpec;
import java.util.Base64;
import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

/**
 * Cifrado de contraseñas con PBKDF2-HMAC-SHA256, que viene incluido en Java (no necesita librerías).
 *
 * Cada contraseña lleva una sal aleatoria distinta, y el algoritmo se repite muchas veces
 * a propósito para que probar contraseñas por fuerza bruta sea lento.
 * El resultado se guarda así: {@code pbkdf2-sha256$iteraciones$sal$hash} (sal y hash en Base64).
 */
@Component
public class CifradorPbkdf2 implements CifradorContrasenas {

    private static final String ALGORITMO = "PBKDF2WithHmacSHA256";
    private static final String PREFIJO = "pbkdf2-sha256";
    private static final String SEPARADOR = "$";
    private static final int PARTES = 4;
    private static final int BYTES_SAL = 16;
    private static final int BITS_HASH = 256;

    private final int iteraciones;
    private final SecureRandom aleatorio = new SecureRandom();

    /** @param iteraciones repeticiones del algoritmo (OWASP recomienda 600 000 para esta variante) */
    public CifradorPbkdf2(@Value("${app.contrasenas.iteraciones:600000}") int iteraciones) {
        if (iteraciones < 1) {
            throw new IllegalArgumentException("Las iteraciones deben ser mayores que cero");
        }
        this.iteraciones = iteraciones;
    }

    @Override
    public String cifrar(String contrasena) {
        byte[] sal = new byte[BYTES_SAL];
        aleatorio.nextBytes(sal);
        byte[] hash = derivar(contrasena, sal, iteraciones);
        Base64.Encoder base64 = Base64.getEncoder();
        return String.join(SEPARADOR, PREFIJO, String.valueOf(iteraciones),
                base64.encodeToString(sal), base64.encodeToString(hash));
    }

    @Override
    public boolean coincide(String contrasena, String cifrada) {
        String[] partes = cifrada.split("\\" + SEPARADOR);
        if (partes.length != PARTES || !PREFIJO.equals(partes[0])) {
            return false;
        }
        Base64.Decoder base64 = Base64.getDecoder();
        byte[] sal = base64.decode(partes[2]);
        byte[] esperado = base64.decode(partes[3]);
        byte[] calculado = derivar(contrasena, sal, Integer.parseInt(partes[1]));
        // Comparación en tiempo constante: no revela cuántos bytes coinciden.
        return MessageDigest.isEqual(esperado, calculado);
    }

    private static byte[] derivar(String contrasena, byte[] sal, int iteraciones) {
        KeySpec especificacion = new PBEKeySpec(contrasena.toCharArray(), sal, iteraciones, BITS_HASH);
        try {
            return SecretKeyFactory.getInstance(ALGORITMO).generateSecret(especificacion).getEncoded();
        } catch (GeneralSecurityException e) {
            throw new IllegalStateException("No se pudo cifrar la contraseña: " + ALGORITMO + " no está disponible", e);
        }
    }
}
