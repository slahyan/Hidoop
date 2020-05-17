package hdfs;

import java.rmi.Remote;
import java.rmi.RemoteException;
import java.util.ArrayList;
import java.util.Map;

public interface NameNodeInterface extends Remote{
	
	public final int portNameNodeClient = 5000;  // port pour communiquer avec le client
	public final int portNameNodeData = 10000;  // port du NameNode pour communiquer avec les DataNodes
	public final int portClientDataNode= 9790; // port que le premier DataNode utilise pour communiquer avec le client, puis on l'incéremente à chaque dataNode connecté
	public static final String NameNodeadresse = "";
	
	public Map<String, INode> catalogue = null;  // Map qui contient les fichiers qui existent
	/* port -> IP adress */
	public Map<Integer, String> listemachines = null; // Map qui contient les DataNodes qui sont lancés

	public ArrayList<Couple> ListDeamons = new ArrayList<Couple>(); /// liste de deamons
	
	public  void AjouterCouple(Couple couple) throws RemoteException;

	public Map<Integer, String> getListeMachines() throws RemoteException;

	public void AjouterMachine(int numBloc, String machine) throws RemoteException;

	public Map<String, INode> getCatalogue() throws RemoteException;

	public void setCatalogue(Map<String, INode> catalogue) throws RemoteException;

	public void AjouterCatalogue(String nomFichierEntree, INode inode) throws RemoteException;

	public void AjouterDaemon(int port, String hostAddress) throws RemoteException;

	public ArrayList<Couple> getListeDaemon() throws RemoteException;

}
