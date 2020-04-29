package hdfs;

import java.io.IOException;
import java.io.EOFException;
import java.io.File;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.net.InetAddress;
import java.net.Socket;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;
import formats.*;
import config.Projet;




public class HdfsServeur {

	public static ArrayList<String> getDataNode(Commande cmd, String filename, Format.Type fmt, int NbBlocs ) {

		ArrayList<String> listeMachines = new ArrayList<String>();
		try {
			/* Récupération de l'adresse du NameNode */
			InetAddress adrNameNode = InetAddress.getByName(NameNode.NameNodeadresse);
			/* Connexion avec le NameNode et récupération des objets de lecture
			 * et d'écriture.*/
			Socket s = new Socket(Projet.address_NameNode, NameNode.portNameNodeClient);
//			Socket s = new Socket(adrNameNode, NameNode.portNameNodeClient);
			ObjectOutputStream bw = new ObjectOutputStream(s.getOutputStream());
			ObjectInputStream br = new ObjectInputStream(s.getInputStream());
			/* Envoi de la commande */
			String type;
			if(fmt == Format.Type.LINE) {
				type = "Line";
			}else {
				type = "Kv";
			}
			bw.writeObject("CMD_WRITE" + "@" + filename + "@" + type + "@" + Integer.toString(NbBlocs));


			/* Lecture de la liste des DataNodes*/
			ArrayList<String> listeRecu = (ArrayList<String>) br.readObject();
			listeMachines = listeRecu;
			bw.close();
			br.close();
			s.close();
		} catch (Exception e) {
			e.printStackTrace();
		}
		return listeMachines;
	}

	/**
	 * Methode qui contacte le DataNode et lui envoie un fichier (fragment) à stocker.
	 * 
	 * @param numBloc
	 *            : numéro du bloc
	 * @param adresseNode
	 *            : adresse du dataNode à contacter
	 * @param port
	 *            : numéro de port de la machine (datanode)
	 * @param localFSSourceFname
	 *            : nom du fichier
	 * @param blocfile
	 *            : le fichier bloc à stocker
	 * @param nb_bit_ecr
	 *            : nombre total de byte à écrire
	 * @param NbBlocs
	 *            : nombre de Blocs  
	 * @return
	 *            : nombre de bits lu et envoyé au dataNode qui represente la taille du bloc          
	 */
	public static long writeFileInDN(int numBloc, String adresseNode, int port, String localFSSourceFname, Format blocfile,Format.Type fmt ,
			long nb_bit_ecr, int NbBlocs) {
		try {
			Socket s = null;
			ObjectOutputStream oos =null;
			InetAddress adrNode = InetAddress.getByName(adresseNode);
			long nblu = 0;
			String str = "";
			String type;
			if (fmt == Format.Type.LINE) {type = "Line";}else {type = "Kv";}
			int num = 1;
			/* Envoi de la commande et la donnee*/
			s = new Socket(adrNode, port);
			oos = new ObjectOutputStream(s.getOutputStream());
			while (nblu < nb_bit_ecr) {
				KV FileKV = blocfile.read();
				try {
					if(FileKV != null) {
						if (type.equals("Line")) {
							/* Calcul du nombre de bits lu */
							nblu = nblu + FileKV.v.length()*8;
							str = FileKV.v;
						}else {
							/* Calcul du nombre de bits lu */
							nblu = nblu + (FileKV.k + KV.SEPARATOR + FileKV.v).length()*8;
							str = FileKV.k + KV.SEPARATOR + FileKV.v;
						}
						if(num==1) {
							oos.writeObject("CMD_WRITE" + '@' + localFSSourceFname + '@' + numBloc + '@' + type + '@' + "initialisation");
//							oos.flush();
							num = 0;
						}
						oos.writeObject("CMD_WRITE" + '@' + localFSSourceFname + '@' + numBloc + '@' + type + '@' + str);
						if((nblu >= nb_bit_ecr) || FileKV == null) {

							oos.writeObject("CMD_WRITE" + '@' + localFSSourceFname + '@' + numBloc + '@' + type + '@' + "finish");
	//						oos.flush();
							throw new NullPointerException();
						}
					}else {
						oos.writeObject("CMD_WRITE" + '@' + localFSSourceFname + '@' + numBloc + '@' + type + '@' + "finish");
//						oos.flush();
						throw new NullPointerException();
					}
				}catch (NullPointerException e) {
//					s.close();
					ObjectInputStream ois = new ObjectInputStream(s.getInputStream());
					String reponse = (String) ois.readObject();
					while(!reponse.equals("close")) {
						try {
							reponse = (String) ois.readObject();
						}catch(Exception x) {
							continue;
						}
					}
					s.close();
					return nblu;
				}
			}
			ObjectInputStream ois = new ObjectInputStream(s.getInputStream());
			String reponse = (String) ois.readObject();
			while(!reponse.equals("close")) {
				try {
					reponse = (String) ois.readObject();
				}catch(Exception x) {
					continue;
				}
			}
			s.close();
			return nblu;
		} catch (Exception e) {
			e.printStackTrace();
			return 0;
		}

	}

	public static Map<String, String> getListInode(Commande cmd, String fileName, String NomResultat) {
		Map<String, String> MapINodeRecu = new HashMap<String,String>();
		try {
			/* Récupération de l'adresse du NameNode */
			InetAddress adrNameNode = InetAddress.getByName(NameNode.NameNodeadresse);
			/*
			 * Connexion avec le NameNode et récupération des objets de lecture
			 * et d'écriture.
			 */
			Socket s = new Socket(Projet.address_NameNode, NameNode.portNameNodeClient);
//			Socket s = new Socket(adrNameNode, NameNode.portNameNodeClient);
			ObjectOutputStream bw = new ObjectOutputStream(s.getOutputStream());
			ObjectInputStream ois = new ObjectInputStream(s.getInputStream());
			/* Envoi de la commande */
			bw.writeObject(cmd + "@" + fileName + "@" + NomResultat);
			/* Récupération du Map Inoeud envoyé */
			Map<String, String> MapINode = (Map<String, String>) ois.readObject();
			MapINodeRecu = MapINode;

			bw.close();
			ois.close();
			s.close();
		} catch (NullPointerException e) {
			return null;
		} catch(Exception ex) {
			ex.printStackTrace();
		}
		return MapINodeRecu;
	}
	/**
	 * Methode qui contacte les DataNode et récupére le fichier lu
	 * 
	 * @param adresse
	 *            : adresses des dataNode à contacter
	 * @param port
	 *            : numéro de port des datanode
	 * @param filename
	 *            : nom du fichier où on veut stocker les fragments
	 * @param localName 
	 * 			  : nom qu'on donnera au fichier resultat
	 */
	public static void readFileFromDN(String fileName, String localName, Format.Type fmt, Map<String, String> MapINode,
			Format resultat) {
		try {
			int blocCourant = 1;
            new File(Projet.path + "/lecture").mkdir();
			if (fmt == Format.Type.LINE) {
				resultat = new LineFormat(Projet.path + "/lecture/" + localName);
			} else {
				resultat = new KVFormat(Projet.path + "/lecture/" + localName);}
			resultat.open(Format.OpenMode.W);
			String KeyMapInode,machine;
			int NumBloc = MapINode.size();
			String cle = "";
			Boolean isHdfs = false;
			if(localName.length() >= 13) {
				if(!localName.substring(0, 13).equals("fusion_totale")) {
					/*pour le Hdfs*/
					isHdfs = true;
				}else {
					isHdfs = false;
				}
			}else {
				/*pour le Hdfs*/
				isHdfs = true;
			}
			if(isHdfs) {
				for(int i = 1; i <= NumBloc ; i++) {
					cle = "Bloc" + Integer.toString(i);
					machine = MapINode.get(cle);
					String[] mach = machine.split("@");
					String adresse = mach[0];
					int port = Integer.parseInt(mach[1]);
					/* Récupération de l'adresse du DataNode */
					/*Connexion avec le DataNode et récupération des objets de lecture et d'écriture.*/
					Socket s = new Socket(adresse, port);
					ObjectInputStream ois = new ObjectInputStream(s.getInputStream());
					ObjectOutputStream oos = new ObjectOutputStream(s.getOutputStream());
					/* Envoi de la commande */
					String type;
					if (fmt == Format.Type.LINE) {type = "Line";}else {type = "Kv";}
					oos.writeObject("CMD_READ" + '@' + fileName + '@' + i + '@' + type + '@' + cle);
					oos.flush();
					try {
						String donnee = (String) ois.readObject();
						while(donnee != null) {
							resultat.write(donnee);
							String read = (String) ois.readObject();
							if(read != null) {
								donnee = read;
							}else {
								throw new EOFException();
							}
						}
					}catch(EOFException ex) {
						System.out.println("Bloc " + i + " a été bien reçu ");
						oos.close();
						s.close();
						continue;
					}catch(ClassNotFoundException e) {
						System.out.println("erreur");
						continue;
					}
				}
			}else {
				for(Map.Entry<String, String> entry : MapINode.entrySet()){
					KeyMapInode = entry.getKey();
					machine = entry.getValue();
					String[] mach = machine.split("@");
					String adresse = mach[0];
					int port = Integer.parseInt(mach[1]);
					/* Récupération de l'adresse du DataNode */
					/*Connexion avec le DataNode et récupération des objets de lecture et d'écriture.*/
					System.out.println(" ");
					Socket s = new Socket(adresse, port);
					ObjectInputStream ois = new ObjectInputStream(s.getInputStream());
					ObjectOutputStream oos = new ObjectOutputStream(s.getOutputStream());
					/* Envoi de la commande */
					String type;
					if (fmt == Format.Type.LINE) {
						type = "Line";
					}else {type = "Kv";}
					oos.writeObject("CMD_READ" + '@' + fileName + '@' + blocCourant + '@' + type + '@' + KeyMapInode);
					oos.flush();
					try {
						String donnee = (String) ois.readObject();
						while(donnee != null) {
							resultat.write(donnee);
							String read = (String) ois.readObject();
							if(read != null) {
								donnee = read;
							}else {
							 	throw new EOFException();
							}
						}
					}catch(EOFException ex) {
						System.out.println("Bloc " + blocCourant + " a été bien reçu ");
						oos.close();
						s.close();
						continue;
					}catch(ClassNotFoundException e) {
						System.out.println("erreur");
						continue;
					}
					blocCourant++;
					oos.close();
					s.close();
				}
			}

			resultat.close();
		}
		catch (IOException ex) {
			ex.printStackTrace();
		}
	}

	public static void deleteBloc(int numBloc, String adresse, int port, String fileName) {
		try {
			/* Récupération de l'adresse du DataNode */
			InetAddress adrNode = InetAddress.getByName(adresse);
			/*
			 * Connexion avec le DataNode et récupération des objets de lecture
			 * et d'écriture.
			 */
			Socket s = new Socket(adrNode, port);
			ObjectOutputStream oos = new ObjectOutputStream(s.getOutputStream());
			/* Envoi de la commande */
			oos.writeObject("CMD_DELETE" + '@' + fileName + '@' + Integer.toString(numBloc));
			oos.flush();
			oos.close();
			s.close();
		} catch (Exception e) {
			e.printStackTrace();
		}

	}
}
