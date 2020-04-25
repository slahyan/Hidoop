
import java.io.Serializable;

public interface Reducer extends Serializable {
	public void reduce(FormatReader reader, FormatWriter writer);
}
