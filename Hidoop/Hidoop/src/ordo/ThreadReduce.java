package ordo;

import java.rmi.*;
import formats.Format;
import map.MapReduce;

public class ThreadReduce extends Thread {
	
	private Format ecriture, lecture;
	private MapReduce mapReduce;
	private Daemon daemon;
	
	public ThreadReduce(Format e, Format l, MapReduce mr, Daemon demon) {
		ecriture = e;
		lecture = l;
		mapReduce = mr;
		daemon = demon;
	}
	
	public void run() {
		try {
			 
			daemon.runReduce(mapReduce,lecture,ecriture);
			
		} catch (Exception exc) {
			exc.printStackTrace();
		}
	}
}
