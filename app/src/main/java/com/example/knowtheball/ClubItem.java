package com.example.knowtheball;

// pakuje podatke o klubovima
public class ClubItem {
    private String clubName;
    private int clubLogo;

    // konstruktor za novi klub
    public ClubItem(String clubName, int clubLogo) {
        this.clubName = clubName;
        this.clubLogo = clubLogo;
    }


    public String getClubName() {
        return clubName;
    }

    public int getClubLogo() {
        return clubLogo;
    }

    // metoda pozivanja eelmenata klubova
    @Override
    public String toString() {
        return clubName;
    }
}
