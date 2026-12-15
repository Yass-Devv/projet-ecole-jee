package com.s4m.jee.ecole.utils;

import java.security.GeneralSecurityException;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.util.Base64;

import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;

/**
 * Hachage des mots de passe avec PBKDF2 et un sel aleatoire par compte.
 *
 * <p>Format stocke : {@code iterations:sel:empreinte} (sel et empreinte en Base64).</p>
 */
public final class MotDePasse {

	private static final String ALGORITHME = "PBKDF2WithHmacSHA256";
	private static final int ITERATIONS = 120_000;
	private static final int TAILLE_SEL = 16;
	private static final int TAILLE_CLE = 256;

	private MotDePasse() {
	}

	/**
	 * Hache un mot de passe.
	 *
	 * @param clair mot de passe saisi
	 * @return empreinte a enregistrer en base
	 */
	public static String hacher(String clair) {
		byte[] sel = new byte[TAILLE_SEL];
		new SecureRandom().nextBytes(sel);
		Base64.Encoder b64 = Base64.getEncoder();
		return ITERATIONS + ":" + b64.encodeToString(sel) + ":" + b64.encodeToString(deriver(clair, sel, ITERATIONS));
	}

	/**
	 * Compare un mot de passe saisi a une empreinte enregistree.
	 *
	 * @param clair     mot de passe saisi (peut etre {@code null})
	 * @param empreinte valeur produite par {@link #hacher(String)}
	 * @return {@code true} s'ils correspondent, {@code false} aussi si l'empreinte est illisible
	 */
	public static boolean verifier(String clair, String empreinte) {
		if (clair == null || empreinte == null) {
			return false;
		}
		String[] parties = empreinte.split(":");
		if (parties.length != 3) {
			return false;
		}
		try {
			byte[] sel = Base64.getDecoder().decode(parties[1]);
			byte[] attendu = Base64.getDecoder().decode(parties[2]);
			// comparaison en temps constant
			return MessageDigest.isEqual(attendu, deriver(clair, sel, Integer.parseInt(parties[0])));
		} catch (IllegalArgumentException e) {
			return false;
		}
	}

	private static byte[] deriver(String clair, byte[] sel, int iterations) {
		PBEKeySpec spec = new PBEKeySpec(clair.toCharArray(), sel, iterations, TAILLE_CLE);
		try {
			return SecretKeyFactory.getInstance(ALGORITHME).generateSecret(spec).getEncoded();
		} catch (GeneralSecurityException e) {
			throw new IllegalStateException("Algorithme " + ALGORITHME + " indisponible", e);
		} finally {
			spec.clearPassword();
		}
	}
}
