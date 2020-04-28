package hdfs;

import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.net.InetAddress;
import java.net.ServerSocket;
import java.net.Socket;
import java.net.UnknownHostException;
import java.rmi.Naming;
import java.rmi.RemoteException;
import java.rmi.registry.LocateRegistry;
import java.rmi.server.UnicastRemoteObject;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;




public class NameNode extends UnicastRemoteObject implements NameNodeInterface {

	protected NameNode() throws RemoteException {
		NameNode.catalogue = new HashMap<String, INode>();
		NameNode.listemachines  = new HashMap<Integer, String>();
		ArrayList<Couple> ListDeamons = new ArrayList<Couple>();
	}



	public static final int portNameNodeClient = 5000;  // port pour communiquer avec le client
	public static final int portNameNodeData = 10000;  // port du NameNode pour communiquer avec les DataNodes
	public static final int portClientDataNode= 9990;// port que le premier DataNode utilise pour communiquer avec le client, puis on l'incéremente à chaque dataNode connecté
	public static  String NameNodeadresse;

	/* nomFichier => INode associé */
	public static Map<String, INode> catalogue;  // Map qui contient les fichiers qui existent
	/* port -> IP adress */
	public static Map<Integer, String> listemachines; // Map qui contient les DataNodes qui sont lancés

	public static ArrayList<Couple> ListDeamons = new ArrayList<Couple>(); /// liste de deamons

	public void AjouterDaemon(int port, String hostAddress) {
		Couple c = new Couple(hostAddress,port);
		ListDeamons.add(c);
	}

	@Override
	public ArrayList<Couple> getListeDaemon() {
		return ListDeamons;
	}

	public void AjouterCouple(Couple couple) {
		ListDeamons.add(couple);
	}

	public  Map<Integer, String> getListeMachines() {
		return listemachines;
	}

	public  void AjouterMachine(int numBloc, String machine) {
		listemachines.put(numBloc,machine);
	}


	public  Map<String, INode> getCatalogue() {
		return catalogue;
	}

	public void setCatalogue(Map<String, INode> catalogue) {
		NameNode.catalogue = catalogue;
	}



	public static void main(String[] args) {

		/*Configurer le NameNode*/
		NameNode.catalogue = new HashMap<String, INode>();
		NameNode.listemachines  = new HashMap<Integer, String>();





		try {
			/* récupérer l'adresse de la machine quand le NameNode est lancé*/
			InetAddress adresse = InetAddress.getLocalHost();
			NameNode.NameNodeadresse = adresse.getHostAddress();


			System.out.println("-------------------------------------------------------------------------------------------------------");
			System.out.println("-------------------------------------------------------------------------------------------------------");
			System.out.println("Name Node qui est dans la machine : " + adresse.getHostName() +" a été bien lancée");
			System.out.println("-------------------------------------------------------------------------------------------------------");
			System.out.println("-------------------------------------------------------------------------------------------------------");
		} catch (UnknownHostException e) {
			e.printStackTrace();
		}


		try {
			ServerSocket serverEnregis = new ServerSocket(NameNode.portNameNodeData);
			/*1ere etape : Enregistrer les dataNodes connectes*/

			/*
			 * LANCEMENT d'UN THREAD QUI ENREGISTRE en permanence les Datanodes qui se connectent
			 */
			new Thread(new EnregistrementDataNodes(serverEnregis)).start();

		} catch (IOException e1) {
			e1.printStackTrace();
		}

		try {
			LocateRegistry.createRegistry(6061);
			NameNode namenode = new NameNode();
			Naming.rebind("//" + InetAddress.getLocalHost().getHostName() + ":" + 6061 + "/namenode", namenode);
		}catch(Exception ex){}

		/*2ieme étape : Envoyer les INode correspondant au nom du fichier reçu*/
		try {
			ServerSocket ss = new ServerSocket(NameNode.portNameNodeClient);


			int k = 0;
			while (true) {
				Socket s = ss.accept();

				//			System.out.println("Nombre de machines fonctionnelles : " + NameNode.listemachines.size());
				ObjectInputStream ois = new ObjectInputStream(s.getInputStream());
				ObjectOutputStream oos = new ObjectOutputStream(s.getOutputStream());


				String cmd = (String) ois.readObject();
				/*cmd "@" filename "@" nbBlocs*/
				String [] CmdLine = cmd.split("@");
				String filename = CmdLine[1];

				if (CmdLine[0].equals("CMD_WRITE")) {
					String type = CmdLine[2];
					int nbBlocs = Integer.parseInt(CmdLine[3]);
					System.out.println("Reception d'une requete Write");
					//				int nbBlocs = Integer.parseInt(CmdLine[2]); // numéros de blocs
					/* chaque bloc est associé à une machine */
					/* num Bloc => DataNode*/
					HashMap<String, String> mapNode = new HashMap<String,String>();

					/*Liste des DataNodes pour la fragmentation du fichier*/
					ArrayList<String> ListeDeDataNode = new ArrayList<String>();

					/* on choisit chaque machine associé à chaque bloc */
					for (int i = 1; i<= nbBlocs; i++) {

						//   "IP@port" de la machine associée au Bloc courant
						String MachineBlocCourant;

						/** envoi au client l'adresse et port de datanode */
						/* On attend d'avoir la liste des machines en exclusion mutuelle */
						synchronized(NameNode.listemachines){

							ArrayList<Integer> portsFonctionnels= new ArrayList<Integer>();
							for (Integer portFonctionnel :  NameNode.listemachines.keySet()){
								portsFonctionnels.add(portFonctionnel);
							}
							/* le port choisi pour le bloc courant */
							Integer portChoisis;;
							/* On choisit le port parmi ceux disponibles pour un bloc*/
							portChoisis = portsFonctionnels.get(k);
							if (k == portsFonctionnels.size() - 1) {
								k = 0;
							} else {
								k++;
							}
							/* on récupère la machine où on va stocker le fragment et on l'ajoute à la liste de DataNodes*/
							MachineBlocCourant = NameNode.listemachines.get(portChoisis) + "@" + 
									Integer.toString(portChoisis);
							//System.out.println(MachineBlocCourant);
							ListeDeDataNode.add(MachineBlocCourant);
							mapNode.put("Bloc"+Integer.toString(i),MachineBlocCourant);

						}


					}
					oos.writeObject(ListeDeDataNode);
					/*Ajout du nouveau noeud au catalogue*/
					INode newNode = new INode(filename,mapNode);


					NameNode.catalogue.put(filename.split(".txt")[0], newNode);



					System.out.println("Choix des machines effectué avec équilibre de charge ...");
					System.out.println("Envoi des machines au client ...");
					oos.flush();
					ois.close();
					oos.close();
				}else if (CmdLine[0].equals("CMD_READ")) {
					/*récuperer le nom du fichier où on va stocker les fragments*/
					String NomResultat = CmdLine[2];

					System.out.println("Reception d'une requete Read ..");
					Map<String, String> MapINode = new HashMap<String, String>();

					/* On récupère la MapNode de l' INode associée à notre nom du fichier qu'on veut récupèrer*/
					if(NomResultat.length() >= 13) {
						if(NomResultat.substring(0, 13).equals("fusion_totale")) {
							/*pour le Job*/
							MapINode = NameNode.catalogue.get(filename).getMapNode();
							//System.out.println(MapINode);
						}else {
							/*pour le Hdfs*/
							MapINode = NameNode.catalogue.get(filename.split(".txt")[0]).getMapNode();
						}
					}else {
						/*pour le Hdfs*/
						MapINode = NameNode.catalogue.get(filename.split(".txt")[0]).getMapNode();
					}
					/*si jamais on veut lire les blocs on change filename par filename.split(".txt")[0]*/
					oos.writeObject(MapINode);
					oos.flush();
					ois.close();
					oos.close();
				}
				else if(CmdLine[0].equals("CMD_DELETE")) {
					System.out.println("Reception d'une requete Delete ..");
					Map<String, String> MapINode = new HashMap<String, String>();

					/*envoyer le Map inode correspondant au nom du fichier sans le ".txt" */
					INode Node = NameNode.catalogue.get(filename.split(".txt")[0]);
					MapINode = Node.getMapNode();
					try {
						if(Node.getMapNode().values().isEmpty()) {
							System.out.println("erreur !! le fichier n'existe pas");
						}else {
							oos.writeObject(MapINode);
							/*on supprime l'Inode du fichier*/
							NameNode.catalogue.remove(filename.split(".txt")[0]);
							oos.flush();
						}
					}catch(NullPointerException e) {
						continue;
					}
					ois.close();
					oos.close();
				}
				s.close();
			}

		} catch (Exception e) {
			e.printStackTrace();
		}

	}

	public void AjouterCatalogue(String nomFichierEntree, INode inode) {
		catalogue.put(nomFichierEntree, inode);
	}

}

