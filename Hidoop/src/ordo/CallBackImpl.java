package ordo;

import java.rmi.*;
import java.rmi.server.UnicastRemoteObject;

public class CallBackImpl extends UnicastRemoteObject implements CallBack {
	/**
	 * 
	 */
	private static final long serialVersionUID = 1L;
	private boolean enActivite;
	
	
	public CallBackImpl() throws RemoteException {
		enActivite = true;
	}
	
	public void finTache() throws RemoteException {
		enActivite = false;
	}
	
	public boolean enActivite() throws RemoteException {
		return enActivite;
	}
}
