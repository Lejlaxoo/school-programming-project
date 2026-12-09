/**
 * Repræsenterer en almindelig busk uden bær.
 * 
 * Klassen nedarver funktionalitet fra {@link Bush} og opretter
 * en busk, hvor bærfunktionen er slået fra.
 */
public class NormalBush extends Bush {
    /**
     * Opretter en almindelig busk uden bær.
     */
    public NormalBush() {
        super(false);
    }
}