package net.minecraft.network.datasync;

public class DataParameter<T> {
	private int id;
	private final DataSerializer<T> serializer;

	public DataParameter(int idIn, DataSerializer<T> serializerIn) {
		this.id = idIn;
		this.serializer = serializerIn;
	}

	public int getSerializerID() {
		return this.id;
	}

	public DataSerializer<T> getSerializerDataType() {
		return this.serializer;
	}

	public void setSerializerID(int id) {
		this.id = id;
	}

	/**
	 * Keys read from a packet are new objects: the same number is the same key, or
	 * the client misses every change
	 */
	@Override
	public boolean equals(Object other) {
		return this == other || (other instanceof DataParameter && this.id == ((DataParameter<?>) other).id);
	}

	@Override
	public int hashCode() {
		return this.id;
	}
}
