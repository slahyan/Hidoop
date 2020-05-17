package hdfs;

import java.io.Serializable;

import java.util.Map;
import java.util.HashMap;


public class INode implements Serializable {
	
	/**
	 * 
	 */
	private static final long serialVersionUID = 1L;

	private String filename;
	
	/* "Bloc" + numéro du bloc => machine ("addresse@port") ou bien 
	 * "fusion_local" + nom de la machine + "_red" => machine ("addresse@port")*/
	private Map<String,String> mapNode;
	
	public INode(String filename, Map<String,String> mapNode ) {
		this.filename = filename;
		this.mapNode = mapNode;
	}
	public INode() {
        this.mapNode = new HashMap<String, String>();
	}

	public String getFilename() {
		return filename;
	}

	public void setFilename(String filename) {
		this.filename = filename;
	}

	public Map<String, String> getMapNode() {
		return mapNode;
	}
	public void ajouterElement(String string, String string2) {
		mapNode.put(string, string2);
	}

	
}
