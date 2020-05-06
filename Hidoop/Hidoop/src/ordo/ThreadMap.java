package ordo;

import java.util.ArrayList;
import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.FileWriter;
import java.io.FileReader;
import java.io.File;

import map.MapReduce;
import formats.Format;
import formats.KVFormat;
import formats.LineFormat;
import config.Projet;

public class ThreadMap extends Thread {
	
	private ArrayList<String> listeFragments;
	private Format.Type formatFichierEntree;
	private MapReduce mapReduce;
	private Daemon daemon;
	private String nom;
    private ArrayList<String> listeNomsDaemons;
    private int numeroDaemon;
	
	public ThreadMap(ArrayList<String> frag, Format.Type formatEntree, MapReduce mr, Daemon demon, String nomFichierEntree,ArrayList<String> liste,int numero) {
		listeFragments = frag;
		formatFichierEntree = formatEntree;
		mapReduce = mr;
		daemon = demon;
		nom = nomFichierEntree;
        listeNomsDaemons = liste;
        numeroDaemon = numero;
	}
	
	public void run() {
		Format lectureMap;
		try {
	//		System.out.println(this.listeFragments.size());
			for (int i = 0; i<this.listeFragments.size();i++) {
				try { 
					if (this.formatFichierEntree == Format.Type.KV) {
						lectureMap = new KVFormat(Projet.path + "/"+ this.nom.split(".txt")[0] + "/" +this.listeFragments.get(i));
					} else {
						lectureMap = new LineFormat(Projet.path + "/"+ this.nom.split(".txt")[0] + "/" +this.listeFragments.get(i));
					}
					KVFormat ecritureMap = new KVFormat(Projet.path + "/"+ this.nom.split(".txt")[0] + "/" +this.listeFragments.get(i)+"_mapfragment_"+i);
		//			System.out.println(Projet.path + "/"+ this.nom.split(".txt")[0] + "/" +this.listeFragments.get(i)+"_mapfragment_"+i);
				try {
					this.daemon.runMap(mapReduce, lectureMap, ecritureMap);
					try {
            			this.daemon.fusionlocale(this.listeFragments,this.nom,i,this.listeNomsDaemons,this.numeroDaemon);
            		} catch (Exception exc) {
						exc.printStackTrace();
					}
				}catch(NullPointerException e){
					System.out.println("c'est fini");
				}
					} catch (Exception exc) {
						exc.printStackTrace();
				}
			}
			
			
		} catch (Exception exc) {
			exc.printStackTrace();
		}
        
	}
	
	
}

