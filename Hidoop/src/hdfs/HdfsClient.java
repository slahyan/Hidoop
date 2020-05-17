package hdfs;
import java.io.File;
import java.util.ArrayList;
import java.util.Map;
import java.util.Scanner;
import formats.*;
import config.Projet;

public class HdfsClient {

	public static long tempsTaille ;

	public static void HdfsDelete(String FileName) {
		/* récupération du noeud du fichier */
		/* la MapNode de l'INode associé au fichier qu'on veut supprimer*/
		Map<String, String> MapNode = HdfsServeur.getListInode(Commande.CMD_DELETE,FileName,"");

		int numBloc = 1;
		/* la liste contient les machines où les blocs du fichier existent, chaque machine a un bloc */
		ArrayList<String> listeMachines = new ArrayList<String>(MapNode.values());
		if (listeMachines != null) {
			/* Suppresion des blocs en contactant le dataNode adéquat */
			for(String machine : listeMachines) {
				String[] mach = machine.split("@");
				String adresse = mach[0];
				int port = Integer.parseInt(mach[1]);
				HdfsServeur.deleteBloc(numBloc,adresse, port, FileName);
				numBloc++;
			}
			File fichier = new File(FileName.split(".txt")[0]);
			if(fichier.isDirectory()) {
				System.out.println(FileName.split(".txt")[0]);
				fichier.delete();
				System.out.println("fichier est supprimé avec succès !");
			}
		} else {
			System.out.println("Erreur : Fichier inexistant.");
		}
	}

	/**
	 * @param fmt : le format du fichier
	 *
	 * @param localFSSourceFname : le nom du fichier source
	 */
	public static void HdfsWrite(Format.Type fmt, String localFSSourceFname) {
		Format source; // la format du fichier à envoyer
		long taille;  // sa taille

		/* on vérifie l'existence du fichier dans le local */
		File fichier = new File(Projet.fichierSource + "/" + localFSSourceFname);
		taille = fichier.length() * 8; // la taille du fichier en bits
		/* on détérmine le facteur de fragmentation*/
		long Facteur_Fragmentation ;
		if(taille <= 1 * (long)(Math.pow(10, 6)) * 8) {  // taille <= 1 mo
			//le facteur de fragmentation est égal à 100 koctet
			Facteur_Fragmentation = 100 * (long)(Math.pow(10, 3)) * 8;
//			Facteur_Fragmentation = 300 * 8;
		}else if( 1 * (long)(Math.pow(10, 6)) * 8 < taille && taille <= 30 * (long)(Math.pow(10, 6)) * 8) {    // 1 mo <= taille <= 30 Mo
			//le facteur de fragmentation est égal à 900 Ko
			Facteur_Fragmentation = 900 * (long)(Math.pow(10, 3)) * 8;
		}else if(30 * (long)(Math.pow(10, 6)) * 8 < taille && taille <= 150 * (long)(Math.pow(10, 6)) * 8){ // 30 Mo < taille <= 150 Mo
			//le facteur de fragmentation est égal à 5 Mo
			Facteur_Fragmentation = 5 * (long)(Math.pow(10, 6)) * 8;
		}else if(150 * (long)(Math.pow(10, 6)) * 8 < taille && taille <= 600 * (long)(Math.pow(10, 6)) * 8){ // 150 Mo < taille <= 600 Mo
			//le facteur de fragmentation est égal à 32 Mo
			Facteur_Fragmentation = 32 * (long)(Math.pow(10, 6)) * 8;
		}else if(600 * (long)(Math.pow(10, 6)) * 8 < taille && taille <= 1500 * (long)(Math.pow(10, 6)) * 8){ // 600 Mo < taille <= 1.5 Gb
			//le facteur de fragmentation est égal à 64 Mo
			Facteur_Fragmentation = 64 * (long)(Math.pow(10, 6)) * 8;
		}else if(1500 * (long)(Math.pow(10, 6)) * 8 < taille && taille <= 6000 * (long)(Math.pow(10, 6)) * 8){ // 1.5 Gb  < taille <= 6 Gb
			//le facteur de fragmentation est égal à 100 Mo
			Facteur_Fragmentation = 100 * (long)(Math.pow(10, 6)) * 8;
		}else {
			//sinon le facteur de fragmentation est égal à 130 Mo
			Facteur_Fragmentation = 130 * (long)(Math.pow(10, 6)) * 8;
		}

		/*Calcul du nombre de blocs*/
		Format file;
		if(fmt == Format.Type.LINE) {
			file = new LineFormat(Projet.fichierSource + "/" + localFSSourceFname);
		}else {
			file = new KVFormat(Projet.fichierSource + "/" + localFSSourceFname);
		}
		file.open(Format.OpenMode.R);
		KV FileKV = file.read();
		long facteur = Facteur_Fragmentation;
		long compt = 0;
		int numbloc = 0;
		System.out.println("Calcul de la taille du fichier ...");
		long t4 = System.currentTimeMillis();
		boolean continuer = true;
		while(continuer) {
			while(compt<facteur) {
				if(fmt == Format.Type.LINE) {
					compt = compt + FileKV.v.length()*8;
				}else {
					compt = compt + (FileKV.k + KV.SEPARATOR + FileKV.v).length()*8;
				}
				
				FileKV = file.read();
				if(FileKV == null) {
					continuer = false;
					numbloc++;
					break;
				}
			}
			if(FileKV == null) {
				continuer = false; // c'est la fin du fichier
			}else {
				continuer = true; // on passera à autre bloc
				numbloc++;
				compt = 0;  // on initialise le compteur après chaque bloc compté
			}
		}
		file.close();
		long t5 = System.currentTimeMillis();
		System.out.println("Calcul de la taille du fichier été terminé en temps de " +(t5-t4) + " ms");
		HdfsClient.tempsTaille = t5 - t4;

		
		if (fichier.exists()) {
			/* Récupération de la liste de machines (dataNode) où on va envoyer les fragments (Blocs) sous la forme "addresse@port*/
			ArrayList<String> listeDeMachines = HdfsServeur.getDataNode(Commande.CMD_WRITE, localFSSourceFname,fmt,numbloc);
			int numBlocs = listeDeMachines.size();
			
			/*chaque element est de la forme : adresse_de_DataNode@port_De_DataNode*/
			System.out.println("taille du fichier : " + taille + " bit  et " + taille / ((long)(Math.pow(10, 6)) * 8) + " mo");
			System.out.println("facteur de fragmentation : " + Facteur_Fragmentation + " bit  et " + Facteur_Fragmentation / ((long)(Math.pow(10, 6)) * 8) + " mo");
			System.out.println("nb de blocs : " + numBlocs);
			/** Envoi des données aux Machines (DataNodes) */
			
			/* Création du fichier dans son format adéquat */
			/* on supposera que le fichier texte à lire est*/
			
			if (fmt == Format.Type.LINE) {
				source = new LineFormat(Projet.fichierSource + "/" + localFSSourceFname);
			} else {
				source = new KVFormat(Projet.fichierSource + "/" + localFSSourceFname);
			}
			try {
				Thread pr = new Thread(new LanceurWrite(listeDeMachines, taille, source, fmt, localFSSourceFname, numBlocs, Facteur_Fragmentation));
				pr.start();
				/* On attend que l'éxécution du Thread pr soit terminée*/
				pr.join();

			} catch (NullPointerException ex) {
				System.out.println("le fichier n'existe pas ! veuillez ressayer");
			}
			catch (Exception e) {
				System.out.println("Erreur ! veuillez ressayer");
				e.printStackTrace();
			}
		} else {
			fichier.mkdir();
			System.out.println("Erreur : Fichier inexistant localement ou vous avez trompé du nom de fichier .");
		}
	}

	/**
	 * @param FileName : nom du fichier qu'on veut récupèrer
	 * @param localName : nom qu'on donnera au fichier resultat
	 * @param fmt : format du fichier*/
	public static void HdfsRead(String FileName, String localName, Format.Type fmt) {
		 long t1 = System.currentTimeMillis();
		/* récupération du noeud du fichier */
		/* la liste contient les machines où les blocs du fichier existent, chaque machine a un bloc */
		Map<String, String> MapInode = HdfsServeur.getListInode(Commande.CMD_READ, FileName, localName );
		if(MapInode.values().size() == 0) {
			System.out.println("le fichier n'existe pas ..");
		}else {
			File fichier = new File(Projet.path + "/lecture/" + localName);
			/*créer le fichier et le remplir */
			Format resultat = null;
			
			HdfsServeur.readFileFromDN(FileName,
					localName, fmt, MapInode, resultat );

		}
	    long t2 = System.currentTimeMillis();
		System.out.println("Opération Read a été terminé" + " en temps de = "+(t2-t1) + " ms");
	}


	public static void main(String[] args) {

		Scanner sc1 = new Scanner(System.in);
		System.out.println("-------------------------------------------------------");
		System.out.println("-------------------------------------------------------");
		System.out.println("Bienvenue sur la plateforme HDFS Version2");
		System.out.println("-------------------------------------------------------");
		System.out.println("-------------------------------------------------------");


		Scanner sc2 = new Scanner(System.in);

		do {
			System.out.println("-------------------------------------------------------");
			System.out.println("-------------------------------------------------------");

			System.out.println("Veuillez saisir le nom de votre fichier");
			String nameFile = sc2.nextLine();
			System.out.println("Veuillez choisir le format de votre fichier (kv/line)");
			String format = sc2.nextLine();
			try {

				System.out.println("Veuillez choisir une commande (write/read/delete)");
				String commande = sc2.nextLine();
				if(commande.equals("read")) {
					System.out.println("Veuillez choisir le nom qu'on va attribuer au fichier ");
					Scanner sc3 = new Scanner(System.in);
					Format.Type fmtr;
					if (format.equals("line")) {
						fmtr = Format.Type.LINE;
					}else if (format.equals("kv")) {
						fmtr = Format.Type.KV;
					}else {
						return;
					}
					HdfsRead(nameFile, sc3.nextLine(), fmtr);
					continue;

				}else if(commande.equals("write")) {
					Format.Type fmt;
					if (format.equals("line")) { 
						fmt = Format.Type.LINE;
					}else if (format.equals("kv")) {
						fmt = Format.Type.KV;
					}else {
						return;
					}
					try{
				        long t1 = System.currentTimeMillis();
						HdfsWrite(fmt, nameFile);
				        long t2 = System.currentTimeMillis();
				        System.out.println("Opération Write a été terminé en temps de " +(t2-t1) + " ms");
				        continue;
					}catch(NullPointerException c) {
						System.out.println("le fichier n'existe pas ! veuillez ressayer");
					}

					continue;
				}else if( commande.equals("delete")) {
					 long t1 = System.currentTimeMillis();
					HdfsDelete(nameFile);
			        long t2 = System.currentTimeMillis();
			        System.out.println("Opération Delete a été terminé en temps de " +(t2-t1) + " ms");
					continue;
				}
			} catch (Exception ex) {
				ex.printStackTrace();
			}
			System.out.println("-------------------------------------------------------");
			System.out.println("-------------------------------------------------------");
		} while(true);


	}
}

