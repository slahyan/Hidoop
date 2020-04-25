
import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.FileWriter;
import java.io.FileReader;
import java.net.InetAddress;
import java.rmi.Naming;
import java.rmi.RemoteException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;
import java.util.Map.Entry;
import java.io.File;
import java.util.Collections;

import java.rmi.registry.*;



public class Job implements JobInterface {
	private int maps,reduces;
	private String nomFichierEntree,nomFichierSortie;
	private Format.Type formatFichierEntree,formatFichierSortie;
	private Map<String,ArrayList<String>> listeFragments;
	private ArrayList<Daemon> listeDaemons;
	private ArrayList<String> listeNomsDaemons;
	private ArrayList<Couple> listeDaemonsAndPort;
	private NameNodeInterface namenode;
	private ArrayList<String> liste_ip = new ArrayList<String>();
	private ArrayList<String> liste_ports = new ArrayList<String>();

	@Override
	public void setInputFormat(Format.Type format) {
		this.formatFichierEntree = format;
	}
	
	@Override
	public void setOutputFormat(Format.Type format) {
		this.formatFichierSortie = format;
	}
	
	@Override
	public void setInputFname(String name) {
		this.nomFichierEntree = name;
	}
	
	@Override
	public void setOutputFname(String name) {
		this.nomFichierSortie = name;
	}
	
	public Job() {
		this.formatFichierEntree = Format.Type.LINE;
		this.formatFichierSortie = Format.Type.KV;
		this.listeDaemons = new ArrayList<Daemon>();
		this.listeNomsDaemons = new ArrayList<String>();
		this.listeFragments = new HashMap<String,ArrayList<String>>();
		
		try {
			String location_NameNode = "//" + Projet.address_NameNode + ":" + 6061 + "/namenode";
//			String location_NameNode = "//" + InetAddress.getLocalHost().getHostName() + ":" + 6061 + "/namenode";
			// vérifier addresse de location de NameNode
			this.namenode = (NameNodeInterface) Naming.lookup(location_NameNode);
			this.listeDaemonsAndPort = this.namenode.getListeDaemon();	
			for (Couple entry: this.listeDaemonsAndPort) {
				InetAddress a = InetAddress.getByName(entry.getNom());
//				Registry registry = LocateRegistry.getRegistry(a.getHostName(),entry.getPort());
				
//				System.out.println("//" + a.getHostName() + ":" + entry.getPort() + "/" + "daemon_" + a.getHostName());
				Daemon daemon = (Daemon) Naming.lookup("//" + a.getHostName() + ":" + entry.getPort() + "/" + "daemon_" + a.getHostName());
				this.listeNomsDaemons.add(a.getHostName());
				this.listeDaemons.add(daemon);
				
				
			}
			this.maps = this.listeDaemons.size();
			this.reduces = this.listeDaemons.size() + 1;
		} catch (Exception exc) {
			exc.printStackTrace();
		}	
	}
	
	public void fragmenterFichier() {
		try {
			HdfsClient.HdfsWrite(this.formatFichierEntree, this.nomFichierEntree);
			Map<String, INode> catalogue = this.namenode.getCatalogue(); 
			for(Entry<String,INode> e : catalogue.entrySet()) {
				if (e.getKey().equals(nomFichierEntree.split(".txt")[0])) {
					Map<String,String> blocs = e.getValue().getMapNode();
					System.out.println(blocs.size());
					for (int i = 0; i < this.listeDaemons.size();i++) {
						String cle = null;
						ArrayList<String> valeurs = new ArrayList<String>();
						for (Entry<String,String> b : blocs.entrySet()) {
							int separateur = b.getValue().indexOf('@');
							InetAddress ad = InetAddress.getByName(b.getValue().substring(0,separateur));
							this.liste_ip.add(b.getValue().substring(0,separateur));
							//System.out.println(this.liste_ip);
							this.liste_ports.add(b.getValue().substring(separateur+1));
							//System.out.println(this.liste_ports);
							if (ad.getHostName().equals(this.listeNomsDaemons.get(i))) {
								cle = this.listeNomsDaemons.get(i);
								valeurs.add(b.getKey());
							}
						}
						this.listeFragments.put(cle,valeurs);
					}
				}
			}
        //for (String p : this.liste_ports) {
        //    System.out.println(Integer.parseInt(p));
        //}
		} catch (Exception exc) {
			exc.printStackTrace();
		}
	}
	
	@Override
	public void startJob(MapReduce mr) {
		Thread listeThreadMap[] = new Thread[maps];
		Thread listeThreadReduce[] = new Thread[reduces];
		ArrayList<CallBack> listeCallBackMap = new ArrayList<CallBack>();
		ArrayList<CallBack> listeCallBackReduce = new ArrayList<CallBack>();
        new File(Projet.path).mkdir();
        new File(Projet.path+"/ecriture").mkdir();
 //       System.out.println("test2");
        new File(Projet.path+"/lecture").mkdir();
 //       System.out.println("test3");
        
		try {
			for(int i = 0; i < maps; i++) {
				Daemon daemon = this.listeDaemons.get(i);
				listeCallBackMap.add(new CallBackImpl());
				listeThreadMap[i] = new ThreadMap(this.listeFragments.get(this.listeNomsDaemons.get(i)),this.formatFichierEntree,mr,daemon, this.nomFichierEntree,this.listeNomsDaemons,i);
				listeThreadMap[i].start();
			}
            
            for (int i = 0; i < maps; i++) {
				listeThreadMap[i].join();
				CallBack callback = listeCallBackMap.get(i);
				callback.finTache();
			} 
		} catch (Exception exc) {
			exc.printStackTrace();
		}
	    
        //faire un reverse de la liste ip
		for (int i=0;i<(reduces-1);i++) {
			Format lectureReduce;
			try {
                File filelecture = new File(Projet.path+"/"+ this.nomFichierEntree.split(".txt")[0] + "/"+"fusion_locale_"+this.listeNomsDaemons.get(i));
				if (this.formatFichierSortie == Format.Type.KV) {
					lectureReduce = new KVFormat(Projet.path+"/"+ this.nomFichierEntree.split(".txt")[0] + "/"+"fusion_locale_"+this.listeNomsDaemons.get(i));
				} else {
					lectureReduce = new LineFormat(Projet.path+"/"+ this.nomFichierEntree.split(".txt")[0] + "/"+"fusion_locale_"+this.listeNomsDaemons.get(i));
				}
                
                File fileecriture = new File(Projet.path+"/"+ this.nomFichierEntree.split(".txt")[0] + "/"+"fusion_locale_"+this.listeNomsDaemons.get(i)+"_red");
				KVFormat ecritureReduce = new KVFormat(Projet.path+"/"+ this.nomFichierEntree.split(".txt")[0] + "/"+"fusion_locale_"+this.listeNomsDaemons.get(i)+"_red");
            				
                listeCallBackReduce.add(new CallBackImpl());
				CallBack callback = listeCallBackReduce.get(i);
				Daemon daemon = this.listeDaemons.get(i);
				listeThreadReduce[i] = new ThreadReduce(ecritureReduce,lectureReduce,mr,daemon);
				listeThreadReduce[i].start();
		} catch(Exception exc) {
			exc.printStackTrace();
		}
        }

        for (int i = 0;i<(reduces-1);i++) {
            try {
                CallBack callback = listeCallBackReduce.get(i);
                listeThreadReduce[i].join();
				callback.finTache();
            } catch(Exception exc) {
			exc.printStackTrace();
		    }
        }
		INode inode = new INode();
		//Collections.reverse(listeNomsDaemons);
		for (int i = 0; i<this.listeDaemons.size();i++) {
			try {
			inode.setFilename(this.nomFichierEntree);
			inode.ajouterElement("fusion_locale_"+this.listeNomsDaemons.get(i)+"_red",this.liste_ip.get(i)+'@'+this.liste_ports.get(i));
			try {
				this.namenode.AjouterCatalogue(this.nomFichierEntree,inode);
			} catch (RemoteException e) {
				e.printStackTrace();
			}
			HdfsClient.HdfsRead(this.nomFichierEntree, "fusion_totale",this.formatFichierEntree);
		}catch(NullPointerException ex) {
			ex.printStackTrace();
			continue;
		}
		}
		try {
			Format lectureReduceFinal = new KVFormat(Projet.path+"/lecture/"+"fusion_totale");
			Format ecritureReduceFinal = new KVFormat(Projet.path+"/ecriture/"+this.nomFichierSortie);
			ecritureReduceFinal.open(Format.OpenMode.W);
			lectureReduceFinal.open(Format.OpenMode.R);
            listeCallBackReduce.add(new CallBackImpl());
			mr.reduce(lectureReduceFinal, ecritureReduceFinal);
			lectureReduceFinal.close();
			ecritureReduceFinal.close();
		} catch(Exception exc) {
			exc.printStackTrace();
		}
		try {
   //         System.out.println(reduces);
			CallBack callback = listeCallBackReduce.get(reduces-1);
			callback.finTache();
		} catch (Exception exc) {
			exc.printStackTrace();
		}
	}
	
	public static void main(String[] args) {
        int nombres_tentatives = 0;
        boolean bool = true;
        while (nombres_tentatives < 5 && bool) {
		    Job j = new Job();
		    j.setInputFname(args[0]);
		    j.setOutputFname(args[0]+"res");
		    j.fragmenterFichier();
		    //GenerateurSequenceHalton.generateurFichier("sourceMonteCarlo.txt", 1000);
		    //j.setInputFormat(Format.Type.LINE);
		    //j.setInputFname("sourceMonteCarlo.txt");
		    //j.setOutputFname("pi_estimation.txt");
		    //j.fragmenterFichier();
            nombres_tentatives = nombres_tentatives + 1;            
            long t1 = System.currentTimeMillis();
		    j.startJob(new MyMapReduce());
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
