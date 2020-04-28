package ordo;

import java.rmi.RemoteException;
import java.rmi.*;
import java.rmi.server.UnicastRemoteObject;
import java.rmi.registry.LocateRegistry;
import java.net.InetAddress;
import java.util.ArrayList;
import java.io.File;
import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.FileReader;
import java.io.FileWriter;
import formats.Format;
import map.Reducer;
import map.Mapper;
import config.Projet;
import hdfs.NameNodeInterface;


public class DaemonImplemente extends UnicastRemoteObject implements Daemon 
{
	
    protected DaemonImplemente() throws RemoteException {}

	/**
	 * 
	 */
	private static final long serialVersionUID = 1L;


    public void runMap (Mapper m, Format reader, Format writer)
    {
        reader.open(Format.OpenMode.R);
        writer.open(Format.OpenMode.W);
 
        m.map(reader, writer);
        reader.close();
        writer.close();
    }
    
    public void runReduce (Reducer r, Format reader, Format writer) 
    {
        writer.open(Format.OpenMode.W);
        reader.open(Format.OpenMode.R);
        
        r.reduce(reader, writer);
        reader.close();
        writer.close();    
    }

    public void fusionlocale(ArrayList<String> listeFragments, String nom, int k,ArrayList<String> listeNomsDaemons,int numeroDaemon)
    {            

            
					String ligne = "";
					try {
            			//KVFormat fichierKVecriture = new KVFormat(Projet.path+"/"+ nom.split(".txt")[0] + "/"+"fusion_locale_"+listeNomsDaemons.get(numeroDaemon));
            			//fichierKVecriture.open(Format.OpenMode.W);
                        //KVFormat fichierKVlecture = new KVFormat(Projet.path + "/"+ nom.split(".txt")[0] + "/" +listeFragments.get(k)+"_mapfragment_"+(k));
                        //fichierKVlecture.open(Format.OpenMode.R);
						
						BufferedWriter ecriture = new BufferedWriter(new FileWriter(Projet.path+"/"+ nom.split(".txt")[0] + "/"+"fusion_locale_"+listeNomsDaemons.get(numeroDaemon),true));
						BufferedReader lecture = new BufferedReader(new FileReader(Projet.path + "/"+ nom.split(".txt")[0] + "/" +listeFragments.get(k)+"_mapfragment_"+(k)));						
                        while((ligne = lecture.readLine()) != null) {
							ecriture.write(ligne + "\n");
							ecriture.flush(); /** on vide buffer vers sortie */
						}
						
                        //KV ligne = fichierKVlecture.read();
                        //while(ligne != null) {
                          //  fichierKVecriture.write(new KV(ligne.k,ligne.v));
                           // ligne = fichierKVlecture.read();
                            //System.out.println(ligne);
                        //}
                        
                       // fichierKVlecture.close();
					//	fichierKVecriture.close();
						//BufferedWriter ecriture = new BufferedWriter(new FileWriter(Projet.path+"/"+ this.nom.split(".txt")[0] + "/"+"fusion_locale_"+this.listeNomsDaemons.get(this.numeroDaemon),true));
						//BufferedReader lecture = new BufferedReader(new FileReader(Projet.path + "/"+ this.nom.split(".txt")[0] + "/" +this.listeFragments.get(k)+"_mapfragment_"+(k)));
                        //ecriture.write("bonjour");						
                        //while((ligne = lecture.readLine()) != null) {
						//	ecriture.write(ligne + "\n");
						//	ecriture.flush(); /** on vide buffer vers sortie */
						// }
						lecture.close();
						ecriture.close();
					} catch (Exception e) {
						e.printStackTrace();
					}

    }



    public static void main(String[] args)
    {
        int port; String URL;
        try{
            port = Integer.parseInt(args[0]);
        } catch(Exception ex) {
            System.out.println("enter: java Daemon <port>");
        return;
        }
        try { 
            LocateRegistry.createRegistry(port);
            Daemon daemon = new DaemonImplemente();
            URL = "//" + InetAddress.getLocalHost().getHostName() + ":" + port + "/" + "daemon_" + InetAddress.getLocalHost().getHostName();
            System.out.println(URL);
            Naming.rebind (URL,daemon);

        // faire l'inscription dans l'annuaire 
            
            String location_NameNode = "//" + Projet.address_NameNode + ":" + 6061 + "/namenode";
//            String location_NameNode = "//" + InetAddress.getLocalHost().getHostName() + ":" + 6061 + "/namenode";
            NameNodeInterface namenode = (NameNodeInterface) Naming.lookup(location_NameNode);
            namenode.AjouterDaemon(port,InetAddress.getLocalHost().getHostAddress());
        } catch(Exception exc) { exc.printStackTrace(); }
    }
}
