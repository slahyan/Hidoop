package application;

import java.io.File;
import java.io.FileWriter;
import config.Projet;

public class GenerateurSequenceHalton {
	// fonction qui va générer fichier avec points
	public static void generateurFichier(String filename, int nbPoints) {
		try {
			Halton halton = new Halton(1);
			File fichier = new File(Projet.fichierSource + "/" + filename);
			FileWriter writer = new FileWriter(fichier);
			// pour pouvoir initialiser point on utilise le premier point du fichier
			double[] point = halton.nextPoint();
			writer.write(String.valueOf(point[0]) + "#" + String.valueOf(point[1]) + "\n");
			for(int i = 0; i < nbPoints; i++) {
				point = halton.nextPoint();
				writer.write(String.valueOf(point[0]) + "#" + String.valueOf(point[1]) + "\n");
			}
			writer.close();
		} catch (Exception exc) {
			exc.printStackTrace();
		}
	}
}
