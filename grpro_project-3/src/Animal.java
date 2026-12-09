import itumulator.simulator.Actor; 
import itumulator.world.Location;
import itumulator.world.World;
import java.util.*;

/**
 * Abstrakt grundklasse for alle dyr i simulationen.
 * 
 * Klassen indeholder fælles funktionalitet for dyr, herunder
 * bevægelse, alder, energi, fødeindtagelse, død og håndtering
 * af huller, hvor dyrene kan sove.
 * 
 * De enkelte dyretyper skal selv implementere deres handlinger
 * i act() og angive deres egen kødmængde i getMeatAmount().
 */

public abstract class Animal implements Actor {
    protected int age; 
    protected double energy; 
    protected boolean wasNight = false;
    protected Hole hole;
    protected int dayTurnsWithoutFood = 0;
    protected static ArrayList<Hole> holes = new ArrayList<>();
    
    /**
     * Opretter et nyt dyr med standardværdier.
     * Dyret starter med en alder på 0, en energi på 10
     * og uden et tilknyttet hul.
     */

    public Animal() {
        this.age = 0; 
        this.energy = 10; 
        this.hole = null;
    }  

    /**
     * Udfører dyrets handlinger i simulationen.
     * Implementeres individuelt af de forskellige dyretyper.
     *
     * @param world Den verden, som dyret befinder sig i.
     */

    @Override 
    public abstract void act(World world);
    
    /**
     * Angiver, hvor meget kød dyret efterlader, når det dør.
     * Implementeres individuelt af de forskellige dyretyper.
     *
     * @return Mængden af kød, som dyret efterlader.
     */
    protected abstract int getMeatAmount(); // Hvert dyr angiver sin egen meatamount.

    /**
     * Opdaterer dyrets alder, når en ny dag begynder.
     * Hvis dyret når en alder på 12, dør det.
     * Dyrets energi opdateres også ved starten af en ny dag.
     *
     * @param world Den verden, som dyret befinder sig i.
     * @return true hvis dyret stadig er i live, ellers false.
     */

    public boolean updateAge(World world) {
        if (world.isDay() && wasNight) { // Hvis det er dag nu, og det var nat ved sidste tur, er en ny dag begyndt.
            age++; // Kaninen bliver ældre med 1 år.
            if(age >= 12) {
            die(world); // kaninen dør og efterlader et ådslet, hvsi den står på kortet
            return false; // Afslutter metoden, så der ikke udføres yderligere handlinger for denne tur.
            }
    
            updateEnergy(world); // Opdaterer energien baseret på den nye alder.
        
        }
        return true; // Returnerer true, hvilket indikerer, at kaninen stadig lever og kan fortsætte med at handle i denne tur.
    } 
    
    /**
     * Flytter dyret til en tilfældig ledig naboposition.
     * Hvis der ikke er nogen ledige nabofelter, bliver dyret stående.
     *
     * @param world Den verden, som dyret befinder sig i.
     */

    public void moveRandomly(World world) {
        Location location = world.getLocation(this);

        Set<Location> emptyLocations =
        world.getEmptySurroundingTiles(location);

        if (!emptyLocations.isEmpty()) {
            List<Location> locations = new ArrayList<>(emptyLocations);
            Random random = new Random();

            Location randomLocation = locations.get(random.nextInt(locations.size()));

            world.move(this, randomLocation); // Flytter denne kanin til det valgte tile

        }
    }
    /**
     * Forsøger at spise græs på dyrets nuværende position.
     * Hvis der ligger græs på positionen, fjernes det, og dyret
     * får ét ekstra energipoint.
     *
     * @param world Den verden, som dyret befinder sig i.
     * @return true hvis dyret spiste græs, ellers false.
     */

    public boolean eatGrass(World world){
        Location location = world.getLocation(this); // henter locationen af dyret
        Object food = world.getNonBlocking(location); // henter den Tile hvor dyr står, og tjekker om der er noget (nonBlocking-objekt) på den.
        

        if (food instanceof Grass grass) { // tjekker om food er et Grass-objekt og giver et navn til det ny variabel her food og grass peger på samme objekt
            world.delete(grass); // fjerner græsset, fordi kaninen spiser det
            this.energy++; // kaninen får 1 energi.
            return true;
        } 
        return false;
    }

     /**
     * Forsøger at jage et dyr på et af de omkringliggende felter.
     * Små og store kaniner kan jages af alle dyr, mens bjørne
     * også kan jage andre dyr.
     * Hvis jagten lykkes, dræbes byttet, og jægeren spiser
     * det efterladte ådsel.
     *
     * @param world Den verden, som dyret befinder sig i.
     * @return true hvis dyret fangede et bytte, ellers false.
     */ 

    public boolean hunt(World world) {
        Location location = world.getLocation(this); // Find jægerens felt.

        for (Location surroundingTile : world.getSurroundingTiles(location)) {
            Object prey = world.getTile(surroundingTile); 

            boolean isRabbit = prey instanceof SmallRabbit || prey instanceof BigRabbit;
            boolean isBear = this instanceof Bear; // Er jægeren en bjørn?

            // Begge kan jage kaniner. Bjørnen kan også jage andre dyr.
            if (isRabbit || (isBear && prey instanceof Animal)) {
                Animal animal = (Animal) prey;
                Carcass carcass = animal.die(world); // byttet dørog efterlader et

                 if (carcass == null) { // Kontrollerer, at der blev oprettet et ådsel.
                continue;
            }
                eatCarcass(world, carcass);
                world.move(this, surroundingTile);

                return true; // Jægeren har fanget et dyr.
            }   
        }

        return false; // Ingen af nabofelterne havde et dyr, jægeren kunne fange.
    }
    
     /**
     * Dræber dyret og erstatter det med et ådsel på dets position.
     * Hvis dyret befinder sig i et hul, placeres ådslet på hullets
     * position. Hvis dyret allerede er fjernet fra verdenen,
     * oprettes der ikke et nyt ådsel.
     *
     * @param world Den verden, som dyret befinder sig i.
     * @return Det oprettede ådsel, eller null hvis der ikke
     *         kunne oprettes et ådsel.
     */

    public Carcass die(World world) {
    if (!world.contains(this)) { // Undgå at det samme dyr dør flere gange.
        return null;
    }

    Location location;
    if (world.isOnTile(this)) {  // Hvis dyret stadig står på kortet, gemmes dets placering.
        location = world.getLocation(this);
    } else {
        if (hole != null && world.contains(hole)) {  // Hvis dyret sover i sit hul, bruges hullets placering.
            location = world.getLocation(hole);
        } else {
            world.delete(this);
            return null;
        }
    }

    int meat = getMeatAmount(); // Find dyrets kødmængde.
    Carcass carcass = new Carcass(meat); // Lav et ådsel med den mængde.

    world.delete(this); // Fjern dyret.
    world.setTile(location, carcass); // Læg ådslet på samme felt.

    return carcass; 
}

    /**
     * Opdaterer dyrets energi ud fra dets alder.
     * Dyr mellem 1 og 5 dage har 10 energi, dyr mellem
     * 6 og 10 dage har 5 energi, og dyr på 11 dage har
     * 2 energi. Dyr uden for disse aldersintervaller dør.
     *
     * @param world Den verden, som dyret befinder sig i.
     */

    public void updateEnergy(World world) {
        if ( age >= 1 && age <= 5) {
            energy = 10;
        } else if (age >= 6 && age <= 10) {
            energy = 5;
        } else if (age == 11) {
            energy = 2;
        } else {
            energy = 0;
            die(world);
        }
    }

     /**
     * Forsøger at grave et nyt hul eller benytte et eksisterende hul
     * på dyrets nuværende position.
     * Hvis dyret allerede har et hul, foretages der ingen handling.
     *
     * @param world Den verden, som dyret befinder sig i.
     */

    public void holeDigging(World world){
        if(hole != null) {
            return; // Kaninen har allerede et kaninhul, så den kan ikke grave et nyt.  
        } 
        

        Location location = world.getLocation(this); // vi spørge kaninen om dens placering er "this" placering
         
        if (world.containsNonBlocking(location)) {
            Object thing = world.getNonBlocking(location); // "thing" er navnet på det non-blocking object, der ligger på samme felt, fx thing kan peger på græs hvis der ligger græs der
            
            if (thing instanceof Hole hole) { // her sprøge vi om obejkete er et kaninenhul, hvis det er et hul, så bruger kaninen det og hvis det er fx græs sletter koden det og graver et nyt hul
                if (!holes.contains(hole)) { // tjekker om hullet allerede er i listen over huller, hvis ikke tilføjes det
                  return; // Kaninen har fundet et eksisterende hul, så den behøver ikke grave et nyt.
                }
                
                this.hole = hole;
                return; // Kaninen har fundet et eksisterende hul, så den behøver ikke grave et nyt.
            }
            world.delete(thing);
        }

        Hole newHole = new Hole(); // Opretter et nyt kaninhul hvis nu tile slet ikke havde en non-blocking objekt
        world.setTile(location, newHole); // Placerer det nye kaninhul

        hole = newHole; // Gemmer referencen til kaninhullet i kaninen, så den ved, at den har et kaninhul.
        addHole(newHole); 
    }

    /**
     * Tildeler dyret et eksisterende hul eller lader det grave et nyt.
     * Hvis dyret allerede har et hul, foretages der ingen handling.
     * Der er 50 procent sandsynlighed for at vælge et eksisterende hul,
     * hvis listen over huller ikke er tom.
     *
     * @param Holes Listen over eksisterende huller.
     * @param world Den verden, som dyret befinder sig i.
     */

    public void findHole(ArrayList<Hole> Holes, World world) { //World world, så metoden får adgeng til den verden kaninen befinder sig i. 
        if(hole != null) {
            return; // Kaninen har allerede et kaninhul, så den behøver ikke at finde et nyt.
        }
        Random random = new Random();

        if(!Holes.isEmpty() && random.nextBoolean()) { // hvsi listen har mindts 1 hul, afgør random, hvad kaninen skal gør og her er 50 %: del et eksisterende hul fra listen
             hole = Holes.get(random.nextInt(Holes.size()));
        } else {
            holeDigging(world); // Hvis der ikke er nogen kaninhuller, graver kaninen et nyt. hvis kaninen skal grave, sender findRabbitHole verdenen videre til holdSigging.
        } 
    } 

    /**
     * Tilføjer et hul til den fælles liste over huller,
     * hvis det ikke allerede findes i listen.
     *
     * @param hole Hullet, der skal tilføjes.
     */

    public static void addHole(Hole hole) { // tilføjer kun hullet hvis listen ikke allerede indeholder det
    if (!holes.contains(hole)) {
        holes.add(hole);
    }
    }

    /**
     * Sørger for, at dyret får tildelt et hul.
     * Hvis dyret ikke allerede har et hul, forsøges det at finde
     * et eksisterende hul eller grave et nyt.
     *
     * @param world Den verden, som dyret befinder sig i.
     */

    public void getHole(World world) { // sikre at kaninen får tildelt et hul.
        if (hole != null) {
            return;
        }
        findHole(holes, world);
    }

     /**
     * Flytter dyret i retning af dets tilknyttede hul.
     * Dyret flyttes højst én gang, og kun hvis der findes
     * et ledigt nabofelt, som bringer det tættere på hullet.
     *
     * @param world Den verden, som dyret befinder sig i.
     */

    public void moveTowardHole(World world) {
        if (hole == null) {
            return;
        }
    
        Location rabbitLocation = world.getLocation(this); // vi henter kaninens koordinater
        Location holeLocation = world.getLocation(hole); // vi henter hullets koordinator

        Set<Location> locations = world.getEmptySurroundingTiles(rabbitLocation); // henter alle de tommer nabofleter omkring kaninen 

        for (Location surreoundingTileLocation : locations) { // for hver location i locations:
            if ((holeLocation.getX() > rabbitLocation.getX() && surreoundingTileLocation.getX() > rabbitLocation.getX()) || (holeLocation.getX() < rabbitLocation.getX() && surreoundingTileLocation.getX() < rabbitLocation.getX()) ||
            (holeLocation.getY() > rabbitLocation.getY() && surreoundingTileLocation.getY() > rabbitLocation.getY()) || (holeLocation.getY() < rabbitLocation.getY() && surreoundingTileLocation.getY() < rabbitLocation.getY())) { 
            // if spørge føre det her nabofelt kaninen i retning af hullet på mindst 1 akse? 

                world.move(this, surreoundingTileLocation);
                return; // det stopper metode, så kaninen højest flytter en gang pr. tur, og hvis ingen tomme pladser der passer, bliver den stående
            }      
        }
    }

    /**
     * Fjerner dyret midlertidigt fra kortet, hvis det står
     * på samme position som dets hul.
     * Dyret betragtes stadig som levende.
     *
     * @param world Den verden, som dyret befinder sig i.
     */

    public void sleepIfInHole(World world) { // får kaninne til at gå ind i hullet
        if (hole == null || !world.isOnTile(this)) {
            return;
        }
        Location rabbitLocation = world.getLocation(this);
        Location holeLocation = world.getLocation(hole);

        if (rabbitLocation.getX() == holeLocation.getX() && rabbitLocation.getY() == holeLocation.getY()) { // kaninen ska stå præcis på hullets felt
        world.remove(this); // remove = væk fra kortet, men stadig i liv (delete = død) // den gå ned i hullet og fjernes midertiigt
        }
    }

     /**
     * Placerer dyret tilbage på kortet efter søvn.
     * Hvis hullets position er ledig, placeres dyret direkte der.
     * Ellers forsøges det at placere dyret på et ledigt nabofelt.
     *
     * @param world Den verden, som dyret befinder sig i.
     */

    public void wakeUp(World world) { // placerer kaninen påkortet igen
        if (world.isOnTile(this) || hole == null) { 
            return; // kaninen er allerede vågen og stå på kortet ellers henter hullet placering(se næste linje)
        }
        
        Location holeLocation = world.getLocation(hole);

        if (world.isTileEmpty(holeLocation)) {
            world.setTile(holeLocation, this); // placerer kaninen dirketet oven på hullet hvis der er plads
        } else {
            Set<Location> emptyLocations = world.getEmptySurroundingTiles(holeLocation); // hvsi en kaninen stå på hullet,  finder og gemmer de ledige nabofleter
            for ( Location location : emptyLocations) {
                world.setTile(location, this); // placerer den kanin, der skal op (this), på det felt.
                break; // så kaninen bliver placeret en gang.
                // Hvis der fx er to ledige felter, sætter koden kaninen på det første felt, løkken får fat i. Hvis der 0 ledige felter, kører løkken ikke, og kaninen forbliver i hullet.
            }
        }
    }

     /**
     * Spiser et angivet ådsel og øger dyrets energi
     * ud fra ådslets kødmængde.
     * Bjørne får dobbelt så meget energi som andre dyr.
     * Ådslet fjernes fra verdenen efter indtagelse.
     *
     * @param world Den verden, som dyret befinder sig i.
     * @param carcass Det ådsel, som dyret forsøger at spise.
     */

    protected void eatCarcass(World world, Carcass carcass) {
     if (carcass == null || !world.contains(carcass)) {  // Kontrollerer, om ådslet findes i verdenen.
        return; // Stopper, hvis ådslet ikke findes.
    }
        int meat = carcass.getMeat(); // find ud af, hvor meget kød der er.

        if (this instanceof Bear) {
            energy += meat * 2; // Bjørnen får dobbelt energi.
        } else {
            energy += meat; 
        }

        world.delete(carcass); // Hele ådslet er spist.
    }

     /**
     * Undersøger, om der ligger et ådsel på et af dyrets nabofelter.
     * Hvis et ådsel findes, spiser dyret det og flytter til feltet.
     *
     * @param world Den verden, som dyret befinder sig i.
     * @return true hvis dyret fandt og spiste et ådsel,
     *         ellers false.
     */

    protected boolean eatNearbyCarcass(World world) {
         if (!world.isOnTile(this)) {
        return false;
    }

        Location location = world.getLocation(this); // Find rovdyrets felt.

        for (Location neighbor : world.getSurroundingTiles(location)) {
            Object object = world.getTile(neighbor);

            if (object instanceof Carcass carcass) {
                eatCarcass(world, carcass); // Spis ådslet på nabofeltet.
                world.move(this, neighbor); // Flyt til feltet, der nu er ledigt.
                return true;
            }   
        }
        return false; // Der ligger intet ådsel på nabofelterne.
    }
}



