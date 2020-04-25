

import java.io.Serializable;

public interface Mapper extends Serializable {
	public void map(FormatReader reader, FormatWriter writer);
}
