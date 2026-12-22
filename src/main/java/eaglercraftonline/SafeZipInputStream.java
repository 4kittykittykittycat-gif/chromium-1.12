package eaglercraftonline;

import java.io.EOFException;
import java.io.IOException;
import java.io.InputStream;
import java.util.zip.ZipInputStream;

import net.lax1dude.eaglercraft.EaglerOutputStream;

/**
 * The browser's zip reader answers "0 bytes" for ever at the end of a file that was cut off,
 * which froze the import. This one says that the file is damaged.
 */
public class SafeZipInputStream extends ZipInputStream {

	public SafeZipInputStream(InputStream in) {
		super(in);
	}

	@Override
	public int read(byte[] buffer, int offset, int length) throws IOException {
		int empty = 0;
		int i;
		while ((i = super.read(buffer, offset, length)) == 0 && length > 0) {
			if (++empty > 16) {
				throw new EOFException("The zip file is damaged or cut off");
			}
		}
		return i;
	}

	/** The rest of the current entry; size is what the zip says, or -1 */
	public byte[] readEntry(long size) throws IOException {
		if (size > 512l * 1024l * 1024l) {
			throw new IOException("A file in this zip is too big: " + size + " bytes");
		}
		EaglerOutputStream os = new EaglerOutputStream(size > 0l ? (int) size : 1024);
		byte[] buf = new byte[4096];
		int i;
		while ((i = this.read(buf, 0, buf.length)) != -1) {
			os.write(buf, 0, i);
		}
		if (size >= 0l && os.size() != size) {
			throw new EOFException("The zip file is damaged or cut off");
		}
		return os.toByteArray();
	}
}
