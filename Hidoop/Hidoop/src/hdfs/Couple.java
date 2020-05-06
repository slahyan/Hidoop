package hdfs;

import java.io.Serializable;

public class Couple implements Serializable {
	
	private String nomDaemon;
	private int port;
	
	public Couple(String nom, int p) {
		nomDaemon = nom;
		port = p;
	}
	
	public void setNom(String nom) {
		this.nomDaemon = nom;
	}
	
	public void setPort(int p) {
		this.port = p;
	}
	
	public String getNom() {
		return this.nomDaemon;
	}
	
	public int getPort() {
		return this.port;
	}

}
