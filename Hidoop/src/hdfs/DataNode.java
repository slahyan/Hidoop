package hdfs;

import java.io.File;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.net.InetAddress;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.HashMap;
import java.util.Map;
import formats.Format;
import formats.LineFormat;
import formats.KVFormat;
import formats.KV;
import config.Projet;


/* Gestion de la connexion avec NameNode et Client - gestion de la création du fichier et des blocs*/
public class DataNode {

	public int port;						//le port du DataNode avec le client
	public Map<String, Integer> listebloc;		// la liste des blocs qui sont dans le DataNode ( Nom fichier => numero de bloc
	public String NomRep;					    // 	Nom du repertoire où on stockera les fragments = nom du fichier

	public DataNode(int port) {
		this.listebloc = new HashMap<String, Integer>();
		this.port = port;
	}

	public static void main(String[] args) {
		try {
			/* Récupération de l'adresse de la machine. */
			InetAddress adresse = InetAddress.getLocalHost();
			/* Connexion au NameNode */
			InetAddress adrnamenode = InetAddress.getByName(NameNode.NameNodeadresse);
			Socket s = new Socket(Projet.address_NameNode, NameNode.portNameNodeData);
//			Socket s = new Socket(adresse, NameNode.portNameNodeData);
			/* Récupération des objets de lecture et d'écriture sur le socket. */
			ObjectOutputStream bw = new ObjectOutputStream(s.getOutputStream());
			ObjectInputStream br = new ObjectInputStream(s.getInputStream());
			/* Envoi de l'adresse de la machine au NameNode */
			bw.writeObject(adresse.getHostAddress());
			/* Récéption du numero de port à utiliser pour communiquer avec le client */
			String portstr = (String) br.readObject();
			int port = Integer.parseInt(portstr);
			/* Création de l'instance avec le port recu du NameNode */
			DataNode datanode = new DataNode(port);

			System.out.println("-------------------------------------------------------------------------------------------------------");
			System.out.println("-------------------------------------------------------------------------------------------------------");
			System.out.println(adresse.getHostName());
			System.out.println("Data Node " + "dans la machine : " + adresse.getHostName() + " et dont le port est " + port + " a été bien lancée");
			System.out.println("-------------------------------------------------------------------------------------------------------");
			System.out.println("-------------------------------------------------------------------------------------------------------");

			try {
				s.close();
				/* Démarrage du serveur de socket */
				ServerSocket ss = new ServerSocket(port);
				/* Récéption et traitement des commandes du client */
                new File(Projet.path).mkdirs();
				while (true) {
					try {
						/* Reception de la connexion du client */
						Socket so = ss.accept();
						/* Récupération des objets de lecture et d'écriture */
						ObjectOutputStream ous = new ObjectOutputStream(so.getOutputStream());
						ObjectInputStream br1 = new ObjectInputStream(so.getInputStream());
						/* Lecture de la commande et la donnée associée (ligne). */
						String cmd = null;
						try {
							String commande = (String) br1.readObject();
							cmd = commande;
						}catch(Exception e) {
							e.printStackTrace();
						}
						String[] cmdsplit = cmd.split("@");
						/* Filtrage et traitement de la commande. */
						if (cmdsplit[0].equals("CMD_WRITE")) {
							Format resultat = null;
							boolean continuer = true;

							while(continuer) {
								cmdsplit = cmd.split("@");
								/* récupération du nom du fichier. */
								String filename = cmdsplit[1];
								/* récupération du numéro du Bloc. */
								int numBloc = Integer.parseInt(cmdsplit[2]);
								/* récupération du type du format. */
								String type = cmdsplit[3];
								/*on distincte la premiere ou la derniere donnee recu */
								boolean keep = true;
								boolean first = false;
								if(cmdsplit[4].equals("finish")) {
									keep = false;
								}else if(cmdsplit[4].equals("initialisation")) {
									first = true;
								}
								/*Création du Répértoire avec le nom du fichier s'il existe pas*/
								String[] tab = filename.split(".txt");
								datanode.NomRep = Projet.path + "/" + tab[0];
								File rep = new File(datanode.NomRep);
								if(!rep.exists()) {
									rep.mkdir();
								}
								/** Lecture des données et les stocker dans un fragment dans le répértoire du fichier
								 * creer le fragment pour la première récéption */
								File frag = new File(rep.getAbsolutePath() + "/" + "Bloc" + numBloc);
								if(keep) {
									if(first) {
										System.out.println("Reception d'une opération Write de BLOC" + cmdsplit[2] + " du fichier "+ cmdsplit[1]);
										if (type.equals("Line")) {
											resultat = new LineFormat(rep.getAbsolutePath() + "/" + "Bloc" + numBloc);
										} else {
											resultat = new KVFormat(rep.getAbsolutePath() + "/" + "Bloc" + numBloc);
										}
										resultat.open(Format.OpenMode.W);
									}else {
										/*lecture de la donnée associée (ligne) à la commande*/
										String data_recu = cmdsplit[4];
										/* écriture de la donnée dans le bloc */
										resultat.write(data_recu);
									}
									try {
										String commande = (String) br1.readObject();
										if(commande != null) {
											cmd = commande;
											continuer = true;
										}else {
											continuer = false;
										}
									}catch(NullPointerException e) {
										/* on ajoute le bloc à la liste des blocs*/
										datanode.listebloc.put(filename, numBloc);
										/*on ferme le socket*/
										resultat.close();
										ous.writeObject("close");
										ous.close();
										br1.close();
										so.close();
										continuer = false;
										break;
									}
								}else {
									/* on ajoute le bloc à la liste des blocs*/
									datanode.listebloc.put(filename, numBloc);
									/*on ferme le socket*/
									resultat.close();
									ous.writeObject("close");
									ous.close();
									br1.close();
									so.close();
									continuer = false;
									break;
								}
							}
						} else if (cmdsplit[0].equals("CMD_READ")) {
							/* récupération du nom du fichier. */
							System.out.println("Reception d'une opération Read de " + cmdsplit[4] + " du fichier "+ cmdsplit[1]);
							String filename = cmdsplit[1];
							/*nom du répertoire où se trouve le bloc*/
							String rep = filename.split(".txt")[0];
							/* récupération du numéro du Bloc. */
							int numBloc = Integer.parseInt(cmdsplit[2]);
							/* récupération du type du fichier. */
							String type = cmdsplit[3];
							/* récupération du clé de la Map de Inode. */
//							String KeyMapInode = cmdsplit[4];
							String KeyMapInode = "fusion_locale_"+adresse.getHostName()+"_red";
							String name = KeyMapInode.substring(0, 3);
							Format resultat;
							if (type.equals("Line")) {
								resultat = new LineFormat(Projet.path + "/" +rep + "/" + KeyMapInode); 
							}else {
								resultat = new KVFormat(Projet.path + "/" + rep + "/" + KeyMapInode);
							}
							File fichier = new File(Projet.path + "/" + rep + "/" + KeyMapInode);
							KV FileKV;
							resultat.open(Format.OpenMode.R);
							String str = "";
							try {
								FileKV = resultat.read();
								while (FileKV != null){
									if(type.equals("Line")) {
										str = FileKV.v;
									}else {
										str = FileKV.k + KV.SEPARATOR + FileKV.v;
									}
									/* Envoi de la commande */
									ous.writeObject(str);
									FileKV = resultat.read();
								}
							}catch (NullPointerException e) {
								//continue;
								System.out.println("l'envoie du bloc a été terminé");
								continue;
							}
							ous.flush();
							resultat.close();
							ous.close();
							so.close();
						}else if(cmdsplit[0].equals("CMD_DELETE")) {
							/* récupération du nom du fichier. */
							String filename = cmdsplit[1];
							int numBloc = Integer.parseInt(cmdsplit[2]);
							System.out.println("Reception d'une opération delete de BLOC" + cmdsplit[2] + " du fichier "+ filename);
							/* Suppresion du bloc */
							String rep = filename.split(".txt")[0];
							File bloc = new File(Projet.path + "/" + rep + "/Bloc" + numBloc);
							bloc.delete();
							/*on retire de la liste de ses blocs*/
							datanode.listebloc.remove(filename,numBloc);
						}
					}catch(NullPointerException e) {
						System.out.println("l'envoie a été terminé");
					}
				}
				
			} catch (Exception e) {
				e.printStackTrace();
			}
		} catch (Exception e) {
			e.printStackTrace();
		}
	}
}
