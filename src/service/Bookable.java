package service;

/**
 * Interface Bookable mendefinisikan kontrak penggunaan dan pelepasan ruang kelas/lab.
 */
public interface Bookable {
    /**
     * Menggunakan ruang untuk suatu mata kuliah.
     *
     * @param roomId ID ruang (misal: "B12-102")
     * @param course nama mata kuliah yang memakai ruang
     */
    void use(String roomId, String course);

    /**
     * Melepaskan/mengosongkan ruang yang sedang dipakai.
     *
     * @param roomId ID ruang yang akan dikosongkan
     */
    void release(String roomId);
}
