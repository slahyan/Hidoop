package hdfs;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.net.InetAddress;
import java.net.Socket;

import formats.Format;
import formats.KV;

public class ThreadWriteBloc implements Runnable{

	private int numBloc; 
	private String adresseNode;
	private int port;
	private String localFSSourceFname; 
	private Format blocfile;
	private Format.Type fmt;
	private long nb_bit_ecr;
	private int NbBlocs;

	public ThreadWriteBloc(int numBloc, String adresseNode, int port, String localFSSourceFname, Format blocfile,Format.Type fmt ,
			long nb_bit_ecr, int NbBlocs) {
		this.numBloc = numBloc;
		this.adresseNode = adresseNode;
		this.port = port;
		this.localFSSourceFname = localFSSourceFname;
		this.blocfile = blocfile;
		this.fmt = fmt;
		this.nb_bit_ecr = nb_bit_ecr;
		this.NbBlocs = NbBlocs;
	}

	@Override
	public void run() {
		long t1 = System.currentTimeMillis();
		boolean sortir = false;
		while(true) {
			long nblu = 0;
			StringBuilder str = new StringBuilder();
			String type;
			if (fmt == Format.Type.LINE) {type = "Line";}else {type = "Kv";}
			try {
				InetAddress adrNode = InetAddress.getByName(adresseNode);
				Socket s = null;
				ObjectOutputStream oos = null;

				while (nblu < nb_bit_ecr) {
					KV FileKV = blocfile.read();
					try {
						if(FileKV != null) {
							if (type.equals("Line")) {
								/* Calcul du nombre de bits lu */
								nblu = nblu + FileKV.v.length()*8;
								str.append(FileKV.v);
							}else {
								/* Calcul du nombre de bits lu */
								nblu = nblu + (FileKV.k + KV.SEPARATOR + FileKV.v).length()*8;
								str.append(FileKV.k + KV.SEPARATOR + FileKV.v);
							}
							if(nblu < nb_bit_ecr) {
								str.append("\n");
							}
							if(nblu >= nb_bit_ecr) {
								s = new Socket(adrNode, port);
								oos = new ObjectOutputStream(s.getOutputStream());
								/* Envoi de la commande et la donnee*/
								oos.writeObject("CMD_WRITE" + '@' + localFSSourceFname + '@' + numBloc + '@' + type + 
										'@' + str.toString());
							}
						}else {
							/** Dans ce cas on a terminé la lecture du fichier, on envoie alors ce qu'on a lu **/
							s = new Socket(adrNode, port);
							oos = new ObjectOutputStream(s.getOutputStream());
							/* Envoi de la commande et la donnee*/
							oos.writeObject("CMD_WRITE" + '@' + localFSSourceFname + '@' + numBloc + '@' + type + 
									'@' + str.toString());
							throw new NullPointerException();
						}
					}catch (NullPointerException e) {
						ObjectInputStream ois = new ObjectInputStream(s.getInputStream());
						String reponse = (String) ois.readObject();
						oos.flush();
						oos.close();
						s.close();
						sortir = true;
//						this.result = nblu;
						break;
					}
				}
				if(sortir) {
					break;
				}
				ObjectInputStream ois = new ObjectInputStream(s.getInputStream());
				String reponse = (String) ois.readObject();
				oos.flush();
				oos.close();
				s.close();
//				this.result = 0L;
				break;

			} catch (Exception e) {
				e.printStackTrace();
//				this.result = 0L;
				break;
			}
		}
		long t2 = System.currentTimeMillis();
		System.out.println("le bloc numéro " + this.numBloc +" a été écrit pendant time in ms = "+(t2-t1));

	}

}
