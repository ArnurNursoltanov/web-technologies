package kz.ektu.mwt.lab7.nursoltanov.arnur;

public interface Adoptable {
    void adopt(String ownerName);
    boolean isAdopted();
    String getOwnerName();
}