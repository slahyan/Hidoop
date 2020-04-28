package ordo;

import java.rmi.Remote;
import java.rmi.RemoteException;
import java.util.ArrayList;
import formats.Format;
import map.Mapper;
import map.Reducer;

public interface Daemon extends Remote {
	public void runMap (Mapper m, Format reader, Format writer) throws RemoteException;
    public void runReduce (Reducer r, Format reader, Format writer) throws RemoteException;
    public void fusionlocale(ArrayList<String> listeFragments, String nom, int k,ArrayList<String> listeNomsDaemons,int numeroDaemon) throws RemoteException;
}
