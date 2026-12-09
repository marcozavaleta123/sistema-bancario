package com.pe.products.infraestructure.util;

import java.security.SecureRandom;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

public class RandomUtil {
	
    private static final String CARACTERES = "ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz0123456789";
	
    private static final SecureRandom RANDOM = new SecureRandom();
	
	public static String generateCode() {
		return IntStream.range(0, 5)
                .mapToObj(i -> String.valueOf(
                        CARACTERES.charAt(RANDOM.nextInt(CARACTERES.length()))
                ))
                .collect(Collectors.joining());
    }
	
	public static String generateNumberCreditCard() {
		return IntStream.range(0, 16)
                .map(i -> i == 0 ? RANDOM.nextInt(9) + 1 : RANDOM.nextInt(10))
                .mapToObj(String::valueOf)
                .collect(Collectors.joining());
    }
	
	public static String generateAccountNumber() {
		return IntStream.range(0, 13)
                .map(i -> i == 0 ? RANDOM.nextInt(9) + 1 : RANDOM.nextInt(10))
                .mapToObj(String::valueOf)
                .collect(Collectors.joining());
    }

}
