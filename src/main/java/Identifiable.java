import java.util.UUID;

/**
 * Інтерфейс, що задає контракт отримання унікального ідентифікатора UUID.
 */
public interface Identifiable {
    UUID getUuid();
}