package application;

import java.util.HashMap;
import java.util.Map;
import java.util.Scanner;

import ordo.Job;
import map.MapReduce;
import formats.Format;
import formats.FormatReader;
import formats.FormatWriter;
import formats.KV;
import hdfs.HdfsClient;

import application.GenerateurSequenceHalton;




public class QuasiMonteCarlo implements MapReduce {
	private static final Long serialVersionUID = 1L;

	public void map(FormatReader reader, FormatWriter writer) {

		Map<String, String> hm = new HashMap<String, String>();
		KV kv;

		while ((kv = reader.read()) != null) {
			String point = kv.v;
			// on récupère coordonnées
			String[] coordonnees = point.split("#");
			if (point.length() == 0) {
				continue;
			} else {
				double x = Double.parseDouble(coordonnees[0]);
				double y = Double.parseDouble(coordonnees[1]);
			
				// on verifie si le point est dans la région
				// pas dans la région
				if (( x*x + y*y) > 0.25) {
					hm.put(point, "outside");
				} else {
					hm.put(point, "inside");
				}
			}
			
			} for (String p : hm.keySet()) {
				writer.write(new KV(p, hm.get(p)));
			}
			
	}

	public void reduce(FormatReader reader, FormatWriter writer) {
		KV kv;
		int nbPointsInside = 0;
		int nbPointsTotal = 0;
		double sommeEstimations = 0.0;
		double nbEstimations = 0.0;
		while((kv = reader.read()) != null) {
			// si on est aux reduces intermédiaire
			if (kv.v.equals("inside") || kv.v.equals("outside")) {
				if (kv.v.equals("inside")) {
					nbPointsInside += 1;
				}
				nbPointsTotal += 1;
			// si on est dans notre reduce final avec les différentes estimations
			} else {
				sommeEstimations += Double.parseDouble(kv.v);
				nbEstimations += 1.0;
			}
		// reduces intermediaires
		} if (nbPointsTotal > 0) {
			double estimationPi = 16 * ((double) nbPointsInside / nbPointsTotal);
			writer.write(new KV("estimation pi ",String.valueOf(estimationPi)));
		// reduce final
		} else {
			// on fait la moyenne
			double estimationPiFinale = sommeEstimations / nbEstimations ;
			writer.write(new KV("estimation pi",String.valueOf(estimationPiFinale)));
		}
	}

		public static void main(String[] args) {
        int nombres_tentatives = 0;
        boolean bool = true;
        while (nombres_tentatives < 5 && bool) {
		    Job j = new Job();
		    GenerateurSequenceHalton.generateurFichier("sourceMonteCarlo.txt", Integer.parseInt(args[0]));
		    j.setInputFormat(Format.Type.LINE);
		    j.setInputFname("sourceMonteCarlo.txt");
		    j.setOutputFname("pi_estimation.txt");
		    j.fragmenterFichier();
            nombres_tentatives = nombres_tentatives + 1;            
            long t1 = System.currentTimeMillis();
		    j.startJob(new QuasiMonteCarlo());
            long t2 = System.currentTimeMillis();
            System.out.println("time in ms = "+(t2-t1));
            if ((t2 - t1) < 3000000) {
                bool = false;
            } else {
                System.out.println("erreur ... nouvelle tentative");
                HdfsClient.HdfsDelete(args[0]);
            }
        }
        if (nombres_tentatives >= 10) {
            System.out.println("erreur...abandon");
            HdfsClient.HdfsDelete(args[0]);
        }
       
		System.exit(0);
	}
}
