package ordo;

import formats.Format;
import map.MapReduce;

public interface JobInterface {
// Méthodes requises pour la classe Job  
	public void setInputFormat(Format.Type format);
    public void setInputFname(String fname);
    public void setOutputFormat(Format.Type format);
    public void setOutputFname(String fname);

    public void startJob (MapReduce mr);
	public void fragmenterFichier();
}
