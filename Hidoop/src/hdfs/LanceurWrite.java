package hdfs;

import formats.Format;
import java.util.ArrayList;

public class LanceurWrite implements Runnable {

	private ArrayList<String> listeDeMachines; // liste de machines où on va stocker les fragments tel que fragment i
											   // est associé à la machine d'indice i dans la liste
											   // il se peut que la meme machine se répète dans la liste si le nombre 
												// de fragments est supérieur au nombre de machines
											  // exemple : {"DataNode1_adresse@Port1"}
	private long taille;				// Taille du fichier
	private Format source;
	private String localFSSourceFname;
	private int NbBlocs;  				// nombre de fragments à envoyer = nombre de machine dans listeDeMachines
	private long Facteur_Fregmentation;           // la taille maximale de chaque fragment
	private Format.Type fmt;
	
	public LanceurWrite(ArrayList<String> listeDataNodes, long taille, Format source, Format.Type fmt, String localFSSourceFname, int NumBlocs,
			long fact) {
		this.listeDeMachines = listeDataNodes;
		this.taille = taille;
		this.source = source;
		this.localFSSourceFname = localFSSourceFname;
		this.NbBlocs = NumBlocs;
		this.Facteur_Fregmentation = fact;
		this.fmt = fmt;
	}

	@Override
	public void run() {
		
		long nb_bit_ecr = 0; /* Nombre de bits à  écrire dans la machine*/
		long nb_bit_envoye = 0; /* Nombre de bits envoyé en réalité */
		
		int i = 1;    // bloc number i
		long size = this.taille; // la taille du fichier qui reste à envoyer
		this.source.open(Format.OpenMode.R);
		
		/** accès au fichier source en exclusion mutuelle*/
//		synchronized(this.source){
			for (String machine : this.listeDeMachines) {

				String[] mach = machine.split("@");
				String adresse = mach[0];
				int port = Integer.parseInt(mach[1]);

				if ((i < NbBlocs)&& (size > this.Facteur_Fregmentation)) {
					nb_bit_ecr = this.Facteur_Fregmentation;
				}else if((i == NbBlocs)&& (size > 0)){
					nb_bit_ecr = size;
				}
				try {
					long t1 = System.currentTimeMillis();
					nb_bit_envoye = HdfsServeur.writeFileInDN(i, adresse, port, localFSSourceFname, source, fmt, nb_bit_ecr, NbBlocs);
					long t2 = System.currentTimeMillis();
					
					
				//	if(nb_bit_envoye != -2) {
						System.out.println("le bloc numéro " + i +" a été écrit pendant time in ms = "+(t2-t1));
						
						size = size - nb_bit_envoye;
						if(nb_bit_envoye == 0) {
							size = 0;
						}

						if(nb_bit_envoye == -1) {
							size = 0;
							throw new NullPointerException();
						}
					//}else {
					//	/*résultat retourné est -2 donc c'est la fin du fichier*/
					//	System.out.println("Après vérification, le nombre de blocs alors est : " + (NbBlocs - 1) );
					//	break;
				//	}
				} catch (Exception e) {
					System.out.println("Opération de write non effectuée");
					break;
				}
				i++;
			}
		
		this.source.close();
	}
//	}

}
