package onLine;

import java.io.IOException;
import java.io.InputStream;
import java.net.HttpURLConnection;
import java.net.URI;
import java.nio.charset.StandardCharsets;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import calc.commandes;

public class verificationNewVersion {

	public static final String RELEASES_URL = "https://github.com/1-pablo-rodriguez/analyseCalc/releases";
	private static final String API_DERNIERE_VERSION =
			"https://api.github.com/repos/1-pablo-rodriguez/analyseCalc/releases/latest";
	private static final Pattern TAG_VERSION =
			Pattern.compile("\"tag_name\"\\s*:\\s*\"[vV]?(\\d+\\.\\d+\\.\\d+)\"");

	public verificationNewVersion() {
		commandes.newVersion = false;
		commandes.nameNewVersion = "";
		HttpURLConnection connexion = null;
		try {
			connexion = (HttpURLConnection) URI.create(API_DERNIERE_VERSION).toURL().openConnection();
			connexion.setRequestProperty("Accept", "application/vnd.github+json");
			connexion.setRequestProperty("User-Agent", "analyseCalc/" + commandes.version);
			connexion.setConnectTimeout(2500);
			connexion.setReadTimeout(3000);

			if (connexion.getResponseCode() != HttpURLConnection.HTTP_OK) return;

			try (InputStream flux = connexion.getInputStream()) {
				String reponse = new String(flux.readAllBytes(), StandardCharsets.UTF_8);
				Matcher tag = TAG_VERSION.matcher(reponse);
				if (tag.find() && versionNombre(tag.group(1)) > 0) {
					commandes.nameNewVersion = "V" + tag.group(1);
					commandes.newVersion = true;
					System.out.println("Nouvelle version disponible : " + commandes.nameNewVersion);
				}
			}
		} catch (IOException | NumberFormatException e) {
			System.out.println("Impossible de vérifier les mises à jour d’analyseCalc : " + e.getMessage());
		} finally {
			if (connexion != null) connexion.disconnect();
		}
	}

	/** Retourne le numéro de version disponible sous forme d'entier s'il est plus récent, sinon zéro. */
	public static Integer versionNombre(String versionDisponible) {
		String[] actuelle = commandes.version.replaceFirst("^[vV]", "").split("\\.");
		String[] disponible = versionDisponible.replaceFirst("^[vV]", "").split("\\.");

		if (actuelle.length != 3 || disponible.length != 3) return 0;
		for (int i = 0; i < actuelle.length; i++) {
			int numeroActuel = Integer.parseInt(actuelle[i]);
			int numeroDisponible = Integer.parseInt(disponible[i]);
			if (numeroDisponible < numeroActuel) return 0;
			if (numeroDisponible > numeroActuel) {
				return Integer.parseInt(disponible[0]) * 1000000
						+ Integer.parseInt(disponible[1]) * 1000 + Integer.parseInt(disponible[2]);
			}
		}
		return 0;
	}
}
