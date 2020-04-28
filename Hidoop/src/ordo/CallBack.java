package ordo;

import java.rmi.*;

public interface CallBack extends Remote {

    public void finTache() throws RemoteException;
    public boolean enActivite() throws RemoteException;
   
}

    
