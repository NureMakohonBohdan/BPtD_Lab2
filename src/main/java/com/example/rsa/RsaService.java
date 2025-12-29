package com.example.rsa;

import org.springframework.stereotype.Service;

import java.math.BigInteger;
import java.security.SecureRandom;

@Service
public class RsaService {

    private final BigInteger n;
    private final BigInteger e;
    private final BigInteger d;

    public RsaService() {
        SecureRandom random = new SecureRandom();

        int bitLength = 512;

        BigInteger p;
        BigInteger q;
        BigInteger phi;
        BigInteger eTmp = BigInteger.valueOf(65537);
        BigInteger dTmp;

        while (true) {
            p = BigInteger.probablePrime(bitLength / 2, random);
            q = BigInteger.probablePrime(bitLength / 2, random);
            phi = p.subtract(BigInteger.ONE).multiply(q.subtract(BigInteger.ONE));

            if (eTmp.gcd(phi).equals(BigInteger.ONE)) {
                dTmp = eTmp.modInverse(phi);
                break;
            }
        }

        this.n = p.multiply(q);
        this.e = eTmp;
        this.d = dTmp;

        System.out.println("RSA сервер запущено");
        System.out.println("n = " + n);
        System.out.println("e = " + e);
        System.out.println("d = " + d);
    }

    public BigInteger getN() {
        return n;
    }

    public BigInteger getE() {
        return e;
    }

    // Розшифрування рядка "c1 c2 c3 ..."
    public String decrypt(String cipherStr) {
        String[] parts = cipherStr.trim().split("\\s+");
        StringBuilder sb = new StringBuilder();

        for (String part : parts) {
            if (part.isEmpty()) continue;
            BigInteger c = new BigInteger(part);
            BigInteger m = c.modPow(d, n); // M = C^d mod n
            int code = m.intValue();
            sb.append((char) code);
        }

        return sb.toString();
    }
}
